package cofh.core.client.particle.types;

import cofh.core.client.particle.options.BiColorParticleOptions;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class PointToPointParticleType extends ParticleType<BiColorParticleOptions> {

    public PointToPointParticleType(boolean overrideLimit) {

        super(overrideLimit);
    }

    public PointToPointParticleType() {

        this(false);
    }

    @Override
    public MapCodec<BiColorParticleOptions> codec() {

        return BiColorParticleOptions.CODEC.apply(this);
    }

    @Override
    public StreamCodec<FriendlyByteBuf, BiColorParticleOptions> streamCodec() {
        return BiColorParticleOptions.STREAM_CODEC.apply(this);
    }

}
