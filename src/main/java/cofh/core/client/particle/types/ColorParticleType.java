package cofh.core.client.particle.types;

import cofh.core.client.particle.options.ColorParticleOptions;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class ColorParticleType extends ParticleType<ColorParticleOptions> {

    public ColorParticleType(boolean overrideLimit) {

        super(overrideLimit);
    }

    public ColorParticleType() {

        this(false);
    }

    @Override
    public MapCodec<ColorParticleOptions> codec() {

        return ColorParticleOptions.CODEC.apply(this);
    }

    @Override
    public StreamCodec<FriendlyByteBuf, ColorParticleOptions> streamCodec() {
        return ColorParticleOptions.STREAM_CODEC.apply(this);
    }

}
