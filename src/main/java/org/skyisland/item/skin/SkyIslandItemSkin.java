package org.skyisland.item.skin;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;
import org.skyisland.item.skin.command.SkinCommand;
import org.skyisland.item.skin.skin.ItemSkinDescription;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@SuppressWarnings({"UnstableApiUsage", "unused"})
public class SkyIslandItemSkin extends JavaPlugin {

    private final Collection<Key> defaultDyeable;

    public SkyIslandItemSkin(Collection<Key> defaultDyeable) {
        this.defaultDyeable = defaultDyeable;
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        List<ItemSkinDescription> skins = loadItemSkins();
        var coloredSkins = skins.stream()
                .filter(ItemSkinDescription::colored)
                .collect(Collectors.toUnmodifiableSet());
        var itemSkinComponent = new ItemSkinComponent(this, defaultDyeable);
        var dyeRecipeHandler = new DyeRecipeHandler(defaultDyeable, itemSkinComponent, coloredSkins);
        Bukkit.getPluginManager().registerEvents(dyeRecipeHandler, this);

        var setSkinCommand = new SkinCommand(skins, itemSkinComponent);

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS.newHandler((h) -> {
            h.registrar().register(setSkinCommand.createCommand());
        }));
    }

    private List<ItemSkinDescription> loadItemSkins() {
        ConfigurationSection configurationSection = getConfig();
        List<ItemSkinDescription> skins = new ArrayList<>();
        for (String namespace : configurationSection.getKeys(false)) {
            var namespaceSection = configurationSection.getConfigurationSection(namespace);
            if (namespaceSection == null) continue;
            for (String key : namespaceSection.getKeys(false)) {
                var itemSection = namespaceSection.getConfigurationSection(key);
                if (itemSection == null) continue;
                for (String customModel : itemSection.getKeys(false)) {
                    var modelSection = itemSection.getConfigurationSection(customModel);
                    if (modelSection == null) continue;
                    var builder = ItemSkinDescription.builder()
                            .namespace(namespace)
                            .key(key)
                            .customModel(customModel);
                    builder.colored(modelSection.getBoolean("colored", false));
                    builder.translateName(modelSection.getString("translateName", "unknown"));
                    skins.add(builder.build());
                }
            }
        }
        return skins;
    }

}
