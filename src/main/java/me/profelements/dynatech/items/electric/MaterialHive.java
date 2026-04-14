package me.profelements.dynatech.items.electric;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.ItemSetting;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.core.attributes.Radioactive;
import io.github.thebusybiscuit.slimefun4.core.attributes.Radioactivity;
import me.profelements.dynatech.utils.CompatItemStack;
import io.github.thebusybiscuit.slimefun4.utils.ChestMenuUtils;
import io.github.thebusybiscuit.slimefun4.utils.SlimefunUtils;
import me.mrCookieSlime.CSCoreLibPlugin.general.Inventory.ChestMenu;
import me.mrCookieSlime.CSCoreLibPlugin.general.Inventory.ClickAction;
import me.mrCookieSlime.Slimefun.Objects.SlimefunItem.abstractItems.MachineRecipe;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset;
import me.profelements.dynatech.items.abstracts.AbstractElectricMachine;
import me.profelements.dynatech.items.misc.Bee;
import me.profelements.dynatech.registries.Items;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class MaterialHive extends AbstractElectricMachine implements Radioactive {

    private static final int BASE_RECIPE_TICKS = 1800;
    private static final int MIN_RECIPE_TICKS = 20;

    private static final int[] BACKGROUND_SLOTS = new int[] { 0, 1, 2, 6, 7, 8, 31, 36, 37, 38, 39, 40, 41, 42, 43,
            44 };
    private static final int[] INPUT_BORDER_SLOTS = new int[] { 9, 10, 11, 12, 18, 21, 27, 28, 29, 30 };
    private static final int[] OUTPUT_BORDER_SLOTS = new int[] { 14, 15, 16, 17, 23, 26, 32, 33, 34, 35 };

    private static final int[] BORDER_KEY = new int[] { 3, 5, 13 };
    private static final ItemStack UI_KEY = new SlimefunItemStack("_UI_KEY",
            Material.LIGHT_BLUE_STAINED_GLASS_PANE, " ").item();

    private static final int[] INPUT_SLOTS = new int[] { 19, 20, 4 };
    private static final int[] OUTPUT_SLOTS = new int[] { 24, 25 };

    public final ItemSetting<List<String>> vanillaItemsAccepted = new ItemSetting<>(this, "vanilla-items-accepted",
            getDefaultAllowedVanillaItems());
    public final ItemSetting<List<String>> slimefunItemsAccepted = new ItemSetting<>(this, "slimefun-items-accepted",
            getDefaultAllowedSlimefunItems());

    public MaterialHive(ItemGroup itemGroup, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe) {
        super(itemGroup, item, recipeType, recipe);
        addItemSetting(vanillaItemsAccepted, slimefunItemsAccepted);
    }

    @Override
    public MachineRecipe findNextRecipe(BlockMenu inv) {
        ItemStack key = inv.getItemInSlot(getInputSlots()[2]);
        if (key == null || key.getAmount() != 64) {
            return null;
        }

        int ticks = Math.max(MIN_RECIPE_TICKS, BASE_RECIPE_TICKS - getBeeTimeReductionTicks(inv));
        for (MachineRecipe recipe : recipes) {
            ItemStack input = recipe.getInput()[0];
            if (SlimefunUtils.isItemSimilar(key, input, true)) {
                ItemStack output = input.clone();
                output.setAmount(1);
                return new MachineRecipe(ticks, new ItemStack[] { input }, new ItemStack[] { output });
            }
        }
        return null;
    }

    private int getBeeTimeReductionTicks(BlockMenu inv) {
        ItemStack bee1 = inv.getItemInSlot(getInputSlots()[0]);
        ItemStack bee2 = inv.getItemInSlot(getInputSlots()[1]);

        return getBeeTimeReductionTicks(bee1) + getBeeTimeReductionTicks(bee2);
    }

    private int getBeeTimeReductionTicks(ItemStack beeStack) {
        Bee hiveBee = resolveBee(beeStack);
        if (hiveBee == null) {
            return 0;
        }

        return Math.round(hiveBee.getSpeedMultipler() * beeStack.getAmount() * 20F);
    }

    @Nullable
    private Bee resolveBee(@Nullable ItemStack beeStack) {
        if (beeStack == null) {
            return null;
        }

        SlimefunItem bee = SlimefunItem.getByItem(beeStack);
        if (bee instanceof Bee hiveBee) {
            return hiveBee;
        }

        // Fall back to the registered bee definitions so legacy stacks still speed up the hive.
        Bee naturalBee = resolveBeeFallback(beeStack, Items.BEE.stack().item(), Items.BEE.stack().getItemId());
        if (naturalBee != null) {
            return naturalBee;
        }

        Bee roboticBee = resolveBeeFallback(beeStack, Items.ROBOTIC_BEE.stack().item(),
                Items.ROBOTIC_BEE.stack().getItemId());
        if (roboticBee != null) {
            return roboticBee;
        }

        return resolveBeeFallback(beeStack, Items.ADVANCED_ROBOTIC_BEE.stack().item(),
                Items.ADVANCED_ROBOTIC_BEE.stack().getItemId());
    }

    @Nullable
    private Bee resolveBeeFallback(ItemStack beeStack, ItemStack expectedBee, String beeId) {
        Bee hiveBee = resolveBeeBySimilarity(beeStack, expectedBee, beeId);
        if (hiveBee != null) {
            return hiveBee;
        }

        return resolveBeeByDisplayName(beeStack, expectedBee, beeId);
    }

    @Nullable
    private Bee resolveBeeBySimilarity(ItemStack beeStack, ItemStack expectedBee, String beeId) {
        if (!SlimefunUtils.isItemSimilar(beeStack, expectedBee, true)) {
            return null;
        }

        SlimefunItem bee = SlimefunItem.getById(beeId);
        if (bee instanceof Bee hiveBee) {
            return hiveBee;
        }

        return null;
    }

    @Nullable
    private Bee resolveBeeByDisplayName(ItemStack beeStack, ItemStack expectedBee, String beeId) {
        if (beeStack.getType() != expectedBee.getType()) {
            return null;
        }

        ItemMeta beeMeta = beeStack.getItemMeta();
        ItemMeta expectedMeta = expectedBee.getItemMeta();
        if (beeMeta == null || expectedMeta == null || !beeMeta.hasDisplayName() || !expectedMeta.hasDisplayName()) {
            return null;
        }

        String actualName = ChatColor.stripColor(beeMeta.getDisplayName());
        String expectedName = ChatColor.stripColor(expectedMeta.getDisplayName());
        if (actualName == null || expectedName == null || !actualName.equalsIgnoreCase(expectedName)) {
            return null;
        }

        SlimefunItem bee = SlimefunItem.getById(beeId);
        if (bee instanceof Bee hiveBee) {
            return hiveBee;
        }

        return null;
    }

    public void registerDefaultHiveRecipes() {
        for (String slimefunItem : slimefunItemsAccepted.getValue()) {
            SlimefunItem sfItem = SlimefunItem.getById(slimefunItem);
            if (sfItem != null) {
                ItemStack item = sfItem.getItem().clone();
                item.setAmount(64);
                registerRecipe(new MachineRecipe(1800, new ItemStack[] { item },
                        new ItemStack[] { SlimefunItem.getById(slimefunItem).getItem() }));

            }
        }
        for (String material : vanillaItemsAccepted.getValue()) {
            ItemStack item = new ItemStack(Material.matchMaterial(material), 64);
            registerRecipe(new MachineRecipe(1800, new ItemStack[] { item },
                    new ItemStack[] { new ItemStack(Material.matchMaterial(material)) }));
        }
    }

    @Override
    public void postRegister() {
        super.postRegister();
        registerDefaultHiveRecipes();
    }

    @Nonnull
    @Override
    public Radioactivity getRadioactivity() {
        return Radioactivity.HIGH;
    }

    @Override
    public ItemStack getProgressBar() {
        return new ItemStack(Material.NETHERITE_HOE);
    }

    private static List<String> getDefaultAllowedVanillaItems() {
        List<String> materialsAllowed = new ArrayList<>();

        materialsAllowed.add("IRON_INGOT");
        materialsAllowed.add("GOLD_INGOT");
        materialsAllowed.add("NETHERITE_INGOT");
        materialsAllowed.add("DIAMOND");
        materialsAllowed.add("EMERALD");
        materialsAllowed.add("LAPIS_LAZULI");
        materialsAllowed.add("QUARTZ");
        materialsAllowed.add("REDSTONE");
        materialsAllowed.add("COAL");

        return materialsAllowed;
    }

    private static List<String> getDefaultAllowedSlimefunItems() {
        List<String> sfItemsAllowed = new ArrayList<>();

        // Ingots
        sfItemsAllowed.add("COPPER_INGOT");
        sfItemsAllowed.add("TIN_INGOT");
        sfItemsAllowed.add("SILVER_INGOT");
        sfItemsAllowed.add("ALUMINUM_INGOT");
        sfItemsAllowed.add("LEAD_INGOT");
        sfItemsAllowed.add("ZINC_INGOT");
        sfItemsAllowed.add("MAGNESIUM_INGOT");

        // Alloys
        sfItemsAllowed.add("STEEL_INGOT");
        sfItemsAllowed.add("DURALUMIN_INGOT");
        sfItemsAllowed.add("BILLON_INGOT");
        sfItemsAllowed.add("BRASS_INGOT");
        sfItemsAllowed.add("ALUMINUM_BRASS_INGOT");
        sfItemsAllowed.add("ALUMINUM_BRONZE_INGOT");
        sfItemsAllowed.add("CORINTHIAN_BRONZE_INGOT");
        sfItemsAllowed.add("SOLDER_INGOT");
        sfItemsAllowed.add("DAMASCUS_STEEL_INGOT");
        sfItemsAllowed.add("HARDENED_METAL_INGOT");
        sfItemsAllowed.add("REINFORCED_ALLOY_INGOT");
        sfItemsAllowed.add("FERROSILICON");
        sfItemsAllowed.add("GILDED_IRON");
        sfItemsAllowed.add("NICKEL_INGOT");
        sfItemsAllowed.add("COBALT_INGOT");
        sfItemsAllowed.add("REDSTONE_ALLOY");
        // Gems
        sfItemsAllowed.add("SYNTHETIC_DIAMOND");
        sfItemsAllowed.add("SYNTHETIC_EMERALD");
        sfItemsAllowed.add("SYNTHETIC_SAPPHIRE");
        sfItemsAllowed.add("CARBONADO");

        return sfItemsAllowed;
    }

    @Override
    public List<ItemStack> getDisplayRecipes() {
        List<ItemStack> display = new ArrayList<>();

        for (MachineRecipe recipe : recipes) {
            display.add(recipe.getInput()[0]);
            display.add(recipe.getOutput()[0]);
        }

        return display;

    }

    @Override
    protected void setupMenu(BlockMenuPreset preset) {
        for (int slot : BACKGROUND_SLOTS) {
            preset.addItem(slot, ChestMenuUtils.getBackground(), ChestMenuUtils.getEmptyClickHandler());
        }

        for (int slot : INPUT_BORDER_SLOTS) {
            preset.addItem(slot, ChestMenuUtils.getInputSlotTexture(), ChestMenuUtils.getEmptyClickHandler());
        }

        for (int slot : OUTPUT_BORDER_SLOTS) {
            preset.addItem(slot, ChestMenuUtils.getOutputSlotTexture(), ChestMenuUtils.getEmptyClickHandler());
        }

        preset.addItem(getProgressSlot(), CompatItemStack.of(Material.BLACK_STAINED_GLASS_PANE, " "),
                ChestMenuUtils.getEmptyClickHandler());

        for (int slot : getOutputSlots()) {
            preset.addMenuClickHandler(slot, new ChestMenu.AdvancedMenuClickHandler() {
                @Override
                public boolean onClick(InventoryClickEvent e, Player p, int slot, ItemStack cursor,
                        ClickAction action) {
                    return cursor.getType().isAir();
                }

                @Override
                public boolean onClick(Player p, int slot, ItemStack item, ClickAction action) {
                    return false;
                }
            });
        }
        ;

        preset.drawBackground(UI_KEY, BORDER_KEY);
    }

    @Override
    public int[] getInputSlots() {
        return INPUT_SLOTS;
    }

    @Override
    protected int[] getOutputSlots() {
        return OUTPUT_SLOTS;
    }

}

