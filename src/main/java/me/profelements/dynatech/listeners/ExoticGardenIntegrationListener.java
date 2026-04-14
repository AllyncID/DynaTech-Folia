package me.profelements.dynatech.listeners;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import io.github.bakedlibs.dough.collections.Pair;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.events.SlimefunItemRegistryFinalizedEvent;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.implementation.Slimefun;
import me.mrCookieSlime.Slimefun.Objects.SlimefunItem.abstractItems.MachineRecipe;
import me.profelements.dynatech.items.backpacks.PicnicBasket;
import me.profelements.dynatech.items.electric.SeedPlucker;
import me.profelements.dynatech.items.electric.generators.CulinaryGenerator;
import me.profelements.dynatech.items.electric.growthchambers.GrowthChamber;
import me.profelements.dynatech.items.electric.growthchambers.GrowthChamberMK2;
import me.profelements.dynatech.registries.Items;
import me.profelements.dynatech.utils.AddonReflection;

public class ExoticGardenIntegrationListener implements Listener {

    public ExoticGardenIntegrationListener(Plugin plugin) {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onSlimefunRegistyFinalized(SlimefunItemRegistryFinalizedEvent e) {
        boolean exoticGardenInstalled = Bukkit.getServer().getPluginManager().isPluginEnabled("ExoticGarden");
        SlimefunItem item1 = SlimefunItem.getByItem(Items.FOOD_GENERATOR.stack());
        SlimefunItem item2 = SlimefunItem.getByItem(Items.SEED_PLUCKER.stack());
        SlimefunItem item3 = SlimefunItem.getByItem(Items.GROWTH_CHAMBER.stack());
        SlimefunItem item4 = SlimefunItem.getByItem(Items.GROWTH_CHAMBER_MK2.stack());

        RecipeType harvestBush = AddonReflection.getRecipeType(
                "io.github.thebusybiscuit.exoticgarden.ExoticGardenRecipeTypes",
                "HARVEST_BUSH");
        RecipeType harvestTree = AddonReflection.getRecipeType(
                "io.github.thebusybiscuit.exoticgarden.ExoticGardenRecipeTypes",
                "HARVEST_TREE");

        if (item1 instanceof CulinaryGenerator cg1 && item3 instanceof GrowthChamber gc
                && item4 instanceof GrowthChamberMK2 gc2 && item2 instanceof SeedPlucker sp1
                && exoticGardenInstalled && harvestBush != null && harvestTree != null) {
            for (SlimefunItem item : Slimefun.getRegistry().getEnabledSlimefunItems()) {
                if (AddonReflection.isInstance(item, "io.github.thebusybiscuit.exoticgarden.items.CustomFood")) {
                    Integer foodValue = AddonReflection.invokeInt(item, "getFoodValue");

                    if (foodValue != null) {
                        cg1.registerFuel(item.getItem(), foodValue * 4);
                        PicnicBasket.registerFood(item.getItem(), new Pair<>(foodValue, 10F));
                    }
                }

                ItemStack[] recipe = item.getRecipe();

                if ((item.getRecipeType() == harvestBush || item.getRecipeType() == harvestTree)
                        && recipe.length > 4
                        && recipe[4] != null) {
                    gc.registerRecipe(new MachineRecipe(30, new ItemStack[] { item.getRecipe()[4] },
                            new ItemStack[] { item.getRecipe()[4], item.getRecipeOutput() }));
                    gc2.registerRecipe(new MachineRecipe(30, new ItemStack[] { item.getRecipe()[4] },
                            new ItemStack[] { item.getRecipe()[4], item.getRecipeOutput() }));
                    sp1.registerRecipe(new MachineRecipe(10, new ItemStack[] { item.getRecipeOutput() },
                            new ItemStack[] { item.getRecipe()[4] }));
                }

                if (item.getId().contains("_ESSENCE")) {
                    SlimefunItem orePlant = SlimefunItem.getById(item.getId().replace("_ESSENCE", "_PLANT"));
                    if (orePlant != null) {
                        gc.registerRecipe(new MachineRecipe(30, new ItemStack[] { orePlant.getItem() },
                                new ItemStack[] { orePlant.getItem(), item.getItem() }));
                        gc2.registerRecipe(new MachineRecipe(30, new ItemStack[] { orePlant.getItem() },
                                new ItemStack[] { orePlant.getItem(), item.getItem(), }));
                    }
                }
            }
        }
    }
}
