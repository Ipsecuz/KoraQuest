package dev.ipseucz.koraquest.util;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * Paper 1.21.11 Adventure-native ItemBuilder with full Resource Pack support:
 * item_model (1.21.4+), tooltip_style (1.21.2+), hide_tooltip (1.20.5+),
 * enchantment_glint_override (1.20.5+), and legacy CustomModelData fallback.
 */
public final class ItemBuilder {
    private final ItemStack item;
    private final ItemMeta meta;

    public ItemBuilder(Material material) {
        Material safe = material == null || material == Material.AIR ? Material.BARRIER : material;
        this.item = new ItemStack(safe);
        this.meta = item.getItemMeta();
        applyDefaultFlags();
    }

    private ItemBuilder(ItemStack base) {
        this.item = base == null || base.getType().isAir() ? new ItemStack(Material.BARRIER) : base.clone();
        this.meta = item.getItemMeta();
        applyDefaultFlags();
    }

    public static ItemBuilder from(ItemStack stack) {
        return new ItemBuilder(stack);
    }

    private void applyDefaultFlags() {
        if (meta != null) {
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_UNBREAKABLE,
                    ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
        }
    }

    public ItemBuilder name(String name) {
        if (meta != null) {
            meta.displayName(Text.component(name == null ? "" : name));
        }
        return this;
    }

    public ItemBuilder lore(List<String> lines) {
        if (meta == null) {
            return this;
        }
        List<Component> lore = new ArrayList<>();
        if (lines != null) {
            for (String line : lines) {
                lore.add(Text.component(line == null ? "" : line));
            }
        }
        meta.lore(lore);
        return this;
    }

    /** Sets Minecraft 1.21.4+ minecraft:item_model component (e.g. "koraquest:ui/btn_next"). */
    public ItemBuilder itemModel(String namespacedKey) {
        if (meta == null || namespacedKey == null || namespacedKey.isBlank()) {
            return this;
        }
        NamespacedKey key = NamespacedKey.fromString(namespacedKey.trim().toLowerCase(java.util.Locale.ROOT));
        if (key != null) {
            try {
                meta.setItemModel(key);
            } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
                // Safe fallback if running on an older 1.21.1 server without setItemModel.
            }
        }
        return this;
    }

    /** Sets legacy integer CustomModelData fallback when > 0. */
    @SuppressWarnings("deprecation")
    public ItemBuilder customModelData(int value) {
        if (meta != null && value > 0) {
            meta.setCustomModelData(value);
        }
        return this;
    }

    /** Sets Minecraft 1.21.2+ minecraft:tooltip_style component (e.g. "koraquest:hard"). */
    public ItemBuilder tooltipStyle(String namespacedKey) {
        if (meta == null || namespacedKey == null || namespacedKey.isBlank()) {
            return this;
        }
        NamespacedKey key = NamespacedKey.fromString(namespacedKey.trim().toLowerCase(java.util.Locale.ROOT));
        if (key != null) {
            try {
                meta.setTooltipStyle(key);
            } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
                // Safe fallback on servers without setTooltipStyle.
            }
        }
        return this;
    }

    /** Hides the entire hover tooltip (ideal for invisible RSP menu filler slots). */
    public ItemBuilder hideTooltip(boolean hide) {
        if (meta != null && hide) {
            try {
                meta.setHideTooltip(true);
            } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
                // Safe fallback.
            }
        }
        return this;
    }

    /** Overrides enchantment glint cleanly without adding fake enchantments. */
    public ItemBuilder glow(boolean enabled) {
        if (meta != null && enabled) {
            try {
                meta.setEnchantmentGlintOverride(true);
            } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
                // Safe fallback.
            }
        }
        return this;
    }

    public ItemStack build() {
        if (meta != null) {
            item.setItemMeta(meta);
        }
        return item;
    }
}
