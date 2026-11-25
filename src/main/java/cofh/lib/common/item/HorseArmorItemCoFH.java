package cofh.lib.common.item;

import cofh.lib.api.item.ICoFHItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Holder;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;

public class HorseArmorItemCoFH extends AnimalArmorItem implements ICoFHItem {

    protected int enchantability = 1;
    private final ResourceLocation texture;

    public HorseArmorItemCoFH(int protection, String material, Properties builder) {

        this(protection, textureFor(material), builder);
    }

    public HorseArmorItemCoFH(int protection, ResourceLocation texture, Properties builder) {

        this(protection, texture, builder, false);
    }

    protected HorseArmorItemCoFH(int protection, ResourceLocation texture, Properties builder, boolean dyeable) {

        super(Holder.direct(new ArmorMaterial(Map.of(Type.BODY, protection), 1,
                ArmorMaterials.LEATHER.value().equipSound(), () -> Ingredient.EMPTY,
                List.of(new ArmorMaterial.Layer(texture)), 0, 0)), BodyType.EQUESTRIAN, dyeable, builder);
        this.texture = texture;
    }

    protected static ResourceLocation textureFor(String material) {

        return ResourceLocation.parse(material).withPath(path -> "textures/entity/horse/armor/horse_armor_" + path + ".png");
    }

    @Override
    public ResourceLocation getTexture() {

        return texture;
    }

    @Override
    public ResourceLocation getOverlayTexture() {

        return null;
    }

    public HorseArmorItemCoFH setEnchantability(int enchantability) {

        this.enchantability = enchantability;
        return this;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {

        return enchantability > 0;
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {

        return enchantability;
    }

    // region DISPLAY
    protected String modId = "";

    @Override
    public HorseArmorItemCoFH setModId(String modId) {

        this.modId = modId;
        return this;
    }

    @Override
    public String getCreatorModId(ItemStack itemStack) {

        return modId == null || modId.isEmpty() ? super.getCreatorModId(itemStack) : modId;
    }
    // endregion
}
