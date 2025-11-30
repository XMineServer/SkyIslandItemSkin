package org.skyisland.item.skin;

import org.bukkit.configuration.ConfigurationSection;
import org.skyisland.item.skin.skin.ItemSkinDescription;

import java.util.ArrayList;
import java.util.List;

public class ConfigParser {

    public static List<ItemSkinDescription> loadItemSkins(ConfigurationSection configurationSection) {
        List<ItemSkinDescription> skins = new ArrayList<>();
        for (String namespace : configurationSection.getKeys(false)) {
            var namespaceSection = configurationSection.getConfigurationSection(namespace);
            if (namespaceSection == null) continue;
            for (String key : configurationSection.getKeys(false)) {
                var itemSection = namespaceSection.getConfigurationSection(key);
                for (String customModel : itemSection.getKeys(false)) {
                    var builder = ItemSkinDescription.builder()
                            .namespace(namespace)
                            .key(key)
                            .customModel(customModel);
                    builder.colored(itemSection.getBoolean("colored", false));
                    builder.translateName(itemSection.getString("translateName", "unknown"));
                    skins.add(builder.build());
                }
            }
        }
        return skins;
    }

}
