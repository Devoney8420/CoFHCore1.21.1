package cofh.lib.util.crafting;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.ItemStack;

/**
 * Extension of {@link ComparableItemStack} except NBT sensitive.
 * <p>
 * It is expected that this will have limited use, so this is a child class for overhead performance reasons.
 *
 * @author King Lemming
 */
public class ComparableItemStackNBT extends ComparableItemStack {

    public DataComponentPatch tag;

    public ComparableItemStackNBT(ItemStack stack) {

        super(stack);

        if (!stack.isEmpty() && !stack.getComponentsPatch().isEmpty()) {
            tag = stack.getComponentsPatch();
        }
    }

    @Override
    public boolean isStackEqual(ComparableItemStack other) {

        return super.isStackEqual(other) && other instanceof ComparableItemStackNBT tagged && isStackTagEqual(tagged);
    }

    private boolean isStackTagEqual(ComparableItemStackNBT other) {

        return tag == null ? other.tag == null : other.tag != null && tag.equals(other.tag);
    }

    @Override
    public ItemStack toItemStack() {

        ItemStack ret = super.toItemStack();

        if (!ret.isEmpty() && tag != null) {
            ret.applyComponents(tag);
        }
        return ret;
    }

    @Override
    public boolean equals(Object o) {

        return o instanceof ComparableItemStackNBT && isItemEqual((ComparableItemStack) o) && isStackTagEqual((ComparableItemStackNBT) o);
    }

    @Override
    public int hashCode() {

        return tag != null ? tag.hashCode() * 31 + super.hashCode() : super.hashCode();
    }

}
