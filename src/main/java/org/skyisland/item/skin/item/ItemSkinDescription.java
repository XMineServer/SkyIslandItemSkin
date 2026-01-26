package org.skyisland.item.skin.item;

import io.papermc.paper.persistence.PersistentDataContainerView;
import lombok.Builder;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

@Builder
public record ItemSkinDescription(
        @NotNull
        ItemSkin itemSkin,
        String itemModel,
        @NotNull
        String translateName,
        boolean colored
) {

    public NamespacedKey itemModelKey() {
        return NamespacedKey.fromString(itemModel);
    }

    public boolean matchItemType(ItemStack item) {
        return itemSkin.matchItemType(item);
    }

    public void saveItemSkinDescription(NamespaceKeyProvider keys, PersistentDataContainer persistentDataContainer) {
        saveItemSkinDescription(this, keys, persistentDataContainer);
    }

    @Builder
    public record NamespaceKeyProvider(
            NamespacedKey skinDescriptionItemKey,
            NamespacedKey skinDescriptionSkinName,
            NamespacedKey skinDescriptionItemModel,
            NamespacedKey skinDescriptionTranslateName,
            NamespacedKey skinDescriptionColored
    ) {

        public static NamespaceKeyProvider createProvider(JavaPlugin plugin, String prefix) {
            var namespaceKeyProviderBuilder = ItemSkinDescription.NamespaceKeyProvider.builder();
            namespaceKeyProviderBuilder.skinDescriptionItemKey(NamespacedKey.fromString(prefix + "_skin_description_item_key", plugin));
            namespaceKeyProviderBuilder.skinDescriptionSkinName(NamespacedKey.fromString(prefix + "_skin_description_skin_name", plugin));
            namespaceKeyProviderBuilder.skinDescriptionItemModel(NamespacedKey.fromString(prefix + "_skin_description_string", plugin));
            namespaceKeyProviderBuilder.skinDescriptionTranslateName(NamespacedKey.fromString(prefix + "_skin_description_translate_name", plugin));
            namespaceKeyProviderBuilder.skinDescriptionColored(NamespacedKey.fromString(prefix + "_skin_description_colored", plugin));
            return namespaceKeyProviderBuilder.build();
        }

    }

    public static void saveItemSkinDescription(ItemSkinDescription description, NamespaceKeyProvider keys, PersistentDataContainer persistentDataContainer) {
        persistentDataContainer.set(keys.skinDescriptionItemKey, PersistentDataType.STRING, description.itemSkin().itemKey().toString());
        persistentDataContainer.set(keys.skinDescriptionSkinName, PersistentDataType.STRING, description.itemSkin().skinName());
        persistentDataContainer.set(keys.skinDescriptionItemModel, PersistentDataType.STRING, description.itemModel());
        persistentDataContainer.set(keys.skinDescriptionTranslateName, PersistentDataType.STRING, description.translateName());
        persistentDataContainer.set(keys.skinDescriptionColored, PersistentDataType.BOOLEAN, description.colored());
    }

    @SuppressWarnings("DataFlowIssue")
    public static Optional<ItemSkinDescription> getItemSkinDescription(NamespaceKeyProvider keys, PersistentDataContainerView pdcView) {
        if (!pdcView.has(keys.skinDescriptionItemKey, PersistentDataType.STRING)) return Optional.empty();
        if (!pdcView.has(keys.skinDescriptionSkinName, PersistentDataType.STRING)) return Optional.empty();
        if (!pdcView.has(keys.skinDescriptionItemModel, PersistentDataType.STRING)) return Optional.empty();
        if (!pdcView.has(keys.skinDescriptionTranslateName, PersistentDataType.STRING)) return Optional.empty();
        if (!pdcView.has(keys.skinDescriptionColored, PersistentDataType.BOOLEAN)) return Optional.empty();
        var builder = ItemSkinDescription.builder();
        ItemKey key = ItemKey.fromString(pdcView.get(keys.skinDescriptionItemKey, PersistentDataType.STRING));
        ItemSkin skin = new ItemSkin(key, pdcView.get(keys.skinDescriptionSkinName, PersistentDataType.STRING));
        builder.itemSkin(skin);
        builder.itemModel(pdcView.get(keys.skinDescriptionItemModel, PersistentDataType.STRING));
        builder.translateName(pdcView.get(keys.skinDescriptionTranslateName, PersistentDataType.STRING));
        builder.colored(pdcView.get(keys.skinDescriptionColored, PersistentDataType.BOOLEAN));
        return Optional.of(builder.build());
    }

    public static void removeItemSkinDescription(NamespaceKeyProvider keys, PersistentDataContainer persistentDataContainer) {
        persistentDataContainer.remove(keys.skinDescriptionItemKey);
        persistentDataContainer.remove(keys.skinDescriptionSkinName);
        persistentDataContainer.remove(keys.skinDescriptionItemModel);
        persistentDataContainer.remove(keys.skinDescriptionTranslateName);
        persistentDataContainer.remove(keys.skinDescriptionColored);
    }

}
