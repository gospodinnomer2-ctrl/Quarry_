package quarry.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Команды: /wp, /friend, /quarry (профили настроек). */
public class Commands {
    public static void init() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> {
            dispatcher.register(ClientCommandManager.literal("wp")
                    .then(ClientCommandManager.literal("add").then(ClientCommandManager.argument("name", StringArgumentType.word()).executes(c -> {
                        Minecraft mc = Minecraft.getInstance();
                        Waypoints.add(mc, StringArgumentType.getString(c, "name"), mc.player.getX(), mc.player.getY(), mc.player.getZ());
                        c.getSource().sendFeedback(Component.literal("Waypoint added"));
                        return 1;
                    })))
                    .then(ClientCommandManager.literal("del").then(ClientCommandManager.argument("name", StringArgumentType.word()).executes(c -> {
                        boolean ok = Waypoints.remove(Minecraft.getInstance(), StringArgumentType.getString(c, "name"));
                        c.getSource().sendFeedback(Component.literal(ok ? "Waypoint removed" : "No such waypoint"));
                        return 1;
                    })))
                    .then(ClientCommandManager.literal("list").executes(c -> {
                        List<String> l = Waypoints.names(Minecraft.getInstance());
                        c.getSource().sendFeedback(Component.literal(l.isEmpty() ? "No waypoints" : String.join("\n", l)));
                        return 1;
                    }))
                    .then(ClientCommandManager.literal("clear").executes(c -> {
                        Waypoints.clear(Minecraft.getInstance());
                        c.getSource().sendFeedback(Component.literal("Waypoints cleared"));
                        return 1;
                    })));

            dispatcher.register(ClientCommandManager.literal("friend")
                    .then(ClientCommandManager.literal("add").then(ClientCommandManager.argument("name", StringArgumentType.word()).executes(c -> {
                        Friends.add(StringArgumentType.getString(c, "name"));
                        c.getSource().sendFeedback(Component.literal("Friend added"));
                        return 1;
                    })))
                    .then(ClientCommandManager.literal("del").then(ClientCommandManager.argument("name", StringArgumentType.word()).executes(c -> {
                        boolean ok = Friends.remove(StringArgumentType.getString(c, "name"));
                        c.getSource().sendFeedback(Component.literal(ok ? "Friend removed" : "No such friend"));
                        return 1;
                    })))
                    .then(ClientCommandManager.literal("list").executes(c -> {
                        c.getSource().sendFeedback(Component.literal(Friends.all().isEmpty() ? "No friends" : String.join(", ", Friends.all())));
                        return 1;
                    })));

            dispatcher.register(ClientCommandManager.literal("quarry")
                    .then(ClientCommandManager.literal("save").then(ClientCommandManager.argument("name", StringArgumentType.word()).executes(c -> {
                        String n = safe(StringArgumentType.getString(c, "name"));
                        try {
                            Config.save();
                            Path dir = dir();
                            Files.createDirectories(dir);
                            Files.copy(Config.file(), dir.resolve(n + ".json"), StandardCopyOption.REPLACE_EXISTING);
                            c.getSource().sendFeedback(Component.literal("Profile saved: " + n));
                        } catch (Exception e) {
                            c.getSource().sendFeedback(Component.literal("Could not save profile"));
                        }
                        return 1;
                    })))
                    .then(ClientCommandManager.literal("load").then(ClientCommandManager.argument("name", StringArgumentType.word()).executes(c -> {
                        String n = safe(StringArgumentType.getString(c, "name"));
                        try {
                            Path f = dir().resolve(n + ".json");
                            if (!Files.exists(f)) {
                                c.getSource().sendFeedback(Component.literal("No such profile"));
                                return 1;
                            }
                            Files.copy(f, Config.file(), StandardCopyOption.REPLACE_EXISTING);
                            Config.load();
                            c.getSource().sendFeedback(Component.literal("Profile loaded: " + n));
                        } catch (Exception e) {
                            c.getSource().sendFeedback(Component.literal("Could not load profile"));
                        }
                        return 1;
                    })))
                    .then(ClientCommandManager.literal("list").executes(c -> {
                        List<String> names = new ArrayList<>();
                        try (Stream<Path> s = Files.exists(dir()) ? Files.list(dir()) : Stream.<Path>empty()) {
                            s.forEach(p -> {
                                String f = p.getFileName().toString();
                                if (f.endsWith(".json")) names.add(f.substring(0, f.length() - 5));
                            });
                        } catch (Exception ignored) {
                        }
                        c.getSource().sendFeedback(Component.literal(names.isEmpty() ? "No profiles" : String.join(", ", names)));
                        return 1;
                    })));
        });
    }

    private static Path dir() {
        return Config.file().getParent().resolve("quarry_profiles");
    }

    private static String safe(String s) {
        return s.replaceAll("[^A-Za-z0-9_-]", "_");
    }
}
