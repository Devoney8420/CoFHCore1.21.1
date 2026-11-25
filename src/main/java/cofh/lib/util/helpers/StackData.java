package cofh.lib.util.helpers;

import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

import static net.minecraft.nbt.Tag.TAG_ANY_NUMERIC;
import static net.minecraft.nbt.Tag.TAG_STRING;

public final class StackData {

    private static final int LEGACY_ITEM_DATA_VERSION = 3465; // Minecraft 1.20.1
    private static final String LARGE_ITEM_COUNT = "IntCount";

    private StackData() {
    }

    public static HolderLookup.Provider builtInRegistries() {

        return RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
    }

    public static ItemStack readItem(HolderLookup.Provider registries, CompoundTag tag) {

        if (!tag.contains("id", TAG_STRING)) {
            return ItemStack.EMPTY;
        }
        boolean legacy = tag.contains("Count", TAG_ANY_NUMERIC);
        int count = legacy ? tag.getByte("Count") : tag.contains("count", TAG_ANY_NUMERIC) ? tag.getInt("count") : 1;
        count = Math.max(count, tag.getInt(LARGE_ITEM_COUNT));
        if (count <= 0) {
            return ItemStack.EMPTY;
        }

        CompoundTag data = tag;
        if (legacy) {
            CompoundTag oldStack = tag.copy();
            oldStack.putByte("Count", (byte) 1);
            data = upgradeItem(oldStack);
        } else if (count > 99 && tag.getInt("count") > 99) {
            data = tag.copy();
            data.putInt("count", 1);
        }
        ItemStack stack = ItemStack.parseOptional(registries, data);
        if (!stack.isEmpty()) {
            stack.setCount(count);
        }
        return stack;
    }

    public static CompoundTag writeItem(HolderLookup.Provider registries, ItemStack stack, CompoundTag tag) {

        boolean large = stack.getCount() > 99; // Vanilla's ItemStack codec accepts at most 99.
        ItemStack encodedStack = large ? stack.copyWithCount(1) : stack;
        CompoundTag encoded = (CompoundTag) encodedStack.saveOptional(registries);
        for (String key : new String[]{"id", "count", "Count", "tag", "components", LARGE_ITEM_COUNT}) {
            tag.remove(key);
        }
        tag.merge(encoded);
        if (large) {
            tag.putInt(LARGE_ITEM_COUNT, stack.getCount());
        }
        return tag;
    }

    public static FluidStack readFluid(HolderLookup.Provider registries, CompoundTag tag) {

        if (tag.contains("id", TAG_STRING)) {
            return FluidStack.parseOptional(registries, tag);
        }
        if (!tag.contains("FluidName", TAG_STRING) || tag.getInt("Amount") <= 0) {
            return FluidStack.EMPTY;
        }
        ResourceLocation fluidId = ResourceLocation.tryParse(tag.getString("FluidName"));
        var fluid = fluidId == null ? Fluids.EMPTY : BuiltInRegistries.FLUID.getOptional(fluidId).orElse(Fluids.EMPTY);
        if (fluid == Fluids.EMPTY) {
            return FluidStack.EMPTY;
        }
        var stack = new FluidStack(fluid, tag.getInt("Amount"));
        applyLegacyFluidData(registries, stack, tag.getCompound("Tag"));
        return stack;
    }

    public static void applyLegacyFluidData(HolderLookup.Provider registries, FluidStack stack, CompoundTag oldData) {

        if (oldData.contains("Potion") || oldData.contains("CustomPotionEffects") || oldData.contains("CustomPotionColor")) {
            CompoundTag oldPotion = new CompoundTag();
            oldPotion.putString("id", "minecraft:potion");
            oldPotion.putByte("Count", (byte) 1);
            oldPotion.put("tag", oldData.copy());
            ItemStack potion = ItemStack.parseOptional(registries, upgradeItem(oldPotion));
            if (!potion.isEmpty()) {
                stack.applyComponents(potion.getComponentsPatch());
            }
        } else if (!oldData.isEmpty()) {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(oldData));
        }
    }

    public static CompoundTag writeFluid(HolderLookup.Provider registries, FluidStack stack, CompoundTag tag) {

        CompoundTag encoded = (CompoundTag) stack.saveOptional(registries);
        for (String key : new String[]{"id", "amount", "components", "FluidName", "Amount", "Tag"}) {
            tag.remove(key);
        }
        return tag.merge(encoded);
    }

    private static CompoundTag upgradeItem(CompoundTag tag) {

        int currentVersion = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
        return (CompoundTag) DataFixers.getDataFixer().update(References.ITEM_STACK,
                new Dynamic<>(NbtOps.INSTANCE, tag), LEGACY_ITEM_DATA_VERSION, currentVersion).getValue();
    }
}
