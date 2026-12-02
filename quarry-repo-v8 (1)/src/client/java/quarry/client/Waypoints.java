package quarry.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Метки мест: хранятся в файле отдельно для каждого сервера или мира, рисуются на экране. Точка смерти ставится сама. */
public class Waypoints {
    private record Wp(String world, String name, double x, double y, double z) {
    }

    private static final List<Wp> LIST = new ArrayList<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("quarry_waypoints.txt");
    private static boolean loaded = false, wasDead = false;
    private static double lx, ly, lz;

    private static void load() {
        if (loaded) return;
        loaded = true;
        try {
            if (Files.exists(FILE)) {
                for (String l : Files.readAllLines(FILE)) {
                    String[] p = l.split(";");
                    if (p.length == 5) LIST.add(new Wp(p[0], p[1], Double.parseDouble(p[2]), Double.parseDouble(p[3]), Double.parseDouble(p[4])));
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static void save() {
        try {
            List<String> out = new ArrayList<>();
            for (Wp w : LIST) out.add(w.world() + ";" + w.name() + ";" + w.x() + ";" + w.y() + ";" + w.z());
            Files.write(FILE, out);
        } catch (Exception ignored) {
        }
    }

    private static String world(Minecraft mc) {
        return mc.getCurrentServer() != null ? mc.getCurrentServer().ip.replace(";", "") : "local";
    }

    public static void add(Minecraft mc, String name, double x, double y, double z) {
        load();
        String w = world(mc);
        LIST.removeIf(p -> p.world().equals(w) && p.name().equalsIgnoreCase(name));
        LIST.add(new Wp(w, name.replace(";", ""), x, y, z));
        save();
    }

    public static boolean remove(Minecraft mc, String name) {
        load();
        String w = world(mc);
        boolean r = LIST.removeIf(p -> p.world().equals(w) && p.name().equalsIgnoreCase(name));
        save();
        return r;
    }

    public static void clear(Minecraft mc) {
        load();
        String w = world(mc);
        LIST.removeIf(p -> p.world().equals(w));
        save();
    }

    public static List<String> names(Minecraft mc) {
        load();
        List<String> r = new ArrayList<>();
        String w = world(mc);
        for (Wp p : LIST) {
            if (p.world().equals(w)) r.add(p.name() + "  " + Math.round(p.x()) + " " + Math.round(p.y()) + " " + Math.round(p.z()));
        }
        return r;
    }

    public static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        boolean dead = mc.player.isDeadOrDying();
        if (dead && !wasDead && Config.get("waypoints")) add(mc, "Death", lx, ly, lz);
        if (!dead) {
            lx = mc.player.getX();
            ly = mc.player.getY();
            lz = mc.player.getZ();
        }
        wasDead = dead;
    }

    public static void render(GuiGraphics ctx, Minecraft mc, Font font) {
        if (!Config.get("waypoints") || mc.player == null || mc.level == null) return;
        load();
        String w = world(mc);
        float size = Config.setting("waypoints", "size") / 100f;
        boolean dist = Config.setting("waypoints", "dist") == 1;
        int acc = Config.accent();
        for (Wp p : LIST) {
            if (!p.world().equals(w)) continue;
            float[] s = Nametags.project(p.x() + 0.5, p.y() + 1.4, p.z() + 0.5, ctx.guiWidth(), ctx.guiHeight());
            if (s == null) continue;
            double d = Math.sqrt(mc.player.distanceToSqr(p.x(), p.y(), p.z()));
            String label = dist ? p.name() + "  " + Math.round(d) + "m" : p.name();
            int tw = Ui.w(font, label);
            ctx.pose().pushPose();
            ctx.pose().translate(s[0], s[1], 0f);
            ctx.pose().scale(size, size, 1f);
            Ui.rrect(ctx, -tw / 2 - 7, -22, tw + 14, 17, 8, Ui.HUD_BG);
            Ui.draw(ctx, font, label, -tw / 2, -17, 0xFFFFFFFF, false);
            Ui.draw(ctx, font, "\u25C6", -Ui.w(font, "\u25C6") / 2, -5, acc, false);
            ctx.pose().popPose();
        }
    }
}
