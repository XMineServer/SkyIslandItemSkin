package org.skyisland.item.skin;

import org.bukkit.Color;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.data.Levelled;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.skyisland.item.skin.item.ItemSkinDescription;

import java.util.*;
import java.util.stream.Stream;

public class DyeRecipeHandler implements Listener {

    private static final Map<Material, Color> DYE_MAP;

    static {
        Map<Material, Color> map = new HashMap<>();
        map.put(Material.WHITE_DYE, Color.fromRGB(0xF9FFFE));
        map.put(Material.ORANGE_DYE, Color.fromRGB(0xF9801D));
        map.put(Material.MAGENTA_DYE, Color.fromRGB(0xC74EBD));
        map.put(Material.LIGHT_BLUE_DYE, Color.fromRGB(0x3AB3DA));
        map.put(Material.YELLOW_DYE, Color.fromRGB(0xFED83D));
        map.put(Material.LIME_DYE, Color.fromRGB(0x80C71F));
        map.put(Material.PINK_DYE, Color.fromRGB(0xF38BAA));
        map.put(Material.GRAY_DYE, Color.fromRGB(0x474F52));
        map.put(Material.LIGHT_GRAY_DYE, Color.fromRGB(0x9D9D97));
        map.put(Material.CYAN_DYE, Color.fromRGB(0x169C9C));
        map.put(Material.PURPLE_DYE, Color.fromRGB(0x8932B8));
        map.put(Material.BLUE_DYE, Color.fromRGB(0x3C44AA));
        map.put(Material.BROWN_DYE, Color.fromRGB(0x835432));
        map.put(Material.GREEN_DYE, Color.fromRGB(0x5E7C16));
        map.put(Material.RED_DYE, Color.fromRGB(0xB02E26));
        map.put(Material.BLACK_DYE, Color.fromRGB(0x1D1D21));
        DYE_MAP = Collections.unmodifiableMap(map);
    }

    private final ItemSkinComponent itemSkinComponent;
    private final Set<NamespacedKey> recipeKeys;
    private final Collection<ShapelessRecipe> recipes;

    public DyeRecipeHandler(JavaPlugin plugin, ItemSkinComponent itemSkinComponent, Collection<Material> dyeableRecipe) {
        this.itemSkinComponent = itemSkinComponent;
        this.recipes = createDyeRecipe(plugin, dyeableRecipe);
        this.recipeKeys = Set.of(this.recipes.stream().map(CraftingRecipe::getKey).toArray(NamespacedKey[]::new));
    }

    private static RecipeChoice dyeRecipeChoose() {
        return new RecipeChoice.MaterialChoice(DYE_MAP.keySet().toArray(Material[]::new));
    }

    private static Collection<ShapelessRecipe> createDyeRecipe(JavaPlugin plugin, Collection<Material> dyeableRecipe) {
        if (dyeableRecipe.isEmpty()) return Collections.emptyList();
        ArrayList<ShapelessRecipe> recipes = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            ShapelessRecipe recipe = new ShapelessRecipe(
                    new NamespacedKey(plugin, "skin_dye_" + i),
                    new ItemStack(Material.WHITE_DYE)
            );
            recipe.addIngredient(new RecipeChoice.MaterialChoice(dyeableRecipe.toArray(Material[]::new)));
            for (int j = 0; j < i; j++) {
                recipe.addIngredient(dyeRecipeChoose());
            }
            recipes.add(recipe);
        }
        return recipes;
    }

    public Collection<? extends Recipe> getRecipes() {
        return Collections.unmodifiableCollection(recipes);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void dyeRecipeHandler(PrepareItemCraftEvent e) {
        if (!(e.getRecipe() instanceof Keyed keyedRecipe)) return;
        if (recipeKeys.contains(keyedRecipe.getKey())) {
            e.getInventory().setResult(null);

            boolean isMatchRecipe = Arrays.stream(e.getInventory().getMatrix())
                    .filter(Objects::nonNull)
                    .allMatch(i -> isCustomColored(i) || isDye(i));
            if (!isMatchRecipe) return;

            List<ItemStack> notDyeItems = Arrays.stream(e.getInventory().getMatrix())
                    .filter(Objects::nonNull)
                    .filter(s -> !isDye(s))
                    .toList();
            if (notDyeItems.size() != 1) {
                return;
            }
            var item = notDyeItems.getFirst().clone();
            if (!isCustomColored(item)) {
                return;
            }

            List<ItemStack> dyes = Arrays.stream(e.getInventory().getMatrix())
                    .filter(Objects::nonNull)
                    .filter(this::isDye)
                    .toList();

            var colors = Stream.concat(
                    itemSkinComponent.getColor(item).stream(),
                    dyes.stream()
                            .map(ItemStack::getType)
                            .map(DYE_MAP::get)
                            .filter(Objects::nonNull)
            ).toList();

            itemSkinComponent.setColor(item, mixColors(colors));
            e.getInventory().setResult(item);
        }
    }

    private Color mixColors(Collection<Color> colors) {
        int red = (int) colors.stream().mapToInt(Color::getRed).average().orElse(0);
        int green = (int) colors.stream().mapToInt(Color::getGreen).average().orElse(0);
        int blue = (int) colors.stream().mapToInt(Color::getBlue).average().orElse(0);
        red = Math.max(0, Math.min(255, red));
        green = Math.max(0, Math.min(255, green));
        blue = Math.max(0, Math.min(255, blue));
        return Color.fromRGB(red, green, blue);
    }

    @EventHandler(ignoreCancelled = true)
    public void colorClearingHandler(PlayerInteractEvent e) {
        Block b = e.getClickedBlock();
        ItemStack usedItem = e.getItem();
        // проверки на null
        if (b == null) return;
        if (usedItem == null) return;
        // проверяет тип блока
        if (b.getType() != Material.WATER_CAULDRON) return;
        // проверяет тип предмета
        if (!isCustomColored(usedItem)) return;
        // имеет ли предмет цвет
        if (!itemSkinComponent.hasColor(usedItem)) return;

        // пробует отнять воду из котла
        if (b.getBlockData() instanceof Levelled levelled) {
            int level = levelled.getLevel();
            if (level <= levelled.getMinimumLevel()) {
                b.setType(Material.CAULDRON);
            } else {
                levelled.setLevel(level - 1);
                b.setBlockData(levelled);
            }
        } else {
            return;
        }

        // снимаем цвет с предмета
        itemSkinComponent.clearColor(usedItem);
    }

    private boolean isDye(ItemStack item) {
        return DYE_MAP.containsKey(item.getType());
    }

    private boolean isCustomColored(ItemStack item) {
        return itemSkinComponent.getSkin(item)
                .map(ItemSkinDescription::colored)
                .orElse(false);
    }


}
