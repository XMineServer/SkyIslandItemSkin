package org.skyisland.item.skin;

import net.kyori.adventure.key.Key;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.skyisland.item.skin.item.ItemKey;
import org.skyisland.item.skin.item.ItemSkin;
import org.skyisland.item.skin.item.ItemSkinDescription;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SkinConfiguration {

    private final Map<ItemSkin, ItemSkinDescription> itemSkinDescriptionMap;

    private final Map<ItemKey, Set<ItemSkin>> itemSkinMap;

    private final Collection<Key> defaultDyeable;

    public SkinConfiguration(Collection<ItemSkinDescription> skins, Collection<Key> defaultDyeable) {
        itemSkinDescriptionMap = skins.stream().collect(Collectors.toMap(
                ItemSkinDescription::itemSkin,
                Function.identity()
        ));
        itemSkinMap = skins.stream().collect(Collectors.toMap(
                itemDesc -> itemDesc.itemSkin().itemKey(),
                itemDesc -> Set.of(itemDesc.itemSkin()),
                (s1, s2) -> Stream.concat(s1.stream(), s2.stream()).collect(Collectors.toSet())
        ));
        this.defaultDyeable = defaultDyeable;
    }

    public Optional<ItemSkinDescription> getSkinDescription(@NotNull ItemSkin skin) {
        return Optional.ofNullable(itemSkinDescriptionMap.get(skin));
    }

    public Collection<ItemSkin> itemSkins(@NotNull ItemKey key) {
        return itemSkinMap.getOrDefault(key, Set.of());
    }

    public boolean isDefaultDyeable(@NotNull ItemStack itemStack) {
        return isDefaultDyeable(itemStack.getType());
    }

    public boolean isDefaultDyeable(@NotNull Material material) {
        return isDefaultDyeable(material.key());
    }

    public boolean isDefaultDyeable(@NotNull Key key) {
        return defaultDyeable.contains(key);
    }

}
