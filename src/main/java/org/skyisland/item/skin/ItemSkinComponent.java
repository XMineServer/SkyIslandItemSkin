package org.skyisland.item.skin;

import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.Color;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.plugin.java.JavaPlugin;
import org.skyisland.item.skin.item.ItemSkinDescription;

import java.util.List;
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
            clearModelData(item);
            clearColor(item);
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
        return getColor(item).isPresent();
    }

    /**
     * Удаляет цвет с предмета
     */
    public void clearColor(ItemStack item) {
        final List<Color> colors;
        CustomStack customStack = CustomStack.byItemStack(item);
        if (customStack != null) {
            var clearStack = CustomStack.getInstance(customStack.getNamespacedID());
            if (clearStack.getItemStack().getItemMeta() instanceof ItemMeta meta) {
                colors = meta.getCustomModelDataComponent().getColors();
            } else {
                colors = List.of();
            }
        } else {
            colors = List.of();
        }
        if (item.getItemMeta() instanceof ItemMeta meta) {
            CustomModelDataComponent customModel = meta.getCustomModelDataComponent();
            customModel.setColors(colors);
            meta.setCustomModelDataComponent(customModel);
            item.setItemMeta(meta);
        }
    }

    public Optional<Color> getColor(ItemStack item) {
        if (item.getItemMeta() instanceof ItemMeta meta) {
            CustomModelDataComponent customModel = meta.getCustomModelDataComponent();
            return customModel.getColors().stream().findFirst();
        }
        return Optional.empty();
    }

    public void setColor(ItemStack item, Color colors) {
        if (item.getItemMeta() instanceof ItemMeta meta) {
            CustomModelDataComponent customModel = meta.getCustomModelDataComponent();
            customModel.setColors(List.of(colors));
            meta.setCustomModelDataComponent(customModel);
            item.setItemMeta(meta);
        }
    }

    private ItemMeta setModelData(ItemMeta meta, ItemSkinDescription skinDescription) {
        var cmdComponent = meta.getCustomModelDataComponent();
        meta.setItemModel(skinDescription.itemModelKey());
        meta.setCustomModelDataComponent(cmdComponent);

        return meta;
    }


    private void clearModelData(ItemStack item) {
        String defaultModel = null;
        CustomStack customStack = CustomStack.byItemStack(item);
        if (customStack != null) {
            var clearStack = CustomStack.getInstance(customStack.getNamespacedID());
            var modelKey = clearStack.getItemStack().getItemMeta().getItemModel();
            if (modelKey != null) {
                defaultModel = modelKey.toString();
            }
        }
        String finalDefaultModel = defaultModel;
        item.editMeta(meta -> {
            if (finalDefaultModel != null) {
                meta.setItemModel(NamespacedKey.fromString(finalDefaultModel));
            } else {
                meta.setItemModel(null);
            }
        });
    }
}
