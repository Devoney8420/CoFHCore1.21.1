package cofh.lib.init.data.loot;

import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;

public abstract class EntityLootSubProviderCoFH extends EntityLootSubProvider {

    protected EntityLootSubProviderCoFH(net.minecraft.core.HolderLookup.Provider registries) {

        super(FeatureFlags.VANILLA_SET, registries);
    }

}
