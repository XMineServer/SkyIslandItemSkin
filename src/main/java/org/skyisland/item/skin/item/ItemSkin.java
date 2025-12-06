package org.skyisland.item.skin.item;

import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;

public record ItemSkin(
        @NotNull
        ItemKey itemKey,
        @NotNull
        String skinName
) implements Comparable<ItemSkin> {

    private static final Comparator<ItemSkin> DEFAULT_COMPARATOR = Comparator
            .comparing(ItemSkin::itemKey)
            .thenComparing(ItemSkin::skinName);

    public boolean matchItemType(ItemStack item) {
        return itemKey.matchItem(item);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj instanceof ItemSkin skinIdentifier) {
            return DEFAULT_COMPARATOR.compare(this, skinIdentifier) == 0;
        }
        return false;
    }

    @Override
    public int compareTo(@NotNull ItemSkin o) {
        return DEFAULT_COMPARATOR.compare(this, o);
    }


    @Override
    public int hashCode() {
        int result = itemKey.hashCode();
        result = 31 * result + skinName.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return itemKey + "!" + skinName;
    }
}
