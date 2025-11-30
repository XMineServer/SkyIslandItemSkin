package org.skyisland.item.skin;

import dev.lone.itemsadder.api.CustomStack;
import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.skyisland.item.skin.skin.ItemSkin;
import org.skyisland.item.skin.skin.SkinIdentifier;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@SuppressWarnings("UnstableApiUsage")
public class ItemSkinComponent {

    private final NamespacedKey skinKey;
    private final Collection<Key> defaultDyeable;

    public ItemSkinComponent(JavaPlugin plugin, Collection<Key> defaultDyeable) {
        this.skinKey = NamespacedKey.fromString("item_skin", plugin);
        this.defaultDyeable = defaultDyeable;
    }

    /**
     * Ничего не изменяет, если скин неприменим
     * */
    public ItemStack setSkin(ItemStack item, SkinIdentifier skin) {
        if (!skin.matchItem(item)) return item;
        var meta = item.getItemMeta();
        if (meta != null) {
            var cmdComponent = meta.getCustomModelDataComponent();
            cmdComponent.setStrings(List.of(skin.customModel()));
            cmdComponent.setFloats(List.of());
            meta.setCustomModelDataComponent(cmdComponent);
            item.setItemMeta(meta);
            item.editPersistentDataContainer((c) -> c.set(skinKey, PersistentDataType.STRING, skin.customModel()));
        }
        return item;
    }

    /**
     * Удаляет текущий скин, если он есть
     * */
    public Optional<SkinIdentifier> removeSkin(ItemStack item) {
        var customItem = CustomStack.byItemStack(item);
        String namespace;
        String key;
        if (customItem != null) {
            namespace = customItem.getNamespace();
            key = customItem.getId();
        } else {
            namespace = NamespacedKey.MINECRAFT_NAMESPACE;
            key = item.getType().key().value();
        }
        var pdc = item.getPersistentDataContainer();
        if (pdc.has(skinKey, PersistentDataType.STRING)) {
            var skin = pdc.get(skinKey, PersistentDataType.STRING);
            item.editPersistentDataContainer((c) -> c.remove(skinKey));
            if (!defaultDyeable.contains(item.getType().key())) {
                clearColor(item);
            }

            var clearStack = CustomStack.getInstance(customItem.getNamespacedID());

            if (clearStack.getItemStack().getItemMeta() != null) {
                item.setItemMeta(clearStack.getItemStack().getItemMeta().clone());
            }

            if (skin != null) {
                return Optional.of(new ItemSkin(namespace, key, skin));
            } else {
                return Optional.empty();
            }
        } else {
            return Optional.empty();
        }
    }

    /**
     * Получает идентификатор скина, если он установлен
     * */
    public Optional<SkinIdentifier> getSkin(ItemStack item) {
        var customItem = CustomStack.byItemStack(item);
        String namespace;
        String key;
        if (customItem != null) {
            namespace = customItem.getNamespace();
            key = customItem.getId();
        } else {
            namespace = NamespacedKey.MINECRAFT_NAMESPACE;
            key = item.getType().key().value();
        }
        var pdc = item.getPersistentDataContainer();
        if (pdc.has(skinKey, PersistentDataType.STRING)) {
            var skin = pdc.get(skinKey, PersistentDataType.STRING);
            if (skin != null) {
                return Optional.of(new ItemSkin(namespace, key, skin));
            } else {
                return Optional.empty();
            }
        } else {
            return Optional.empty();
        }
    }

    /**
     * Проверяет, покрашен ли предмет
     * */
    public boolean hasColor(ItemStack item) {
        return item.hasData(DataComponentTypes.DYED_COLOR);
    }

    /**
     * Удаляет цвет с предмета
     * */
    public void clearColor(ItemStack item) {
        item.resetData(DataComponentTypes.DYED_COLOR);
    }


}
