package quarry.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Своё главное меню: тёмное небо с северным сиянием, большие часы, дата и круглые кнопки. */
public class QTitleScreen extends Screen {
    private static final String[] NAMES = {"Singleplayer", "Multiplayer", "Settings", "Language", "Quit"};
    private static final String[] ICONS = {"person", "people", "gear", "globe", "power"};
    private final Smooth[] hov = new Smooth[5];
    private final long born = System.currentTimeMillis();

    public QTitleScreen() {
        super(Component.literal("Quarry"));
        for (int i = 0; i < hov.length; i++) hov[i] = new Smooth();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
    }

    private int bx(int i) {
        int total = NAMES.length * 34 + (NAMES.length - 1) * 14;
        return width / 2 - total / 2 + i * 48;
    }

    private int by() {
        return height / 2 + 14;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        Minecraft mc = Minecraft.getInstance();
        int acc = Config.accent(), acc2 = Config.accent2();
        double t = (System.currentTimeMillis() - born) / 1000.0;
        float in = (float) Math.min(1.0, t / 0.6);
        Ui.GA = in;

        g.fillGradient(0, 0, width, height, 0xFF0A0D1C, 0xFF181031);
        // северное сияние: три мягкие полосы, плавно плывущие вверх и вниз
        for (int i = 0; i < 3; i++) {
            int c = i == 1 ? acc2 : acc;
            float cy = height * (0.28f + 0.16f * i) + (float) Math.sin(t * 0.35 + i * 2.1) * 22f;
            int hh = 64 + i * 10;
            int tint = c & 0x00FFFFFF;
            g.fillGradient(0, (int) cy - hh, width, (int) cy, tint, tint | 0x30000000);
            g.fillGradient(0, (int) cy, width, (int) cy + hh, tint | 0x30000000, tint);
        }
        // звёзды
        for (int i = 0; i < 70; i++) {
            double sx = Math.abs(Math.sin(i * 12.9898) * 43758.5453) % 1.0, sy = Math.abs(Math.sin(i * 78.233) * 12543.123) % 1.0;
            int a = (int) (60 + 90 * (0.5 + 0.5 * Math.sin(t * (0.6 + (i % 5) * 0.3) + i)));
            Ui.fill(g, (int) (sx * width), (int) (sy * height * 0.8), (int) (sx * width) + 1, (int) (sy * height * 0.8) + 1, (a << 24) | 0xFFFFFF);
        }

        // часы и дата
        if (Config.setting("mainmenu", "clock") == 1) {
            String clock = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            float sc = 4.2f;
            int cw = Math.round(Ui.width(font, clock, true) * sc);
            Ui.text(g, font, clock, width / 2 - cw / 2, height / 2 - 62, 0xFFFFFFFF, sc, true, false);
            String date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()));
            date = date.isEmpty() ? date : Character.toUpperCase(date.charAt(0)) + date.substring(1);
            Ui.draw(g, font, date, width / 2 - Ui.w(font, date) / 2, height / 2 - 78, Ui.DIM, false);
        }

        // круглые кнопки
        int hover = -1;
        for (int i = 0; i < NAMES.length; i++) {
            int x = bx(i), y = by();
            boolean over = mx >= x && mx < x + 34 && my >= y && my < y + 34;
            if (over) hover = i;
            float h = hov[i].to(over ? 1f : 0f, 14f);
            int off = -Math.round(h * 2f);
            Ui.rrect(g, x, y + off, 34, 34, 17, Ui.lerp(0x50FFFFFF, (acc & 0x00FFFFFF) | 0xA0000000, h));
            Ui.glyph(g, ICONS[i], x + 9, y + 9 + off, 16, Ui.lerp(0xFFE8EAF2, 0xFFFFFFFF, h));
        }
        if (hover >= 0) {
            String n = NAMES[hover];
            Ui.draw(g, font, n, width / 2 - Ui.w(font, n) / 2, by() + 44, 0xFFFFFFFF, false);
        }

        // ник и метка клиента внизу
        String user = mc.getUser().getName();
        Ui.draw(g, font, user, width / 2 - Ui.w(font, user) / 2, height - 22, Ui.DIM, false);
        String brand = "Quarry";
        for (int i = 0; i < brand.length(); i++) {
            Ui.draw(g, font, brand.substring(i, i + 1), 10 + Ui.w(font, brand.substring(0, i)), height - 18,
                    Ui.lerp(acc, acc2, i / 5f), false);
        }
        Ui.GA = 1f;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        Minecraft mc = Minecraft.getInstance();
        for (int i = 0; i < NAMES.length; i++) {
            int x = bx(i), y = by();
            if (mx >= x && mx < x + 34 && my >= y && my < y + 34) {
                switch (i) {
                    case 0 -> mc.setScreen(new SelectWorldScreen(this));
                    case 1 -> mc.setScreen(new JoinMultiplayerScreen(this));
                    case 2 -> mc.setScreen(new OptionsScreen(this, mc.options));
                    case 3 -> mc.setScreen(new LanguageSelectScreen(this, mc.options, mc.getLanguageManager()));
                    default -> mc.stop();
                }
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }
}
