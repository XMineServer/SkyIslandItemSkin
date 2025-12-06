package org.skyisland.item.skin;

import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.skyisland.item.skin.item.ItemSkinDescription;

import java.util.ArrayList;
import java.util.Optional;

@SuppressWarnings("UnstableApiUsage")
public class ItemSkinComponent {

    private final ItemSkinDescription.NamespaceKeyProvider namespaceKeyProvider;

    public ItemSkinComponent(JavaPlugin plugin) {
        this.namespaceKeyProvider = ItemSkinDescription.NamespaceKeyProvider.createProvider(plugin, "item");
    }

    /**
     * Ничего не изменяет, если скин неприменим
     */
    public ItemStack setSkin(ItemStack item, ItemSkinDescription skin) {
        if (!skin.itemSkin().itemKey().matchItem(item)) return item;
        var meta = item.getItemMeta();
        if (meta != null) {
            item.setItemMeta(setModelData(meta, skin));
            item.editPersistentDataContainer(editor -> skin.saveItemSkinDescription(namespaceKeyProvider, editor));
        }
        return item;
    }

    /**
     * Удаляет текущий скин, если он есть
     */
    public Optional<ItemSkinDescription> removeSkin(ItemStack item) {
        var optSkinDescription = ItemSkinDescription.getItemSkinDescription(namespaceKeyProvider, item.getPersistentDataContainer());
        optSkinDescription.ifPresent((skinDescription) -> {
            item.editPersistentDataContainer(editor -> ItemSkinDescription.removeItemSkinDescription(namespaceKeyProvider, editor));
            ItemMeta itemMeta = item.getItemMeta();
            if (itemMeta != null) {
                item.setItemMeta(clearModelData(itemMeta, skinDescription));
            }
        });
        return optSkinDescription;
    }

    /**
     * Получает идентификатор скина, если он установлен
     */
    public Optional<ItemSkinDescription> getSkin(ItemStack item) {
        return ItemSkinDescription.getItemSkinDescription(namespaceKeyProvider, item.getPersistentDataContainer());
    }

    /**
     * Проверяет, покрашен ли предмет
     */
    public boolean hasColor(ItemStack item) {
        return item.hasData(DataComponentTypes.DYED_COLOR);
    }

    /**
     * Удаляет цвет с предмета
     */
    public void clearColor(ItemStack item) {
        item.resetData(DataComponentTypes.DYED_COLOR);
    }

    private ItemMeta setModelData(ItemMeta meta, ItemSkinDescription skinDescription) {
        var cmdComponent = meta.getCustomModelDataComponent();

        ArrayList<String> strings = new ArrayList<>(skinDescription.string());
        strings.addAll(cmdComponent.getStrings());
        cmdComponent.setStrings(strings);

        ArrayList<Float> floats = new ArrayList<>(skinDescription.floats());
        floats.addAll(cmdComponent.getFloats());
        cmdComponent.setFloats(floats);

        meta.setCustomModelDataComponent(cmdComponent);

        return meta;
    }

    private ItemMeta clearModelData(ItemMeta meta, ItemSkinDescription skinDescription) {
        var cmdComponent = meta.getCustomModelDataComponent();
        cmdComponent.setStrings(
                cmdComponent.getStrings().stream()
                        .filter(s -> !skinDescription.string().contains(s))
                        .toList()
        );
        cmdComponent.setFloats(
                cmdComponent.getFloats().stream()
                        .filter(s -> !skinDescription.floats().contains(s))
                        .toList()
        );

        meta.setCustomModelDataComponent(cmdComponent);

        return meta;
    }

}
