package dev.ipseucz.koraquest.util;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;

import java.util.Locale;

/**
 * Sound helper compatible with Minecraft 1.21.11 Registry sounds AND custom
 * Resource Pack namespaced sounds (e.g. "koraquest:quest.complete").
 */
public final class SoundUtil {
    private SoundUtil() {
    }

    public static void play(Player player, String soundSpec, float volume, float pitch) {
        if (player == null || !player.isOnline() || soundSpec == null || soundSpec.isBlank()) {
            return;
        }
        String trimmed = soundSpec.trim();
        if (trimmed.equalsIgnoreCase("NONE") || trimmed.equals("-")) {
            return;
        }
        // Custom namespaced sound (e.g. koraquest:quest.complete or minecraft:ui.button.click)
        if (trimmed.contains(":")) {
            player.playSound(player.getLocation(), trimmed.toLowerCase(Locale.ROOT), SoundCategory.MASTER, volume, pitch);
            return;
        }
        // Dot-separated vanilla key without namespace (e.g. ui.button.click)
        if (trimmed.contains(".")) {
            player.playSound(player.getLocation(), "minecraft:" + trimmed.toLowerCase(Locale.ROOT), SoundCategory.MASTER, volume, pitch);
            return;
        }
        // Legacy enum name (e.g. ENTITY_PLAYER_LEVELUP -> entity.player.levelup)
        String keyPath = trimmed.toLowerCase(Locale.ROOT).replace('_', '.');
        NamespacedKey namespacedKey = NamespacedKey.minecraft(keyPath);
        Sound registered = Registry.SOUNDS.get(namespacedKey);
        if (registered != null) {
            player.playSound(player.getLocation(), registered, SoundCategory.MASTER, volume, pitch);
            return;
        }
        // Fallback: play raw sound string so client resolves it if mapped.
        player.playSound(player.getLocation(), namespacedKey.asString(), SoundCategory.MASTER, volume, pitch);
    }
}
