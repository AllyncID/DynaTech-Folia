package me.profelements.dynatech.items.misc;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.core.multiblocks.MultiBlockMachine;
import me.profelements.dynatech.DynaTech;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nonnull;

public class WitherGolem extends MultiBlockMachine implements Listener {

    private static final Material HEAD_MATERIAL = Material.CARVED_PUMPKIN;
    private static final Material BODY_MATERIAL = Material.POLISHED_BLACKSTONE;

    public WitherGolem(ItemGroup itemGroup, SlimefunItemStack item) {
        super(itemGroup, item,
                new ItemStack[] {
                        null, new ItemStack(Material.CARVED_PUMPKIN), null,
                        null, new ItemStack(Material.POLISHED_BLACKSTONE), null,
                        null, new ItemStack(Material.POLISHED_BLACKSTONE), null
                },
                BlockFace.SELF);
        Bukkit.getPluginManager().registerEvents(this, DynaTech.getInstance());
    }

    @Override
    public void onInteract(@Nonnull Player p, @Nonnull Block b) {
        activateGolem(b);
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Block center = findCenterBlock(event.getBlockPlaced());
        if (center != null) {
            activateGolem(center);
        }
    }

    private Block findCenterBlock(Block placedBlock) {
        if (isValidStructure(placedBlock)) {
            return placedBlock;
        }

        Block below = placedBlock.getRelative(BlockFace.DOWN);
        if (isValidStructure(below)) {
            return below;
        }

        Block above = placedBlock.getRelative(BlockFace.UP);
        if (isValidStructure(above)) {
            return above;
        }

        return null;
    }

    private boolean isValidStructure(Block center) {
        return center.getType() == BODY_MATERIAL
                && center.getRelative(BlockFace.UP).getType() == HEAD_MATERIAL
                && center.getRelative(BlockFace.DOWN).getType() == BODY_MATERIAL;
    }

    private void activateGolem(Block center) {
        if (!isValidStructure(center)) {
            return;
        }

        Block pumpkinHead = center.getRelative(BlockFace.UP);
        Block bottomBlackstone = center.getRelative(BlockFace.DOWN);

        pumpkinHead.setType(Material.AIR);
        center.setType(Material.AIR);
        bottomBlackstone.setType(Material.AIR);

        center.getWorld().spawn(bottomBlackstone.getLocation().add(0.5, 0, 0.5), WitherSkeleton.class);
    }

}
