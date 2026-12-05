package dev.ipseucz.koraquest.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.ChatColor;

import java.text.NumberFormat;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Text {
    private static final Pattern HEX = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private static final Pattern LEGACY_CODE = Pattern.compile("[&§]([0-9A-Fa-fK-Ok-oRr])");
    private static final Pattern MINI_TAG = Pattern.compile("<[a-zA-Z/#!][^>]*>");
    private static final NumberFormat NUMBER = NumberFormat.getIntegerInstance(Locale.US);
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY_SECTION = LegacyComponentSerializer.builder()
            .character('§')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private Text() {
    }

    /**
     * Parses mixed MiniMessage and legacy (&#RRGGBB / &a) text into an Adventure Component.
     * Supports MiniMessage tags like <gradient>, <font:koraquest:gui>, <shadow>, <bold>, etc.
     */
    public static Component component(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        if (MINI_TAG.matcher(input).find()) {
            String converted = legacyToMiniMessage(input);
            try {
                return MINI_MESSAGE.deserialize(converted)
                        .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
            } catch (Exception ignored) {
                // Fall back to legacy parser if user wrote an unescaped '<' in custom text.
            }
        }
        return LEGACY_SECTION.deserialize(color(input))
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    /**
     * Parses text for GUI/chat without forcing italic false (useful for chat/titles where defaults are clean).
     */
    public static Component chatComponent(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        if (MINI_TAG.matcher(input).find()) {
            String converted = legacyToMiniMessage(input);
            try {
                return MINI_MESSAGE.deserialize(converted);
            } catch (Exception ignored) {
                // Fall through to legacy serializer.
            }
        }
        return LEGACY_SECTION.deserialize(color(input));
    }

    /** Strips all legacy and MiniMessage formatting into clean plain text (ideal for Bedrock forms). */
    public static String plain(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        return PlainTextComponentSerializer.plainText().serialize(chatComponent(input));
    }

    @SuppressWarnings("deprecation")
    public static String color(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        if (MINI_TAG.matcher(input).find()) {
            try {
                return LEGACY_SECTION.serialize(MINI_MESSAGE.deserialize(legacyToMiniMessage(input)));
            } catch (Exception ignored) {
                // Fall through to legacy color translation.
            }
        }
        Matcher matcher = HEX.matcher(input);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            String hex = matcher.group(1);
            StringBuilder replacement = new StringBuilder("§x");
            for (char character : hex.toCharArray()) {
                replacement.append('§').append(character);
            }
            matcher.appendReplacement(buffer, Matcher.quoteReplacement(replacement.toString()));
        }
        matcher.appendTail(buffer);
        return ChatColor.translateAlternateColorCodes('&', buffer.toString());
    }

    private static String legacyToMiniMessage(String input) {
        String withHex = HEX.matcher(input).replaceAll("<#$1>");
        Matcher matcher = LEGACY_CODE.matcher(withHex);
        StringBuilder out = new StringBuilder(withHex.length() + 16);
        int last = 0;
        while (matcher.find()) {
            out.append(withHex, last, matcher.start());
            char code = Character.toLowerCase(matcher.group(1).charAt(0));
            String tag = switch (code) {
                case '0' -> "<black>";
                case '1' -> "<dark_blue>";
                case '2' -> "<dark_green>";
                case '3' -> "<dark_aqua>";
                case '4' -> "<dark_red>";
                case '5' -> "<dark_purple>";
                case '6' -> "<gold>";
                case '7' -> "<gray>";
                case '8' -> "<dark_gray>";
                case '9' -> "<blue>";
                case 'a' -> "<green>";
                case 'b' -> "<aqua>";
                case 'c' -> "<red>";
                case 'd' -> "<light_purple>";
                case 'e' -> "<yellow>";
                case 'f' -> "<white>";
                case 'k' -> "<obfuscated>";
                case 'l' -> "<bold>";
                case 'm' -> "<strikethrough>";
                case 'n' -> "<underlined>";
                case 'o' -> "<italic>";
                case 'r' -> "<reset>";
                default -> matcher.group(0);
            };
            out.append(tag);
            last = matcher.end();
        }
        out.append(withHex, last, withHex.length());
        return out.toString();
    }

    public static String placeholders(String input, Map<String, String> placeholders) {
        if (input == null || input.isEmpty() || placeholders == null || placeholders.isEmpty()) {
            return input == null ? "" : input;
        }
        String result = input;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            result = result.replace(entry.getKey(), entry.getValue() == null ? "" : entry.getValue());
        }
        return result;
    }

    public static String formatNumber(long number) {
        synchronized (NUMBER) {
            return NUMBER.format(number);
        }
    }

    public static String formatDuration(long millis) {
        Duration duration = Duration.ofMillis(Math.max(0L, millis));
        long days = duration.toDays();
        long hours = duration.minusDays(days).toHours();
        long minutes = duration.minusDays(days).minusHours(hours).toMinutes();
        long seconds = duration.minusDays(days).minusHours(hours).minusMinutes(minutes).toSeconds();
        if (days > 0L) {
            return String.format(Locale.ROOT, "%dd %02d:%02d:%02d", days, hours, minutes, seconds);
        }
        return String.format(Locale.ROOT, "%02d:%02d:%02d", hours, minutes, seconds);
    }
}
