package org.skyisland.item.skin;

import lombok.RequiredArgsConstructor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareGrindstoneEvent;

@RequiredArgsConstructor
public class SkinRemoveHandler implements Listener {

    private final SkinPatternComponent skinPatternComponent;
    private final ItemSkinComponent itemSkinComponent;


    @EventHandler
    public void removeSkin(PrepareGrindstoneEvent e) {
        
    }



}
