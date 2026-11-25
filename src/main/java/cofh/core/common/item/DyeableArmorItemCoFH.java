package cofh.core.common.item;

import cofh.lib.common.item.ArmorMaterialCoFH;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;

public class DyeableArmorItemCoFH extends ArmorItemCoFH {

    public DyeableArmorItemCoFH(ArmorMaterial pMaterial, ArmorItem.Type pType, Item.Properties pProperties) {

        super(pMaterial, pType, pProperties);
    }

    public DyeableArmorItemCoFH(ArmorMaterialCoFH material, ArmorItem.Type type, Item.Properties properties) {

        super(material.asMaterial(true), type, properties.durability(material.getDurabilityForType(type)));
    }

}
