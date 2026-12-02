package quarry.client;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/** Список друзей: подсвечиваются в никах, а PvP Safe не даёт по ним ударить. */
public class Friends {
    private static final Set<String> SET = new TreeSet<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("quarry_friends.txt");

    public static void init() {
        try {
            if (Files.exists(FILE)) for (String l : Files.readAllLines(FILE)) if (!l.isBlank()) SET.add(l.trim().toLowerCase(Locale.ROOT));
        } catch (Exception ignored) {
        }
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClientSide && Config.get("pvpsafe") && entity instanceof Player p && is(p.getName().getString())) {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
    }

    public static boolean is(String name) {
        return name != null && Config.get("friends") && SET.contains(name.toLowerCase(Locale.ROOT));
    }

    public static boolean add(String name) {
        boolean r = SET.add(name.toLowerCase(Locale.ROOT));
        save();
        return r;
    }

    public static boolean remove(String name) {
        boolean r = SET.remove(name.toLowerCase(Locale.ROOT));
        save();
        return r;
    }

    public static Set<String> all() {
        return SET;
    }

    private static void save() {
        try {
            Files.write(FILE, SET);
        } catch (Exception ignored) {
        }
    }
}
