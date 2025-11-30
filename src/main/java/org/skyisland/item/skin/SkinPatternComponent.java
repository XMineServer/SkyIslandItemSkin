package org.skyisland.item.skin;

import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.skyisland.item.skin.skin.ItemSkin;
import org.skyisland.item.skin.skin.SkinIdentifier;

import java.util.Optional;

public class SkinPatternComponent {

    private final NamespacedKey skinKey;
    private final NamespacedKey itemKey;
    private final CustomStack baseStack;

    public SkinPatternComponent(JavaPlugin plugin, CustomStack baseStack) {
        this.skinKey = NamespacedKey.fromString("skin", plugin);
        this.itemKey = NamespacedKey.fromString("item", plugin);
        this.baseStack = baseStack;
    }

    public Optional<SkinIdentifier> getSkinIdentifier(ItemStack pattern) {
        var pdc = pattern.getPersistentDataContainer();
        if (!pdc.has(skinKey) || !pdc.has(itemKey)) return Optional.empty();
        var skin = pdc.get(skinKey, PersistentDataType.STRING);
        var item = pdc.get(itemKey, PersistentDataType.STRING);
        if (skin == null || item == null) return Optional.empty();
        var parts = item.split(":", 2);
        if (parts.length != 2) return Optional.empty();
        return Optional.of(new ItemSkin(parts[0], parts[1], skin));
    }

    public ItemStack createPattern(SkinIdentifier skinIdentifier) {
        var pattern = baseStack.getItemStack().clone();
        pattern.setAmount(1);
        pattern.editPersistentDataContainer((pdc) -> {
            pdc.set(skinKey, PersistentDataType.STRING , skinIdentifier.namespacesId());
            pdc.set(itemKey, PersistentDataType.STRING , skinIdentifier.customModel());
        });
        return pattern;
    }

}
