package cofh.core.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Credit to jozufozu and Flywheel for this mixin <3
 * <p>
 * Created by covers1624 on 1/1/22.
 */
@Mixin (LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Inject (
            method = "renderLevel",
            at = @At (
                    value = "INVOKE",
                    ordinal = 1,
                    target = "Lnet/minecraft/client/renderer/PostChain;process(F)V"
            )
    )
    private void disableTransparencyShaderDepth(CallbackInfo ci) {

        GlStateManager._depthMask(false);
    }

}
