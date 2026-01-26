package org.skyisland.item.skin;

import dev.lone.itemsadder.api.CustomStack;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;
import org.skyisland.item.skin.command.ReloadCommand;
import org.skyisland.item.skin.command.SkinCommand;
import org.skyisland.item.skin.item.ItemKey;
import org.skyisland.item.skin.item.ItemSkin;
import org.skyisland.item.skin.item.ItemSkinDescription;

import java.util.*;
import java.util.stream.IntStream;

@SuppressWarnings({"UnstableApiUsage", "unused"})
public class SkyIslandItemSkin extends JavaPlugin {

    private static volatile Boolean hasItemsAdder;
    private SkinConfiguration skinConfiguration;
    private ItemSkinComponent itemSkinComponent;
    private SkinPatternComponent skinPatternComponent;
    private DyeRecipeHandler dyeRecipeHandler;
    private SkinPatternApplyHandler patternApply;

    @Override
    public synchronized void onEnable() {
        ReloadCommand.INSTANCE.setPlugin(this);
        // Register all commands once
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS.newHandler((h) -> {
            h.registrar().register(SkinCommand.INSTANCE.createCommand());
            h.registrar().register(ReloadCommand.INSTANCE.createCommand());
        }));
        reload();
    }

    public synchronized void reload() {
        // Disable old
        // Can't use skin command when reloading
        SkinCommand.INSTANCE.setSkinConfiguration(null);
        SkinCommand.INSTANCE.setItemSkinComponent(null);
        SkinCommand.INSTANCE.setSkinPatternComponent(null);
        // Unregister all recipes ang event handlers
        unregisterAll();
        // Clear all component
        removeComponents();
        // Loading new component
        saveDefaultConfig();
        reloadConfig();
        List<ItemSkinDescription> skinsDescriptions = loadItemSkins();
        skinConfiguration = new SkinConfiguration(skinsDescriptions);
        itemSkinComponent = new ItemSkinComponent(this);
        skinPatternComponent = loadSkinPattern();
        var dyeableMaterials = skinsDescriptions.stream()
                .filter(ItemSkinDescription::colored)
                .map(d -> d.itemSkin().itemKey().getMaterial())
                .filter(Objects::nonNull)
                .toList();
        dyeRecipeHandler = new DyeRecipeHandler(this, itemSkinComponent, dyeableMaterials);
        patternApply = new SkinPatternApplyHandler(skinPatternComponent, itemSkinComponent);

        dyeRecipeHandler.getRecipes().forEach(Bukkit::addRecipe);
        Bukkit.getPluginManager().registerEvents(dyeRecipeHandler, this);
        Bukkit.getPluginManager().registerEvents(patternApply, this);
        SkinCommand.INSTANCE.setSkinConfiguration(skinConfiguration);
        SkinCommand.INSTANCE.setItemSkinComponent(itemSkinComponent);
        SkinCommand.INSTANCE.setSkinPatternComponent(skinPatternComponent);
    }

    @Override
    public synchronized void onDisable() {
        SkinCommand.INSTANCE.setSkinConfiguration(null);
        SkinCommand.INSTANCE.setItemSkinComponent(null);
        SkinCommand.INSTANCE.setSkinPatternComponent(null);
        unregisterAll();
        removeComponents();
    }

    private void unregisterAll() {
        if (dyeRecipeHandler != null) {
            // Remove all recipes
            dyeRecipeHandler.getRecipes().stream()
                    .<NamespacedKey>mapMulti((recipe, c) -> {
                        if (recipe instanceof Keyed keyed) {
                            c.accept(keyed.getKey());
                        }
                    })
                    .forEach(Bukkit::removeRecipe);
        }
        HandlerList.unregisterAll(this);
        SkinCommand.INSTANCE.setSkinConfiguration(null);
        SkinCommand.INSTANCE.setItemSkinComponent(null);
        SkinCommand.INSTANCE.setSkinPatternComponent(null);
    }

    private void removeComponents() {
        skinConfiguration = null;
        itemSkinComponent = null;
        skinPatternComponent = null;
        dyeRecipeHandler = null;
        patternApply = null;
    }

    private SkinPatternComponent loadSkinPattern() {
        ConfigurationSection configurationSection = getConfig();
        var section = configurationSection.getConfigurationSection("pattern");
        if (section == null) {
            getServer().getLogger().warning("No pattern configuration found!");
            section = new YamlConfiguration();
        }
        var templateItem = TemplateItem.fromConfig(section);
        var nameTranslate = Objects.requireNonNullElse(section.getString("nameTranslate"), "skin.skyisland.template.name");
        var loreTranslatePrefix = Objects.requireNonNull(section.getString("loreTranslateLinePrefix"), "skin.skyisland.template.lore");
        var loreTranslateLineCount = section.getInt("loreTranslateLineCount");
        var loreTranslate = IntStream.range(1, loreTranslateLineCount + 1)
                .mapToObj(i -> "%s.%s".formatted(loreTranslatePrefix, i))
                .toList();
        return new SkinPatternComponent(this, templateItem, nameTranslate, loreTranslate);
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
        if (itemAdderReference == null) {
            getLogger().warning("itemAdderReference not found");
            return Optional.empty();
        }
        var stack = CustomStack.getInstance(itemAdderReference);
        if (stack == null) {
            getSLF4JLogger().warn("Wrong itemAdderReference, can't found item {}", itemAdderReference);
            return Optional.empty();
        }
        var modelNamespace = stack.getItemStack().getItemMeta().getItemModel();
        if (modelNamespace == null) {
            getSLF4JLogger().warn("Wrong itemAdderReference, model {} have no itemModel", itemAdderReference);
            return Optional.empty();
        }
        return Optional.of(new ItemSkinDescription(
                new ItemSkin(ItemKey.fromString(id), name),
                modelNamespace.toString(),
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
            builder.itemModel(modelSection.getString("itemModel", "unknown"));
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
