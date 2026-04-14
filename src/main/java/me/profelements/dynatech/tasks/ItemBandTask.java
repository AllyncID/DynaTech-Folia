package me.profelements.dynatech.tasks;

import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import me.profelements.dynatech.DynaTech;
import me.profelements.dynatech.items.misc.ItemBand;
import me.profelements.dynatech.utils.FoliaSupport;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class ItemBandTask implements Runnable {

    private static final NamespacedKey HEALTH_BOOST_MODIFIER_KEY =
            new NamespacedKey(DynaTech.getInstance(), "item_band_health_boost");

    @Override
    public void run() {
        FoliaSupport.forEachOnlinePlayer(DynaTech.getInstance(), this::updatePlayer);
    }

    private void updatePlayer(@Nonnull Player p) {
        if (!p.isValid() || p.isDead()) {
            return;
        }

        double healthBoostAmount = 0.0D;

        for (ItemStack item : p.getEquipment().getArmorContents()) {
            healthBoostAmount = Math.max(healthBoostAmount, testItemBand(p, item));
        }
        healthBoostAmount = Math.max(healthBoostAmount, testItemBand(p, p.getEquipment().getItemInMainHand()));
        healthBoostAmount = Math.max(healthBoostAmount, testItemBand(p, p.getEquipment().getItemInOffHand()));

        updateHealthBoost(p, healthBoostAmount);
    }

    private static double testItemBand(@Nonnull Player p, @Nullable ItemStack item) {
        if (item != null && item.getType() != Material.AIR && item.hasItemMeta()) {
            String id = ItemBand.getAppliedBandId(item);

            if (id != null) {
                SlimefunItem sfItem = SlimefunItem.getById(id);

                if (sfItem instanceof ItemBand) {
                    ItemBand itemBand = (ItemBand) sfItem;
                    double healthBoostAmount = 0.0D;

                    // Debug: log detection
                    DynaTech.getInstance().getLogger().fine(() -> "Detected ItemBand '" + id + "' on player '" + p.getName() + "' item: " + item);

                    for (PotionEffect pe : itemBand.getPotionEffects()) {
                        if (pe.getType() == PotionEffectType.HEALTH_BOOST) {
                            healthBoostAmount = Math.max(healthBoostAmount, getHealthBoostAmount(pe));
                        } else {
                            // Only apply if missing or weaker/expiring to reduce churn and network updates
                            PotionEffect existing = p.getPotionEffect(pe.getType());
                            boolean shouldApply = false;

                            if (existing == null) {
                                shouldApply = true;
                            } else {
                                if (existing.getAmplifier() < pe.getAmplifier() || existing.getDuration() < pe.getDuration() / 2) {
                                    shouldApply = true;
                                }
                            }

                            if (shouldApply) {
                                boolean applied = p.addPotionEffect(pe);
                                if (!applied) {
                                    DynaTech.getInstance().getLogger().warning("Failed to apply potion effect " + pe.getType() + " to " + p.getName() + " from ItemBand " + id);
                                }
                            }
                        }
                    }

                    return healthBoostAmount;
                }
            }
        }

        return 0.0D;
    }

    private static double getHealthBoostAmount(@Nonnull PotionEffect effect) {
        return 4.0D * (effect.getAmplifier() + 1);
    }

    private static void updateHealthBoost(@Nonnull Player p, double healthBoostAmount) {
        AttributeInstance maxHealth = p.getAttribute(Attribute.MAX_HEALTH);

        if (maxHealth == null) {
            return;
        }

        maxHealth.removeModifier(HEALTH_BOOST_MODIFIER_KEY);

        if (healthBoostAmount > 0.0D) {
            maxHealth.addTransientModifier(new AttributeModifier(
                    HEALTH_BOOST_MODIFIER_KEY,
                    healthBoostAmount,
                    AttributeModifier.Operation.ADD_NUMBER
            ));
        }

        double currentMaxHealth = maxHealth.getValue();
        if (p.getHealth() > currentMaxHealth) {
            p.setHealth(currentMaxHealth);
        }
    }

}
