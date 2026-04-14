package me.profelements.dynatech.registries;

import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.libraries.dough.collections.RandomizedSet;
import me.mrCookieSlime.Slimefun.Objects.SlimefunItem.abstractItems.MachineRecipe;
import me.profelements.dynatech.utils.CompatItemStack;

import me.profelements.dynatech.items.electric.MaterialHive;
import me.profelements.dynatech.items.electric.machines.Orechid;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class RecipeTypes {

    public static RecipeType SCOOPING;
    public static RecipeType OVENING;
    public static RecipeType BLOCK_DROP;
    public static RecipeType TREE_GROWTH_CHAMBER;
    public static RecipeType MATERIAL_HIVE;
    public static RecipeType PETAL_APOTHECARY;
    public static RecipeType ORECHID;

    public static void init(Registry<RecipeType> registry) {
        SCOOPING = new RecipeType(Keys.SCOOPING.key(),
                CompatItemStack.of(Material.IRON_SHOVEL, "Use the Scoop to get this item."));

        OVENING = new RecipeType(Keys.OVENING.key(),
                CompatItemStack.of(Material.SMOKER, "Throw into the Coal Coke Oven multiblock"));

        BLOCK_DROP = new RecipeType(Keys.BLOCK_DROP.key(),
                CompatItemStack.of(Material.COBWEB, "Drops from a block"));

        TREE_GROWTH_CHAMBER = new RecipeType(Keys.TREE_GROWTH_CHAMBER.key(),
                CompatItemStack.of(Material.LIME_CONCRETE, "Throw into the Tree Growth Chamber machine"));

        MATERIAL_HIVE = new RecipeType(Keys.MATERIAL_HIVE.key(),
                Items.MATERIAL_HIVE.stack().item(),
                (recipe, output) -> {
                    MaterialHive materialHive = ((MaterialHive) Items.MATERIAL_HIVE.stack().getItem());
                    materialHive.getMachineRecipes().add(new MachineRecipe(1800, recipe, new ItemStack[] { output }));
                });

        PETAL_APOTHECARY = new RecipeType(Keys.PETAL_APOTHECARY.key(),
                Items.PETAL_APOTHECARY.stack().item(),
                (recipe, output) -> {

                });

        ORECHID = new RecipeType(Keys.ORECHID.key(), Items.ORECHID.stack().item(),
                (recipe, output) -> {
                    // Grab first item for input
                    Material inputMaterial = recipe[0].getType();
                    RandomizedSet<ItemStack> set = Orechid.oreMap.getOrDefault(inputMaterial, new RandomizedSet<>());
                    set.add(output, output.getAmount());
                    Orechid.oreMap.put(inputMaterial, set);
                });

        registry.register(Keys.SCOOPING, SCOOPING);
        registry.register(Keys.OVENING, OVENING);
        registry.register(Keys.BLOCK_DROP, BLOCK_DROP);
        registry.register(Keys.TREE_GROWTH_CHAMBER, TREE_GROWTH_CHAMBER);
        registry.register(Keys.MATERIAL_HIVE, MATERIAL_HIVE);
        registry.register(Keys.PETAL_APOTHECARY, PETAL_APOTHECARY);
        registry.register(Keys.ORECHID, ORECHID);
    }

    public static final class Keys {
        public static final TypedKey<RecipeType> SCOOPING = TypedKey.create("dynatech", "scooping");
        public static final TypedKey<RecipeType> OVENING = TypedKey.create("dynatech", "ovening");
        public static final TypedKey<RecipeType> BLOCK_DROP = TypedKey.create("dynatech", "block_drop");
        public static final TypedKey<RecipeType> TREE_GROWTH_CHAMBER = TypedKey.create("dynatech",
                "tree_growth_chamber");
        public static final TypedKey<RecipeType> MATERIAL_HIVE = TypedKey.create("dynatech", "material_hive");
        public static final TypedKey<RecipeType> PETAL_APOTHECARY = TypedKey.create("dynatech", "petal_apothecary");
        public static final TypedKey<RecipeType> ORECHID = TypedKey.create("dynatech", "orechid");
    }
}

