package cofh.core.util.helpers;

import cofh.core.common.item.IAugmentItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

import static cofh.lib.util.constants.NBTTags.TAG_AUGMENT_DATA;
import static cofh.lib.util.constants.NBTTags.TAG_TYPE;

public final class AugmentDataHelper {

    private AugmentDataHelper() {

    }

    public static boolean isAugmentItem(ItemStack stack) {

        return !stack.isEmpty() && stack.getItem() instanceof IAugmentItem;
    }

    public static boolean hasAugmentData(ItemStack stack) {

        return getAugmentData(stack) != null;
    }

    @Nullable
    public static CompoundTag getAugmentData(ItemStack augment) {

        CompoundTag data = augment.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        CompoundTag augmentData = data.contains(TAG_AUGMENT_DATA, net.minecraft.nbt.Tag.TAG_COMPOUND) ? data.getCompound(TAG_AUGMENT_DATA) : null;
        if (augmentData == null && isAugmentItem(augment)) {
            return ((IAugmentItem) augment.getItem()).getAugmentData(augment);
        }
        return augmentData;
    }

    public static String getAugmentType(ItemStack augment) {

        CompoundTag augmentTag = getAugmentData(augment);
        return augmentTag != null ? augmentTag.getString(TAG_TYPE) : "";
    }

    public static Builder builder() {

        return new Builder();
    }

    // region DATA BUILDER
    public static class Builder {

        CompoundTag augmentData = new CompoundTag();

        public CompoundTag build() {

            return augmentData.isEmpty() ? null : augmentData;
        }

        public Builder type(String type) {

            augmentData.putString(TAG_TYPE, type);
            return this;
        }

        public Builder mod(String mod, float value) {

            augmentData.putFloat(mod, value);
            return this;
        }

        public Builder feature(String mod, String value) {

            augmentData.putString(mod, value);
            return this;
        }

    }
    // endregion
}
