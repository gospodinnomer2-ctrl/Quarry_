package quarry.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Что сейчас играет на компьютере (Spotify, браузер, любой плеер). Работает только в Windows:
 * один фоновый процесс PowerShell читает системную информацию о воспроизведении и пишет по строке раз в две секунды.
 */
public class Media {
    private static final String SCRIPT = "WwBDAG8AbgBzAG8AbABlAF0AOgA6AE8AdQB0AHAAdQB0AEUAbgBjAG8AZABpAG4AZwAgAD0AIABbAFMAeQBzAHQAZQBtAC4AVABlAHgAdAAuAEUAbgBjAG8AZABpAG4AZwBdADoAOgBVAFQARgA4AAoAQQBkAGQALQBUAHkAcABlACAALQBBAHMAcwBlAG0AYgBsAHkATgBhAG0AZQAgAFMAeQBzAHQAZQBtAC4AUgB1AG4AdABpAG0AZQAuAFcAaQBuAGQAbwB3AHMAUgB1AG4AdABpAG0AZQAKACQAYQBzAFQAYQBzAGsAIAA9ACAAKABbAFMAeQBzAHQAZQBtAC4AVwBpAG4AZABvAHcAcwBSAHUAbgB0AGkAbQBlAFMAeQBzAHQAZQBtAEUAeAB0AGUAbgBzAGkAbwBuAHMAXQAuAEcAZQB0AE0AZQB0AGgAbwBkAHMAKAApACAAfAAgAD8AIAB7ACAAJABfAC4ATgBhAG0AZQAgAC0AZQBxACAAJwBBAHMAVABhAHMAawAnACAALQBhAG4AZAAgACQAXwAuAEcAZQB0AFAAYQByAGEAbQBlAHQAZQByAHMAKAApAC4AQwBvAHUAbgB0ACAALQBlAHEAIAAxACAALQBhAG4AZAAgACQAXwAuAEcAZQB0AFAAYQByAGEAbQBlAHQAZQByAHMAKAApAFsAMABdAC4AUABhAHIAYQBtAGUAdABlAHIAVAB5AHAAZQAuAE4AYQBtAGUAIAAtAGUAcQAgACcASQBBAHMAeQBuAGMATwBwAGUAcgBhAHQAaQBvAG4AYAAxACcAIAB9ACkAWwAwAF0ACgBmAHUAbgBjAHQAaQBvAG4AIABBAHcAYQBpAHQAKAAkAG8AcAAsACAAJAB0ACkAIAB7ACAAJABtACAAPQAgACQAYQBzAFQAYQBzAGsALgBNAGEAawBlAEcAZQBuAGUAcgBpAGMATQBlAHQAaABvAGQAKAAkAHQAKQA7ACAAJAB0AGEAcwBrACAAPQAgACQAbQAuAEkAbgB2AG8AawBlACgAJABuAHUAbABsACwAIABAACgAJABvAHAAKQApADsAIAAkAHQAYQBzAGsALgBXAGEAaQB0ACgALQAxACkAIAB8ACAATwB1AHQALQBOAHUAbABsADsAIAAkAHQAYQBzAGsALgBSAGUAcwB1AGwAdAAgAH0ACgBbAHYAbwBpAGQAXQBbAFcAaQBuAGQAbwB3AHMALgBNAGUAZABpAGEALgBDAG8AbgB0AHIAbwBsAC4ARwBsAG8AYgBhAGwAUwB5AHMAdABlAG0ATQBlAGQAaQBhAFQAcgBhAG4AcwBwAG8AcgB0AEMAbwBuAHQAcgBvAGwAcwBTAGUAcwBzAGkAbwBuAE0AYQBuAGEAZwBlAHIALABXAGkAbgBkAG8AdwBzAC4ATQBlAGQAaQBhAC4AQwBvAG4AdAByAG8AbAAsAEMAbwBuAHQAZQBuAHQAVAB5AHAAZQA9AFcAaQBuAGQAbwB3AHMAUgB1AG4AdABpAG0AZQBdAAoAJABtAGcAcgAgAD0AIABBAHcAYQBpAHQAIAAoAFsAVwBpAG4AZABvAHcAcwAuAE0AZQBkAGkAYQAuAEMAbwBuAHQAcgBvAGwALgBHAGwAbwBiAGEAbABTAHkAcwB0AGUAbQBNAGUAZABpAGEAVAByAGEAbgBzAHAAbwByAHQAQwBvAG4AdAByAG8AbABzAFMAZQBzAHMAaQBvAG4ATQBhAG4AYQBnAGUAcgBdADoAOgBSAGUAcQB1AGUAcwB0AEEAcwB5AG4AYwAoACkAKQAgACgAWwBXAGkAbgBkAG8AdwBzAC4ATQBlAGQAaQBhAC4AQwBvAG4AdAByAG8AbAAuAEcAbABvAGIAYQBsAFMAeQBzAHQAZQBtAE0AZQBkAGkAYQBUAHIAYQBuAHMAcABvAHIAdABDAG8AbgB0AHIAbwBsAHMAUwBlAHMAcwBpAG8AbgBNAGEAbgBhAGcAZQByAF0AKQAKAHcAaABpAGwAZQAgACgAJAB0AHIAdQBlACkAIAB7AAoAIAAgAHQAcgB5ACAAewAKACAAIAAgACAAJABzACAAPQAgACQAbQBnAHIALgBHAGUAdABDAHUAcgByAGUAbgB0AFMAZQBzAHMAaQBvAG4AKAApAAoAIAAgACAAIABpAGYAIAAoACQAcwApACAAewAKACAAIAAgACAAIAAgACQAcAAgAD0AIABBAHcAYQBpAHQAIAAoACQAcwAuAFQAcgB5AEcAZQB0AE0AZQBkAGkAYQBQAHIAbwBwAGUAcgB0AGkAZQBzAEEAcwB5AG4AYwAoACkAKQAgACgAWwBXAGkAbgBkAG8AdwBzAC4ATQBlAGQAaQBhAC4AQwBvAG4AdAByAG8AbAAuAEcAbABvAGIAYQBsAFMAeQBzAHQAZQBtAE0AZQBkAGkAYQBUAHIAYQBuAHMAcABvAHIAdABDAG8AbgB0AHIAbwBsAHMAUwBlAHMAcwBpAG8AbgBNAGUAZABpAGEAUAByAG8AcABlAHIAdABpAGUAcwBdACkACgAgACAAIAAgACAAIAAkAGkAIAA9ACAAJABzAC4ARwBlAHQAUABsAGEAeQBiAGEAYwBrAEkAbgBmAG8AKAApADsAIAAkAHQAIAA9ACAAJABzAC4ARwBlAHQAVABpAG0AZQBsAGkAbgBlAFAAcgBvAHAAZQByAHQAaQBlAHMAKAApAAoAIAAgACAAIAAgACAAWwBDAG8AbgBzAG8AbABlAF0AOgA6AFcAcgBpAHQAZQBMAGkAbgBlACgAKAAkAHAALgBUAGkAdABsAGUAIAAtAHIAZQBwAGwAYQBjAGUAIAAnAFwAfAAnACwAJwAgACcAKQAgACsAIAAnAHwAJwAgACsAIAAoACQAcAAuAEEAcgB0AGkAcwB0ACAALQByAGUAcABsAGEAYwBlACAAJwBcAHwAJwAsACcAIAAnACkAIAArACAAJwB8ACcAIAArACAAJABpAC4AUABsAGEAeQBiAGEAYwBrAFMAdABhAHQAdQBzACAAKwAgACcAfAAnACAAKwAgAFsAaQBuAHQAXQAkAHQALgBQAG8AcwBpAHQAaQBvAG4ALgBUAG8AdABhAGwAUwBlAGMAbwBuAGQAcwAgACsAIAAnAHwAJwAgACsAIABbAGkAbgB0AF0AJAB0AC4ARQBuAGQAVABpAG0AZQAuAFQAbwB0AGEAbABTAGUAYwBvAG4AZABzACkACgAgACAAIAAgAH0AIABlAGwAcwBlACAAewAgAFsAQwBvAG4AcwBvAGwAZQBdADoAOgBXAHIAaQB0AGUATABpAG4AZQAoACcAfAB8AE4AbwBuAGUAfAAwAHwAMAAnACkAIAB9AAoAIAAgAH0AIABjAGEAdABjAGgAIAB7ACAAWwBDAG8AbgBzAG8AbABlAF0AOgA6AFcAcgBpAHQAZQBMAGkAbgBlACgAJwB8AHwATgBvAG4AZQB8ADAAfAAwACcAKQAgAH0ACgAgACAAUwB0AGEAcgB0AC0AUwBsAGUAZQBwACAALQBTAGUAYwBvAG4AZABzACAAMgAKAH0ACgA=";
    private static volatile String title = "", artist = "";
    private static volatile boolean playing = false;
    private static volatile int pos = 0, dur = 0;
    private static volatile long stamp = 0;
    private static boolean started = false;

    public static void tick(Minecraft mc) {
        if (started || !Config.get("hud_media")) return;
        if (!System.getProperty("os.name", "").toLowerCase().contains("win")) return;
        started = true;
        Thread t = new Thread(() -> {
            try {
                Process p = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-WindowStyle", "Hidden",
                        "-ExecutionPolicy", "Bypass", "-EncodedCommand", SCRIPT).redirectErrorStream(true).start();
                Runtime.getRuntime().addShutdownHook(new Thread(p::destroy));
                try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = r.readLine()) != null) {
                        String[] a = line.split("\\|", -1);
                        if (a.length < 5) continue;
                        title = a[0].trim();
                        artist = a[1].trim();
                        playing = a[2].trim().equalsIgnoreCase("Playing");
                        pos = parse(a[3]);
                        dur = parse(a[4]);
                        stamp = System.currentTimeMillis();
                    }
                }
            } catch (Exception ignored) {
                // PowerShell недоступен: плашка просто не появится
            }
        }, "quarry-media");
        t.setDaemon(true);
        t.start();
    }

    private static int parse(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    /** Рисует карточку и возвращает её рамку {x, y, w, h} или null, если ничего не играет. */
    public static int[] render(GuiGraphics ctx, Font font, int sw, int sh, int acc, int acc2, Smooth fade) {
        boolean show = Config.get("hud_media") && !title.isEmpty() && System.currentTimeMillis() - stamp < 8000;
        float p = fade.to(show ? 1f : 0f, 12f);
        if (p <= 0.01f) return null;
        String t = Ui.trim(font, title, 150), a = Ui.trim(font, artist.isEmpty() ? "-" : artist, 150);
        int w = Math.max(Ui.width(font, t, true), Ui.w(font, a)) + 54;
        int h = 34;
        double[] f = Config.HUD_POS.get("media");
        int x = f != null ? (int) Math.round(f[0]) : sw / 2 - w / 2;
        int y = f != null ? (int) Math.round(f[1]) : 26 - Math.round((1f - p) * 10f);
        x = Math.max(0, Math.min(sw - w, x));
        y = Math.max(0, Math.min(sh - h, y));
        Ui.GA = p;
        Ui.rrect(ctx, x, y, w, h, 10, Ui.HUD_BG);
        Ui.rrect(ctx, x + 6, y + 6, 22, 22, 11, (acc & 0x00FFFFFF) | 0x40000000);
        if (playing) {
            Ui.rrect(ctx, x + 14, y + 12, 2, 10, 1, acc);
            Ui.rrect(ctx, x + 19, y + 12, 2, 10, 1, acc);
        } else {
            for (int i = 0; i < 9; i++) Ui.fill(ctx, x + 15 + i / 2, y + 12 + i, x + 16 + i / 2 + 1, y + 13 + i, acc);
        }
        Ui.text(ctx, font, t, x + 34, y + 5, 0xFFFFFFFF, 1f, true, false);
        Ui.draw(ctx, font, a, x + 34, y + 17, Ui.DIM, false);
        if (Config.setting("hud_media", "bar") == 1 && dur > 0) {
            float cur = pos + (playing ? (System.currentTimeMillis() - stamp) / 1000f : 0f);
            float fr = Math.max(0f, Math.min(1f, cur / dur));
            Ui.rrect(ctx, x + 34, y + 28, w - 44, 2, 1, 0x40FFFFFF);
            Ui.rrect(ctx, x + 34, y + 28, Math.max(2, Math.round((w - 44) * fr)), 2, 1, Ui.lerp(acc, acc2, fr));
        }
        Ui.GA = 1f;
        return new int[]{x, y, w, h};
    }
}
