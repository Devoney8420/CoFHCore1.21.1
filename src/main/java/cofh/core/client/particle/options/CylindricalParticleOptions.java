package cofh.core.client.particle.options;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.function.Function;

public class CylindricalParticleOptions extends ColorParticleOptions {

    public final float height;

    public CylindricalParticleOptions(ParticleType<? extends CylindricalParticleOptions> type, float size, float duration, float delay, int rgba0, float height) {

        super(type, size, duration, delay, rgba0);
        this.height = height;
    }

    public CylindricalParticleOptions(ParticleType<? extends CylindricalParticleOptions> type, float size, float duration, float delay, float height) {

        this(type, size, duration, delay, 0xFFFFFFFF, height);
    }

    public CylindricalParticleOptions(ParticleType<? extends CylindricalParticleOptions> type, float size, float duration, float height) {

        this(type, size, duration, 0.0F, height);
    }

    public CylindricalParticleOptions(ParticleType<? extends CylindricalParticleOptions> type) {

        this(type, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {

        super.writeToNetwork(buf);
        buf.writeFloat(height);
    }

    @Override
    public String writeToString() {

        return super.writeToString() + ", " + height;
    }

    public static final Function<ParticleType<CylindricalParticleOptions>, MapCodec<CylindricalParticleOptions>> CODEC = (type) -> RecordCodecBuilder.mapCodec(
            (builder) -> builder.group(
                    Codec.FLOAT.fieldOf("size").forGetter((options) -> options.size),
                    Codec.FLOAT.fieldOf("duration").forGetter((options) -> options.duration),
                    Codec.FLOAT.fieldOf("delay").forGetter((options) -> options.delay),
                    Codec.INT.fieldOf("rgba0").forGetter((options) -> options.rgba0),
                    Codec.FLOAT.fieldOf("height").forGetter((options) -> options.height)
            ).apply(builder, (size, duration, delay, rgba, height) -> new CylindricalParticleOptions(type, size, duration, delay, rgba, height))
    );
    public static final Function<ParticleType<CylindricalParticleOptions>, StreamCodec<FriendlyByteBuf, CylindricalParticleOptions>> STREAM_CODEC =
            type -> StreamCodec.ofMember(CylindricalParticleOptions::writeToNetwork,
                    buf -> new CylindricalParticleOptions(type, buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readInt(), buf.readFloat()));

}
