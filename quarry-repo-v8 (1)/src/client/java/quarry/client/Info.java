package quarry.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

/** Небольшие данные для плашек худа: время сессии, сторона света, биом, свет, сервер. */
public class Info {
    private static long start = 0;

    public static void tick(Minecraft mc) {
        if (mc.player == null) start = 0;
        else if (start == 0) start = System.currentTimeMillis();
    }

    public static String session() {
        long s = start == 0 ? 0 : (System.currentTimeMillis() - start) / 1000;
        String t = s >= 3600 ? (s / 3600) + "h " + String.format("%02d", s % 3600 / 60) + "m" : (s / 60) + "m " + String.format("%02d", s % 60) + "s";
        return t + "   Kills " + Fx.kills;
    }

    public static String direction(Minecraft mc) {
        float heading = (Mth.wrapDegrees(mc.player.getYRot()) + 180f + 360f) % 360f;
        String[] n = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        return n[(int) ((heading + 22.5f) / 45f) % 8] + "  " + (int) heading + "\u00B0";
    }

    public static String biome(Minecraft mc) {
        try {
            BlockPos p = mc.player.blockPosition();
            return mc.level.getBiome(p).unwrapKey().map(k -> pretty(k.location().getPath())).orElse("?");
        } catch (Exception e) {
            return "?";
        }
    }

    public static String light(Minecraft mc) {
        try {
            return String.valueOf(mc.level.getMaxLocalRawBrightness(mc.player.blockPosition()));
        } catch (Exception e) {
            return "?";
        }
    }

    public static String server(Minecraft mc) {
        ServerData sd = mc.getCurrentServer();
        if (sd == null) return "Singleplayer";
        int n = mc.getConnection() != null ? mc.getConnection().getOnlinePlayers().size() : 0;
        return sd.ip + "   " + n + " online";
    }

    private static String pretty(String s) {
        StringBuilder b = new StringBuilder();
        for (String w : s.split("_")) {
            if (w.isEmpty()) continue;
            if (b.length() > 0) b.append(' ');
            b.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        }
        return b.toString();
    }
}
