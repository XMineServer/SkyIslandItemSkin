package org.skyisland.item.skin;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.regex.Pattern;

@SuppressWarnings({"UnstableApiUsage", "unused"})
public class SkyIslandItemSkinBootstrap implements PluginBootstrap {

    private static final String COLORED_MATERIAL_FILE = "colored.txt";
    private static final Pattern KEY_PATTERN = Pattern.compile("(?:([a-z0-9_\\-.]+:)?|:)[a-z0-9_\\-./]+");

    @Override
    public @NotNull JavaPlugin createPlugin(@NotNull PluginProviderContext context) {
        return new SkyIslandItemSkin();
    }

    @Override
    public void bootstrap(@NonNull BootstrapContext context) {}

}
