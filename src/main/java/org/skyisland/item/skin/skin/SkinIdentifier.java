package org.skyisland.item.skin.skin;

import dev.lone.itemsadder.api.CustomStack;
import net.kyori.adventure.key.Key;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;

public interface SkinIdentifier extends Comparable<SkinIdentifier> {

    Comparator<SkinIdentifier> DEFAULT_COMPARATOR = Comparator
            .comparing(SkinIdentifier::namespace)
            .thenComparing(SkinIdentifier::key)
            .thenComparing(SkinIdentifier::customModel);

    @NotNull
    String namespace();

    @NotNull
    String key();

    @NotNull
    String customModel();

    default String namespacesId() {
        return namespace() + ":" + key();
    }

    @Override
    default int compareTo(@NotNull SkinIdentifier o) {
        return DEFAULT_COMPARATOR.compare(this, o);
    }

    default boolean matchItem(ItemStack item) {
        if (Key.MINECRAFT_NAMESPACE.equals(namespace())) {
            return key().equals(item.getType().key().value());
        } else {
            var customItemStack = CustomStack.byItemStack(item);
            if (customItemStack == null) return false;
            return namespacesId().equals(customItemStack.getNamespacedID());
        }
    }

    boolean equals(Object obj);

}
