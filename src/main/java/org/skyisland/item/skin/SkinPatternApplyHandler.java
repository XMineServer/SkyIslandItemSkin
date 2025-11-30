package org.skyisland.item.skin;

import lombok.RequiredArgsConstructor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;

@RequiredArgsConstructor
public class SkinPatternApplyHandler implements Listener {

    private final SkinPatternComponent skinPatternComponent;
    private final ItemSkinComponent itemSkinComponent;

    @EventHandler
    public void applyOnAnvil(PrepareAnvilEvent e) {
        var item = e.getInventory().getFirstItem();
        var patter = e.getInventory().getSecondItem();
        var optSkin = skinPatternComponent.getSkinIdentifier(patter);
        if (optSkin.isEmpty()) return;
        var skin = optSkin.get();
        if(!skin.matchItem(item)) return;

        ///
        e.getView().setRepairCost(0);
        ///
        e.setResult(null);
    }

}
