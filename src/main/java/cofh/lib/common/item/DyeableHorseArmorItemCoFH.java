package cofh.lib.common.item;

import net.minecraft.resources.ResourceLocation;

public class DyeableHorseArmorItemCoFH extends HorseArmorItemCoFH {

    public DyeableHorseArmorItemCoFH(int protection, String texture, Properties builder) {

        this(protection, textureFor(texture), builder);
    }

    public DyeableHorseArmorItemCoFH(int protection, ResourceLocation texture, Properties builder) {

        super(protection, texture, builder, true);
    }

    @Override
    public DyeableHorseArmorItemCoFH setEnchantability(int enchantability) {

        super.setEnchantability(enchantability);
        return this;
    }

    @Override
    public DyeableHorseArmorItemCoFH setModId(String modId) {

        super.setModId(modId);
        return this;
    }
}