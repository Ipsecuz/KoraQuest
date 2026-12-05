package dev.ipseucz.koraquest.model;

import org.bukkit.Material;

/**
 * Configurable item appearance supporting vanilla materials, external item plugins
 * (itemsadder:, nexo:, oraxen:, craftengine:, mmoitems:, head:), and Minecraft 1.21.11
 * Resource Pack components (item_model, custom_model_data, tooltip_style, hide_tooltip, glow).
 */
public record ItemSpec(
        Material material,
        String iconSpec,
        String itemModel,
        int customModelData,
        String tooltipStyle,
        boolean hideTooltip,
        boolean glow
) {
    public ItemSpec {
        material = material == null || material.isAir() ? Material.BOOK : material;
        iconSpec = iconSpec == null ? material.name() : iconSpec.trim();
        itemModel = itemModel == null ? "" : itemModel.trim();
        customModelData = Math.max(0, customModelData);
        tooltipStyle = tooltipStyle == null ? "" : tooltipStyle.trim();
    }

    public static ItemSpec simple(Material material) {
        return new ItemSpec(material, material == null ? "BOOK" : material.name(), "", 0, "", false, false);
    }

    public ItemSpec withTooltipStyle(String style) {
        return new ItemSpec(material, iconSpec, itemModel, customModelData, style, hideTooltip, glow);
    }

    public ItemSpec withGlow(boolean value) {
        return new ItemSpec(material, iconSpec, itemModel, customModelData, tooltipStyle, hideTooltip, value);
    }
}
