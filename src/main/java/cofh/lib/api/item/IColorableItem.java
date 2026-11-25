package cofh.lib.api.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

public interface IColorableItem {

    default int getColor(ItemStack item, int colorIndex) {

        if (colorIndex == 0) {
            var color = item.get(DataComponents.DYED_COLOR);
            return color == null ? 0xFFFFFF : color.rgb();
        }
        return 0xFFFFFF;
    }

}
