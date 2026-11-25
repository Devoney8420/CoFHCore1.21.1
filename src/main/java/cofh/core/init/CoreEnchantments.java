package cofh.core.init;

import cofh.core.common.config.CoreEnchantConfig;
import cofh.lib.util.Utils;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import static cofh.core.util.references.CoreIDs.ID_HOLDING;
import static cofh.lib.util.constants.ModIds.ID_COFH_CORE;

public final class CoreEnchantments {

    public static final ResourceKey<Enchantment> HOLDING =
            ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(ID_COFH_CORE, ID_HOLDING));

    private CoreEnchantments() {

    }

    public static int getHoldingLevel(ItemStack stack) {

        return CoreEnchantConfig.holdingEnabled() ? Utils.getItemEnchantmentLevel(HOLDING, stack) : 0;
    }

    public static float getHoldingModifier(ItemEnchantments enchantments) {

        if (CoreEnchantConfig.holdingEnabled()) {
            for (Holder<Enchantment> enchantment : enchantments.keySet()) {
                if (enchantment.is(HOLDING)) {
                    return 1 + enchantments.getLevel(enchantment) / 2.0F;
                }
            }
        }
        return 1.0F;
    }
}
