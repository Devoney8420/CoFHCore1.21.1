package cofh.core.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin (AnimalArmorItem.class)
public abstract class HorseArmorItemMixin extends ArmorItem {

    protected HorseArmorItemMixin(Holder<ArmorMaterial> material, Type type, Properties properties) {

        super(material, type, properties);
    }

    @Shadow
    public abstract AnimalArmorItem.BodyType getBodyType();

    @Override
    public int getEnchantmentValue() {

        return getBodyType() == AnimalArmorItem.BodyType.EQUESTRIAN ? 15 : super.getEnchantmentValue();
    }
}