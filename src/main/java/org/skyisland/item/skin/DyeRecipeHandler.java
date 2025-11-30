package org.skyisland.item.skin;

import net.kyori.adventure.key.Key;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Levelled;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.CraftingRecipe;
import org.bukkit.inventory.ItemStack;
import org.skyisland.item.skin.skin.SkinIdentifier;

import java.util.*;

@SuppressWarnings("UnstableApiUsage")
public class DyeRecipeHandler implements Listener {

    private final Key ARMOR_DYE_RECIPE_KEY = Key.key(Key.MINECRAFT_NAMESPACE, "armor_dye");
    private final Set<Material> DYE_SET = Set.of(
            Material.WHITE_DYE,
            Material.ORANGE_DYE,
            Material.MAGENTA_DYE,
            Material.LIGHT_BLUE_DYE,
            Material.YELLOW_DYE,
            Material.LIME_DYE,
            Material.PINK_DYE,
            Material.GRAY_DYE,
            Material.LIGHT_GRAY_DYE,
            Material.CYAN_DYE,
            Material.PURPLE_DYE,
            Material.BLUE_DYE,
            Material.BROWN_DYE,
            Material.GREEN_DYE,
            Material.RED_DYE,
            Material.BLACK_DYE
    );

    private final ItemSkinComponent itemSkinComponent;
    private final Set<? extends SkinIdentifier> coloredSkins;
    private final Collection<Key> defaultDyeable;

    public DyeRecipeHandler(Collection<Key> defaultDyeable, ItemSkinComponent itemSkinComponent, Set<? extends SkinIdentifier> coloredSkins) {
        this.itemSkinComponent = itemSkinComponent;
        this.coloredSkins = coloredSkins;
        this.defaultDyeable = defaultDyeable;
    }

    @EventHandler
    public void dyeRecipeHandler(PrepareItemCraftEvent e) {
        if (e.getRecipe() instanceof CraftingRecipe recipe) {
            if (ARMOR_DYE_RECIPE_KEY.equals(recipe.getKey())) {
                List<ItemStack> notDyeItems = Arrays.stream(e.getInventory().getMatrix())
                        .filter(Objects::nonNull)
                        .filter(s -> !isDye(s))
                        .toList();
                boolean isAllow = notDyeItems.stream().anyMatch(this::isAllowToDye);
                if (!isAllow) {
                    e.getInventory().setResult(null);
                }
            }
        }
    }
    
    @EventHandler(ignoreCancelled = true)
    public void colorClearingHandler(PlayerInteractEvent e) {
        Block b = e.getClickedBlock();
        ItemStack usedItem = e.getItem();
        // проверки на null
        if (b == null) return;
        if (usedItem == null) return;
        // проверяет тип блока
        if (b.getType() != Material.WATER_CAULDRON) return;
        // проверяет тип предмета
        if (isDefaultColored(usedItem)) return;
        if (!isCustomColored(usedItem)) return;
        // имеет ли предмет цвет
        if (!itemSkinComponent.hasColor(usedItem)) return;

        // пробует отнять воду из котла
        if (b.getBlockData() instanceof Levelled levelled) {
            int level = levelled.getLevel();
            if (level <= levelled.getMinimumLevel()) {
                b.setType(Material.CAULDRON);
            } else {
                levelled.setLevel(level - 1);
                b.setBlockData(levelled);
            }
        } else {
            return;
        }

        // снимаем цвет с предмета
        itemSkinComponent.clearColor(usedItem);
    }

    private boolean isDye(ItemStack item) {
        return DYE_SET.contains(item.getType());
    }

    private boolean isAllowToDye(ItemStack item) {
        return isDefaultColored(item) || isCustomColored(item);
    }

    private boolean isDefaultColored(ItemStack item) {
        return defaultDyeable.contains(item.getType().key());
    }

    private boolean isCustomColored(ItemStack item) {
        return itemSkinComponent.getSkin(item).map(coloredSkins::contains).orElse(false);
    }



}
