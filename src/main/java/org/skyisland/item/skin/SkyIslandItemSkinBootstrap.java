package org.skyisland.item.skin;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import io.papermc.paper.tag.TagEntry;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.Keyed;
import org.bukkit.Material;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;

@SuppressWarnings({"UnstableApiUsage", "unused"})
public class SkyIslandItemSkinBootstrap implements PluginBootstrap {

    private static final String COLORED_MATERIAL_FILE = "colored.txt";
    private static final Pattern KEY_PATTERN = Pattern.compile("(?:([a-z0-9_\\-.]+:)?|:)[a-z0-9_\\-./]+");
    private final Set<Key> defaultDyeable = new HashSet<>();

    @Override
    public @NotNull JavaPlugin createPlugin(@NotNull PluginProviderContext context) {
        return new SkyIslandItemSkin(Collections.unmodifiableSet(defaultDyeable));
    }

    @Override
    public void bootstrap(BootstrapContext context) {
        List<String> items = loadColoredMaterials(context.getDataDirectory());

        context.getLifecycleManager().registerEventHandler(LifecycleEvents.TAGS.preFlatten(RegistryKey.ITEM).newHandler((handler) -> {
            defaultDyeable.clear();
            handler.registrar().getTag(ItemTypeTagKeys.DYEABLE).stream()
                    .map(Keyed::key)
                    .forEach(defaultDyeable::add);
            var additional = items.stream()
                    .filter(name -> KEY_PATTERN.matcher(name).matches())
                    .map(name -> TypedKey.create(RegistryKey.ITEM, name))
                    .map(TagEntry::valueEntry)
                    .toList();
            handler.registrar().addToTag(ItemTypeTagKeys.DYEABLE, additional);
        }));
    }

    private List<String> loadColoredMaterials(Path dir) {
        List<String> itemList = new ArrayList<>();
        try {
            Path file = dir.resolve(COLORED_MATERIAL_FILE);
            if (Files.notExists(file)) {
                Files.createDirectories(file.getParent());
                try (var os = new OutputStreamWriter(Files.newOutputStream(file))) {
                    os.write(Material.NETHERITE_SWORD.name());
                    os.write("\n");
                }
            }
            try (var scanner = new Scanner(new InputStreamReader(Files.newInputStream(file)))) {
                Arrays.stream(scanner.next().split("\\s+"))
                        .filter(s -> !s.isBlank())
                        .map(String::trim)
                        .map(s -> s.toLowerCase(Locale.ENGLISH))
                        .forEach(itemList::add);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return Collections.unmodifiableList(itemList);
    }

}
