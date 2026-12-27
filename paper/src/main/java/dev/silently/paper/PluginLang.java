package dev.silently.paper;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Locale;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.translation.GlobalTranslator;
import net.kyori.adventure.translation.TranslationStore;
import org.bukkit.plugin.java.JavaPlugin;

/** Server-side translations so Paper clients see the same keys as the mod. */
public final class PluginLang {
    private static TranslationStore.StringBased<MessageFormat> store;

    private PluginLang() {
    }

    public static void install(JavaPlugin plugin) {
        store = TranslationStore.messageFormat(Key.key("silently", "translations"));
        register(plugin, Locale.US, "en_us.json");
        register(plugin, Locale.ENGLISH, "en_us.json");
        register(plugin, Locale.ROOT, "en_us.json");
        register(plugin, Locale.forLanguageTag("ru"), "ru_ru.json");
        register(plugin, Locale.forLanguageTag("ru-RU"), "ru_ru.json");
        GlobalTranslator.translator().addSource(store);
    }

    public static void uninstall() {
        if (store != null) {
            GlobalTranslator.translator().removeSource(store);
            store = null;
        }
    }

    public static Component line(String key, Component... args) {
        return Component.translatable(key, args);
    }

    public static Component translatableArgs(String key, Object... args) {
        if (args.length == 0) {
            return Component.translatable(key);
        }
        ComponentLike[] likes = new ComponentLike[args.length];
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            likes[i] = arg instanceof ComponentLike componentLike
                    ? componentLike
                    : Component.text(String.valueOf(arg));
        }
        return Component.translatable(key, likes);
    }

    public static Component num(int value) {
        return Component.text(String.valueOf(value));
    }

    private static void register(JavaPlugin plugin, Locale locale, String file) {
        String path = "assets/silently/lang/" + file;
        try (InputStream input = plugin.getResource(path)) {
            if (input == null) {
                plugin.getLogger().warning("Missing language file " + path);
                return;
            }
            JsonObject json = JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
            for (var entry : json.entrySet()) {
                String text = messageFormat(entry.getValue().getAsString());
                store.register(entry.getKey(), locale, new MessageFormat(text, locale));
            }
        } catch (Exception exception) {
            plugin.getLogger().warning("Could not load " + path + ": " + exception.getMessage());
        }
    }

    /** Minecraft lang files use %s. Adventure's MessageFormat uses {0}. */
    static String messageFormat(String text) {
        StringBuilder out = new StringBuilder(text.length() + 8);
        int index = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '%' && i + 1 < text.length() && text.charAt(i + 1) == 's') {
                out.append('{').append(index++).append('}');
                i++;
                continue;
            }
            if (c == '{' || c == '}') {
                out.append('\'').append(c).append('\'');
                continue;
            }
            out.append(c);
        }
        return out.toString();
    }
}