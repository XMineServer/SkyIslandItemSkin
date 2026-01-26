package org.skyisland.item.skin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.skyisland.item.skin.item.ItemSkinDescription;

import java.util.List;
import java.util.Optional;

public class SkinPatternComponent {

    private final ItemSkinDescription.NamespaceKeyProvider namespaceKeyProvider;
    private final TemplateItem templateItem;
    private final String nameTranslate;
    private final List<String> loreTranslate;

    public SkinPatternComponent(JavaPlugin plugin, TemplateItem templateItem, String nameTranslate, List<String> loreTranslate) {
        this.templateItem = templateItem;
        this.namespaceKeyProvider = ItemSkinDescription.NamespaceKeyProvider.createProvider(plugin, "pattern");
        this.nameTranslate = nameTranslate;
        this.loreTranslate = loreTranslate;
    }

    public Optional<ItemSkinDescription> getSkinDescription(ItemStack pattern) {
        return ItemSkinDescription.getItemSkinDescription(namespaceKeyProvider, pattern.getPersistentDataContainer());
    }

    public ItemStack createPattern(ItemSkinDescription skinIdentifier) {
        var pattern = templateItem.get();
        pattern.setAmount(1);
        pattern.editPersistentDataContainer(editor -> skinIdentifier.saveItemSkinDescription(namespaceKeyProvider, editor));
        pattern.editMeta(ItemMeta.class, meta -> {
            meta.customName(formatText(nameTranslate, skinIdentifier));
            meta.lore(loreTranslate.stream().map(line -> formatText(line, skinIdentifier)).toList());
        });
        return pattern;
    }

    private Component formatText(String translate, ItemSkinDescription skinIdentifier) {
        var itemName = skinIdentifier.itemSkin().itemKey().getName();
        return Component.translatable(
                translate,
                Component.translatable(skinIdentifier.translateName()).style(Style.empty().color(TextColor.color(0xC54FC)).decoration(TextDecoration.ITALIC, false)),
                itemName.style(Style.empty().color(TextColor.color(0x9D9D97)).decoration(TextDecoration.ITALIC, false))
        ).style(Style.empty().color(TextColor.color(0xFFFFFF)).decoration(TextDecoration.ITALIC, false));
    }

}
