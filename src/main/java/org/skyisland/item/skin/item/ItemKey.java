package org.skyisland.item.skin.item;

import dev.lone.itemsadder.api.CustomStack;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.skyisland.item.skin.SkyIslandItemSkin;

import java.util.Comparator;

public record ItemKey(
        String namespace,
        String key
) implements Comparable<ItemKey> {

    private static final Comparator<ItemKey> COMPARATOR = Comparator
            .comparing(ItemKey::namespace)
            .thenComparing(ItemKey::key);

    public static ItemKey fromItem(ItemStack stack) {
        if (SkyIslandItemSkin.hasItemsAdder()) {
            var customItem = CustomStack.byItemStack(stack);
            if (customItem != null) {
                return new ItemKey(customItem.getNamespace(), customItem.getId());
            }
        }
        return ofKey(stack.getType().key());
    }

    public static ItemKey ofKey(Key key) {
        return new ItemKey(key.namespace(), key.value());
    }

    public String namespacesId() {
        return namespace() + ":" + key();
    }

    public boolean matchItem(ItemStack item) {
        if (SkyIslandItemSkin.hasItemsAdder()) {
            var customItemStack = CustomStack.byItemStack(item);
            if (customItemStack == null) {
                return compareWithKey(item.getType().key());
            }
            return namespacesId().equals(customItemStack.getNamespacedID());
        } else {
            return compareWithKey(item.getType().key());
        }
    }

    public boolean compareWithKey(Key key) {
        return key.namespace().equals(namespace()) && key.value().equals(key());
    }

    @Nullable
    public Material getMaterial() {
        var stack = CustomStack.getInstance(namespacesId());
        if (stack != null) {
            return stack.getItemStack().getType();
        } else {
            return Material.matchMaterial(namespacesId());
        }
    }

    @NotNull
    public Component getName() {
        var stack = CustomStack.getInstance(namespacesId());
        if (stack != null) {
            return stack.itemName().style(Style.empty());
        } else {
            var mat = Material.matchMaterial(namespacesId());
            if (mat == null) {
                return Component.text("Undefined item").style(Style.style(TextDecoration.UNDERLINED));
            }
            return Component.translatable(mat).style(Style.empty());
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj instanceof ItemKey skinIdentifier) {
            return COMPARATOR.compare(this, skinIdentifier) == 0;
        }
        return false;
    }

    @Override
    public int hashCode() {
        int result = namespace.hashCode();
        result = 31 * result + key.hashCode();
        return result;
    }

    public static ItemKey fromString(@NotNull String value) {
        var parts = value.trim().split(":", 2);
        if (parts.length == 2) {
            return new ItemKey(parts[0], parts[1]);
        } else {
            return new ItemKey(Key.MINECRAFT_NAMESPACE, parts[0]);
        }
    }

    @NotNull
    @Override
    public String toString() {
        return namespace + ":" + key;
    }

    @Override
    public int compareTo(@NotNull ItemKey o) {
        return COMPARATOR.compare(this, o);
    }
}
