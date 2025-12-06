package org.skyisland.item.skin;

import net.kyori.adventure.text.Component;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.skyisland.item.skin.item.ItemSkinDescription;

import java.util.List;
import java.util.Optional;

public class SkinPatternComponent {

    private final ItemSkinDescription.NamespaceKeyProvider namespaceKeyProvider;
    private final TemplateItem templateItem;

    public SkinPatternComponent(JavaPlugin plugin, TemplateItem templateItem) {
        this.templateItem = templateItem;
        this.namespaceKeyProvider = ItemSkinDescription.NamespaceKeyProvider.createProvider(plugin, "pattern");
    }

    public Optional<ItemSkinDescription> getSkinDescription(ItemStack pattern) {
        return ItemSkinDescription.getItemSkinDescription(namespaceKeyProvider, pattern.getPersistentDataContainer());
    }

    public ItemStack createPattern(ItemSkinDescription skinIdentifier) {
        var pattern = templateItem.get();
        pattern.setAmount(1);
        pattern.editPersistentDataContainer(editor -> skinIdentifier.saveItemSkinDescription(namespaceKeyProvider, editor));
        pattern.editMeta(ItemMeta.class, meta ->
            meta.lore(List.of(
                    Component.translatable(skinIdentifier.translateName())
            ))
        );
        return pattern;
    }

    public boolean isTemplate(ItemStack item) {
        return templateItem.test(item);
    }

}
