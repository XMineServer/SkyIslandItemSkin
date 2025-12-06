package org.skyisland.item.skin;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.skyisland.item.skin.item.ItemSkinDescription;

public class SkinPatternApplyHandler implements Listener {

    private final SkinPatternComponent skinPatternComponent;
    private final ItemSkinComponent itemSkinComponent;

    private final ItemSkinDescription.NamespaceKeyProvider namespaceKeyProvider;

    public SkinPatternApplyHandler(JavaPlugin plugin, SkinPatternComponent skinPatternComponent, ItemSkinComponent itemSkinComponent) {
        this.namespaceKeyProvider = ItemSkinDescription.NamespaceKeyProvider.createProvider(plugin, "to_remove");
        this.skinPatternComponent = skinPatternComponent;
        this.itemSkinComponent = itemSkinComponent;
    }

    @SuppressWarnings("UnstableApiUsage")
    @EventHandler(priority = EventPriority.MONITOR)
    public void applyOnAnvil(PrepareAnvilEvent e) {
        var item = e.getInventory().getFirstItem();
        var pattern = e.getInventory().getSecondItem();
        if (item == null || pattern == null) return;

        if (pattern.getAmount() != 1) return;

        var optSkin = skinPatternComponent.getSkinDescription(pattern);
        if (optSkin.isPresent()) {
            if (itemSkinComponent.getSkin(item).isPresent()) return;
            var skin = optSkin.get();

            if (!skin.itemSkin().itemKey().matchItem(item)) return;

            var result = itemSkinComponent.setSkin(item.clone(), skin);
            e.setResult(result);
            e.getView().setRepairCost(0);
        } else {
            if (skinPatternComponent.isTemplate(pattern)) {
                var skinOpt = itemSkinComponent.getSkin(item);
                if (skinOpt.isPresent()) {
                    var skin = skinOpt.get();
                    var result = item.clone();
                    itemSkinComponent.removeSkin(result);
                    result.editPersistentDataContainer(editor -> skin.saveItemSkinDescription(namespaceKeyProvider, editor));
                    e.setResult(result);
                    e.getView().setRepairCost(0);
                }
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void anvilCraft(InventoryClickEvent e) {
        if (e.getClickedInventory() == null) return;
        ItemStack clickedItem = e.getClickedInventory().getItem(e.getSlot());
        if (clickedItem != null) {
            ItemSkinDescription.getItemSkinDescription(namespaceKeyProvider, clickedItem.getPersistentDataContainer()).ifPresent(skinDescription -> {
                clickedItem.editPersistentDataContainer(editor -> ItemSkinDescription.removeItemSkinDescription(namespaceKeyProvider, editor));
                var target = skinPatternComponent.createPattern(skinDescription);
                var entity = e.getWhoClicked();
                var lostItems = entity.getInventory().addItem(target);
                if (!lostItems.isEmpty()) {
                    lostItems.values().forEach((itemToDrop) ->
                        entity.getLocation().getWorld().dropItem(entity.getLocation(), itemToDrop)
                    );
                }
            });
        }
    }

}
