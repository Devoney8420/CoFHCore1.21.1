package cofh.lib.api.item;

import cofh.lib.util.helpers.MathHelper;
import cofh.lib.util.helpers.StackData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

import static cofh.core.init.CoreDataComponents.CONTAINER_FLUID;
import static cofh.lib.api.ContainerType.FLUID;
import static cofh.lib.util.constants.NBTTags.TAG_FLUID;

/** An item with a single tank that can be filled or drained externally. */
public interface IFluidContainerItem extends IContainerItem {

    default int getSpace(ItemStack container) {

        return getCapacity(container) - getFluidAmount(container);
    }

    default int getScaledFluidStored(ItemStack container, int scale) {

        int capacity = getCapacity(container);
        return capacity <= 0 ? 0 : MathHelper.round((double) getFluidAmount(container) * scale / capacity);
    }

    default int getFluidAmount(ItemStack container) {

        return getFluid(container).getAmount();
    }

    default FluidStack getFluid(ItemStack container) {

        SimpleFluidContent content = container.get(CONTAINER_FLUID);
        if (content != null) {
            return content.copy();
        }
        CustomData legacy = container.get(DataComponents.CUSTOM_DATA);
        if (legacy == null || !legacy.contains(TAG_FLUID)) {
            return FluidStack.EMPTY;
        }
        var registries = StackData.builtInRegistries();
        return StackData.readFluid(registries, legacy.copyTag().getCompound(TAG_FLUID));
    }

    default void setFluid(ItemStack container, FluidStack fluid) {

        if (fluid.isEmpty()) {
            container.remove(CONTAINER_FLUID.get());
        } else {
            container.set(CONTAINER_FLUID, SimpleFluidContent.copyOf(fluid));
        }
        CustomData legacy = container.get(DataComponents.CUSTOM_DATA);
        if (legacy != null && legacy.contains(TAG_FLUID)) {
            CustomData.update(DataComponents.CUSTOM_DATA, container, tag -> tag.remove(TAG_FLUID));
        }
    }

    default boolean isFluidValid(ItemStack container, FluidStack resource) {

        return true;
    }

    int getCapacity(ItemStack container);

    default int fill(ItemStack container, FluidStack resource, FluidAction action) {

        if (resource.isEmpty() || !isFluidValid(container, resource)) {
            return 0;
        }
        int capacity = getCapacity(container);
        if (capacity <= 0) {
            return 0;
        }
        if (isCreative(container, FLUID)) {
            if (action.execute()) {
                setFluid(container, resource.copyWithAmount(capacity));
            }
            return resource.getAmount();
        }
        FluidStack stored = getFluid(container);
        if (!stored.isEmpty() && !FluidStack.isSameFluidSameComponents(stored, resource)) {
            return 0;
        }
        int filled = Math.min(Math.max(0, capacity - stored.getAmount()), resource.getAmount());
        if (action.execute() && filled > 0) {
            setFluid(container, resource.copyWithAmount(stored.getAmount() + filled));
        }
        return filled;
    }

    default FluidStack drain(ItemStack container, int maxDrain, FluidAction action) {

        if (maxDrain <= 0) {
            return FluidStack.EMPTY;
        }
        FluidStack stored = getFluid(container);
        if (stored.isEmpty()) {
            return FluidStack.EMPTY;
        }
        boolean creative = isCreative(container, FLUID);
        int drained = creative ? maxDrain : Math.min(stored.getAmount(), maxDrain);
        if (action.execute() && !creative) {
            setFluid(container, stored.copyWithAmount(stored.getAmount() - drained));
        }
        return stored.copyWithAmount(drained);
    }
}
