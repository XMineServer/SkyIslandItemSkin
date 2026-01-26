package org.skyisland.item.skin;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class SkinPatternApplyHandler implements Listener {

    private final SkinPatternComponent skinPatternComponent;
    private final ItemSkinComponent itemSkinComponent;


    public SkinPatternApplyHandler(SkinPatternComponent skinPatternComponent, ItemSkinComponent itemSkinComponent) {
        this.skinPatternComponent = skinPatternComponent;
        this.itemSkinComponent = itemSkinComponent;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void clearSkin(PlayerInteractEvent e) {
        Block b = e.getClickedBlock();
        ItemStack usedItem = e.getItem();
        var entity = e.getPlayer();
        if (b == null) return;
        if (usedItem == null) return;
        if (b.getType() != Material.GRINDSTONE) return;
        if (!entity.isSneaking()) return;
        itemSkinComponent.getSkin(usedItem).ifPresent(skin -> {
            itemSkinComponent.removeSkin(usedItem);
            var pattern = skinPatternComponent.createPattern(skin);
            var lostItems = entity.getInventory().addItem(pattern);
            lostItems.values().forEach((itemToDrop) ->
                    entity.getLocation().getWorld().dropItem(entity.getLocation(), itemToDrop)
            );
            e.setCancelled(true);
        });
    }


    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    public void applySkin(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        var templateItem = e.getPlayer().getInventory().getItemInOffHand();
        var editedItem = e.getPlayer().getInventory().getItemInMainHand();
        if (editedItem.isEmpty() || templateItem.isEmpty()) return;
        if (editedItem.getAmount() != 1) return;
        skinPatternComponent.getSkinDescription(templateItem).ifPresent(skin -> {
            if (itemSkinComponent.getSkin(editedItem).isPresent()) return;
            if (!skin.matchItemType(editedItem)) return;
            itemSkinComponent.setSkin(editedItem, skin);
            templateItem.setAmount(templateItem.getAmount() - 1);
            e.setCancelled(true);
        });
    }

}
