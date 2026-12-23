package betterblockentities.client.render.immediate.overlay;

/* minecraft */
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.ModelBakery;

/* mojang */
import com.mojang.blaze3d.vertex.ByteBufferBuilder;

/* java/misc */
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;

public final class OverlayRenderer {
    private OverlayRenderer() { }

    /** banner breaking overlays, drawn after translucent terrain so fancy patterns don't cover them */
    private static final MultiBufferSource.BufferSource AFTER_TRANSLUCENT_TERRAIN = createBufferSource();

    public static MultiBufferSource.BufferSource afterTranslucentTerrain() {
        return AFTER_TRANSLUCENT_TERRAIN;
    }

    /* one buffer per breaking texture. with a shared one, breaking two banners at once could draw the first one's overlay too early */
    private static MultiBufferSource.BufferSource createBufferSource() {
        Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder> buffers = new Object2ObjectLinkedOpenHashMap<>();
        for (RenderType renderType : ModelBakery.DESTROY_TYPES) {
            buffers.put(renderType, new ByteBufferBuilder(renderType.bufferSize()));
        }
        return MultiBufferSource.immediateWithBuffers(buffers, new ByteBufferBuilder(RenderType.SMALL_BUFFER_SIZE));
    }
}
