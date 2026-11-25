package cofh.core.client.particle.options;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.function.Function;

public class ColorParticleOptions extends CoFHParticleOptions {

    public final int rgba0;

    public ColorParticleOptions(ParticleType<? extends ColorParticleOptions> type, float size, float duration, float delay, int rgba) {

        super(type, size, duration, delay);
        this.rgba0 = rgba;
    }

    public ColorParticleOptions(ParticleType<? extends ColorParticleOptions> type, float size, float duration, float delay) {

        this(type, size, duration, delay, 0xFFFFFFFF);
    }

    public ColorParticleOptions(ParticleType<? extends ColorParticleOptions> type, float size, float duration) {

        this(type, size, duration, 0.0F);
    }

    public ColorParticleOptions(ParticleType<? extends ColorParticleOptions> type) {

        this(type, 1.0F, 1.0F);
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {

        super.writeToNetwork(buf);
        buf.writeInt(rgba0);
    }

    @Override
    public String writeToString() {

        return super.writeToString() + ", " + String.format("0x%08X", rgba0);
    }

    public static final Function<ParticleType<ColorParticleOptions>, MapCodec<ColorParticleOptions>> CODEC = (type) -> RecordCodecBuilder.mapCodec(
            (builder) -> builder.group(
                    Codec.FLOAT.fieldOf("size").forGetter((options) -> options.size),
                    Codec.FLOAT.fieldOf("duration").forGetter((options) -> options.duration),
                    Codec.FLOAT.fieldOf("delay").forGetter((options) -> options.delay),
                    Codec.INT.fieldOf("rgba0").forGetter((options) -> options.rgba0)
            ).apply(builder, (size, duration, delay, rgba) -> new ColorParticleOptions(type, size, duration, delay, rgba))
    );
    public static final Function<ParticleType<ColorParticleOptions>, StreamCodec<FriendlyByteBuf, ColorParticleOptions>> STREAM_CODEC =
            type -> StreamCodec.ofMember(ColorParticleOptions::writeToNetwork,
                    buf -> new ColorParticleOptions(type, buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readInt()));

}
