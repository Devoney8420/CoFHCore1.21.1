package cofh.core.client.particle.types;

import cofh.core.client.particle.options.CylindricalParticleOptions;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class CylindricalParticleType extends ParticleType<CylindricalParticleOptions> {

    public CylindricalParticleType(boolean overrideLimit) {

        super(overrideLimit);
    }

    public CylindricalParticleType() {

        this(true);
    }

    @Override
    public MapCodec<CylindricalParticleOptions> codec() {

        return CylindricalParticleOptions.CODEC.apply(this);
    }

    @Override
    public StreamCodec<FriendlyByteBuf, CylindricalParticleOptions> streamCodec() {
        return CylindricalParticleOptions.STREAM_CODEC.apply(this);
    }

}
