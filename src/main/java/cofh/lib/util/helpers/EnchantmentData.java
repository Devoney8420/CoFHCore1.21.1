package cofh.lib.util.helpers;

import com.mojang.logging.LogUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.slf4j.Logger;

import static cofh.lib.util.constants.NBTTags.TAG_ENCHANTMENTS;

public final class EnchantmentData {

    private static final Logger LOG = LogUtils.getLogger();

    private EnchantmentData() {

    }

    public static ItemEnchantments read(HolderLookup.Provider registries, CompoundTag data) {

        Tag encoded = data.get(TAG_ENCHANTMENTS);
        if (encoded instanceof ListTag legacy) {
            var enchantments = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
            var lookup = registries.lookupOrThrow(Registries.ENCHANTMENT);
            for (int i = 0; i < legacy.size(); ++i) {
                CompoundTag entry = legacy.getCompound(i);
                ResourceLocation id = ResourceLocation.tryParse(entry.getString("id"));
                int level = Math.clamp(entry.getInt("lvl"), 0, 255);
                if (id != null && level > 0) {
                    lookup.get(ResourceKey.create(Registries.ENCHANTMENT, id))
                            .ifPresent(enchantment -> enchantments.upgrade(enchantment, level));
                }
            }
            return enchantments.toImmutable();
        }
        if (encoded == null) {
            return ItemEnchantments.EMPTY;
        }
        return ItemEnchantments.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), encoded)
                .resultOrPartial(error -> LOG.warn("Could not fully read stored enchantments: {}", error))
                .orElse(ItemEnchantments.EMPTY);
    }

    public static void write(HolderLookup.Provider registries, CompoundTag data, ItemEnchantments enchantments) {

        if (enchantments.isEmpty()) {
            data.remove(TAG_ENCHANTMENTS);
        } else {
            data.put(TAG_ENCHANTMENTS, ItemEnchantments.CODEC
                    .encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), enchantments).getOrThrow());
        }
    }
}
