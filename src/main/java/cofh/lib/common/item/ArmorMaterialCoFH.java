package cofh.lib.common.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.LazyLoadedValue;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

public class ArmorMaterialCoFH {

    protected static final int[] MAX_DAMAGE_ARRAY = new int[]{13, 15, 16, 11};
    protected final String name;
    protected final int maxDamageFactor;
    protected final int[] damageReductionAmountArray;
    protected final int enchantability;
    protected final SoundEvent soundEvent;
    protected final float toughness;
    protected final float knockbackResistance;
    protected final LazyLoadedValue<Ingredient> repairMaterial;

    public ArmorMaterialCoFH(String nameIn, int maxDamageFactorIn, int[] damageReductionAmountsIn, int enchantabilityIn, SoundEvent equipSoundIn, float toughnessIn, float knockbackResistanceIn, Supplier<Ingredient> repairMaterialSupplier) {

        this.name = nameIn;
        this.maxDamageFactor = maxDamageFactorIn;
        this.damageReductionAmountArray = damageReductionAmountsIn;
        this.enchantability = enchantabilityIn;
        this.soundEvent = equipSoundIn;
        this.toughness = toughnessIn;
        this.knockbackResistance = knockbackResistanceIn;
        this.repairMaterial = new LazyLoadedValue<>(repairMaterialSupplier);
    }

    // region ArmorMaterial
    public int getDurabilityForType(ArmorItem.Type pType) {

        return pType.getDurability(maxDamageFactor);
    }

    public int getDefenseForType(ArmorItem.Type pType) {

        return this.damageReductionAmountArray[pType.getSlot().getIndex()];
    }

    public int getEnchantmentValue() {

        return this.enchantability;
    }

    public SoundEvent getEquipSound() {

        return this.soundEvent;
    }

    public Ingredient getRepairIngredient() {

        return this.repairMaterial.get();
    }

    public String getName() {

        return this.name;
    }

    public float getToughness() {

        return this.toughness;
    }

    public float getKnockbackResistance() {

        return this.knockbackResistance;
    }
    public Holder<ArmorMaterial> asMaterial(boolean dyeable) {

        var defense = new EnumMap<ArmorItem.Type, Integer>(ArmorItem.Type.class);
        for (var type : ArmorItem.Type.values()) {
            defense.put(type, type == ArmorItem.Type.BODY ? 0 : getDefenseForType(type));
        }
        var texture = ResourceLocation.parse(name);
        var layers = dyeable
                ? List.of(new ArmorMaterial.Layer(texture, "", true), new ArmorMaterial.Layer(texture, "_overlay", false))
                : List.of(new ArmorMaterial.Layer(texture));
        return Holder.direct(new ArmorMaterial(defense, enchantability, Holder.direct(soundEvent),
                repairMaterial::get, layers, toughness, knockbackResistance));
    }

    // endregion
}
