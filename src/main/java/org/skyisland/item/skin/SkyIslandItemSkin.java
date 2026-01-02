package org.skyisland.item.skin;

import dev.lone.itemsadder.api.CustomStack;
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

import java.util.*;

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
        var skinSectionList = configurationSection.getList("skins", List.of());
        List<ItemSkinDescription> skins = new ArrayList<>();
        for (Object entry : skinSectionList) {
            if (!(entry instanceof Map<?, ?> section)) continue;
            loadSkin(section).ifPresent(skins::add);
        }
        return skins;
    }

    private String toString(Object o) {
        if (o instanceof String s) {
            return s;
        } else {
            return null;
        }
    }

    private boolean toBoolean(Object o, boolean defaultVal) {
        if (o instanceof Boolean b) {
            return b;
        } else {
            return defaultVal;
        }
    }

    private Optional<ItemSkinDescription> loadSkin(Map<?, ?> section) {
        String id = toString(section.get("id"));
        String name = toString(section.get("name"));
        boolean colored = toBoolean(section.get("colored"), false);
        String translateName = toString(section.get("translateName"));
        String displayName = toString(section.get("displayName"));
        String itemAdderReference = toString(section.get("itemAdderReference"));
        List<String> strings = List.of();
        List<Float> floats = List.of();
        if (id == null) {
            getLogger().warning("id not found");
            return Optional.empty();
        }
        if (name == null) {
            getLogger().warning("name not found");
            return Optional.empty();
        }
        if (translateName == null) {
            getLogger().warning("translateName not found");
            return Optional.empty();
        }
        if (itemAdderReference != null) {
            var stack = CustomStack.getInstance(itemAdderReference);
            if (stack != null) {
                var cmd = stack.getItemStack().getItemMeta().getCustomModelDataComponent();
                strings = cmd.getStrings();
                floats = cmd.getFloats();
            }
        }
        return Optional.of(new ItemSkinDescription(
            new ItemSkin(ItemKey.fromString(id), name),
                strings,
                floats,
                translateName,
                colored
        ));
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
