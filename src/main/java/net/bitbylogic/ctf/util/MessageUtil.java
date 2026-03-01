package net.bitbylogic.ctf.util;

import net.bitbylogic.ctf.SimpleCTF;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;

public class MessageUtil {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static SimpleCTF plugin;

    public static void init(@NotNull SimpleCTF pluginInstance) {
        plugin = pluginInstance;
    }

    public static @NotNull Component deserialize(@NotNull String message, @NotNull TagResolver.Single... resolvers) {
        return MINI_MESSAGE.deserialize(message, resolvers);
    }

    public static Component get(@NotNull String path, @NotNull TagResolver.Single... resolvers) {
        String plain = plugin.getMessagesConfiguration().getString("Messages." + path, "<red>Missing message: " + path);
        return deserialize(plain, resolvers);
    }

}
