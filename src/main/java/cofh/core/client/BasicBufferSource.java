package cofh.core.client;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

public class BasicBufferSource implements MultiBufferSource {

    private final MultiBufferSource.BufferSource buffers;
    protected final int size;

    public BasicBufferSource(int size) {

        this.buffers = MultiBufferSource.immediate(new ByteBufferBuilder(size));
        this.size = size;
    }

    @Override
    public VertexConsumer getBuffer(RenderType type) {

        return buffers.getBuffer(type);
    }

    public void endBatch() {

        buffers.endBatch();
    }

    public int getSize() {

        return size;
    }

}
