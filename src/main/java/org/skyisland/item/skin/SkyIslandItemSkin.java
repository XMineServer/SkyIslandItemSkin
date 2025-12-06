package org.skyisland.item.skin;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;
import org.skyisland.item.skin.command.SkinCommand;
import org.skyisland.item.skin.item.ItemKey;
import org.skyisland.item.skin.item.ItemSkin;
import org.skyisland.item.skin.item.ItemSkinDescription;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@SuppressWarnings({"UnstableApiUsage", "unused"})
public class SkyIslandItemSkin extends JavaPlugin {

    private static volatile Boolean hasItemsAdder;

    private final Collection<Key> defaultDyeable;

    public SkyIslandItemSkin(Collection<Key> defaultDyeable) {
        this.defaultDyeable = defaultDyeable;
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        List<ItemSkinDescription> skinsDescriptions = loadItemSkins();
        SkinConfiguration skinConfiguration = new SkinConfiguration(skinsDescriptions, defaultDyeable);
        var itemSkinComponent = new ItemSkinComponent(this);
        var skinPatternComponent = new SkinPatternComponent(this, TemplateItem.ofMaterial(Material.PAPER));

        var dyeRecipeHandler = new DyeRecipeHandler(itemSkinComponent, skinConfiguration);
        var patternApply = new SkinPatternApplyHandler(this, skinPatternComponent, itemSkinComponent);
        Bukkit.getPluginManager().registerEvents(dyeRecipeHandler, this);
        Bukkit.getPluginManager().registerEvents(patternApply, this);

        var setSkinCommand = new SkinCommand(skinConfiguration, itemSkinComponent);

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS.newHandler((h) ->
            h.registrar().register(setSkinCommand.createCommand())
        ));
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

                ItemKey itemKey = new ItemKey(namespace, key);
                skins.addAll(loadItemSection(itemSection, itemKey));
            }
        }
        return skins;
    }

    private static Collection<ItemSkinDescription> loadItemSection(ConfigurationSection section, ItemKey key) {
        ArrayList<ItemSkinDescription> descriptions = new ArrayList<>();
        for (String customModel : section.getKeys(false)) {
            var modelSection = section.getConfigurationSection(customModel);
            if (modelSection == null) continue;
            var skin = new ItemSkin(key, customModel);
            var builder = ItemSkinDescription.builder().itemSkin(skin);
            builder.colored(modelSection.getBoolean("colored", false));
            builder.translateName(modelSection.getString("translateName", "unknown"));
            builder.string(modelSection.getStringList("strings"));
            builder.floats(modelSection.getFloatList("floats"));
            descriptions.add(builder.build());
        }
        return descriptions;
    }

    public static boolean hasItemsAdder() {
        if (hasItemsAdder == null) {
            hasItemsAdder = Bukkit.getPluginManager().getPlugin("ItemsAdder") != null;
        }
        return hasItemsAdder;
    }

}
