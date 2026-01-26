package org.skyisland.item.skin;

import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.function.Predicate;
import java.util.function.Supplier;

public interface TemplateItem extends Predicate<ItemStack>, Supplier<ItemStack> {

    static TemplateItem ofMaterial(Material material) {
        return new MaterialTemplate(material);
    }

    static TemplateItem ofCustomStack(CustomStack customStack) {
        return new ItemsAdderTemplate(customStack);
    }

    record MaterialTemplate(Material material) implements TemplateItem {

        @Override
        public boolean test(ItemStack itemStack) {
            return itemStack.getType() == material;
        }

        @Override
        public ItemStack get() {
            return new ItemStack(material);
        }
    }

    record ItemsAdderTemplate(CustomStack customStack) implements  TemplateItem {

        @Override
        public boolean test(ItemStack itemStack) {
            var ci = CustomStack.byItemStack(itemStack);
            if (ci == null) return false;
            return ci.getNamespacedID().equals(customStack.getNamespacedID());
        }

        @Override
        public ItemStack get() {
            return customStack.getItemStack().clone();
        }
    }

    static TemplateItem fromConfig(ConfigurationSection config) {
        String id = config.getString("id");
        var customStack = CustomStack.getInstance(id);
        if (customStack != null) {
            return ofCustomStack(customStack);
        } else {
            var material = Material.getMaterial(id);
            if (material == null) {
                return ofMaterial(Material.PAPER);
            }
            return ofMaterial(material);
        }
    }

}
