package betterblockentities.client.chunk.util;

/* local */
import betterblockentities.client.chunk.pipeline.BBEEmitter;

/* minecraft */
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

/* sodium */
import net.caffeinemc.mods.sodium.client.model.light.data.QuadLightData;
import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;

/* local */
import org.joml.Vector3f;
import java.util.Arrays;

public class QuadLighter {
    private static final float MINECRAFT_LIGHT_POWER = 0.6F;
    private static final float MINECRAFT_AMBIENT_LIGHT = 0.4F;

    private static final Vector3f Light0_Direction = new Vector3f(0.2F, 1.0F, -0.7F).normalize();
    private static final Vector3f Light1_Direction = new Vector3f(-0.2F, 1.0F, 0.7F).normalize();

    /** same as Light1_Direction, but it comes from below in the nether, see {@link com.mojang.blaze3d.platform.Lighting#updateLevel} */
    private static final Vector3f Nether_Light1_Direction = new Vector3f(-0.2F, -1.0F, 0.7F).normalize();

    private LevelSlice slice;
    private boolean shaderPackInUse;

    public void prepare(LevelSlice slice) {
        this.slice = slice;
        this.shaderPackInUse = IrisCompat.isShaderPackInUse();
    }

    /**
     * Mirrors vanillas entity lighting behavior from {@code entity.vsh} and {@code light.glsl}:
     *
     * vertexColor = minecraft_mix_light(Light0_Direction, Light1_Direction, Normal, Color);
     *
     * minecraft_mix_light_separate(vec2 light, vec4 color) ->
     *      lightAccum = min(1.0, (max(dot(light0, normal), 0.0) + max(dot(light1, normal), 0.0)) * 0.6 + 0.4);
     *
     */
    private float computeDirectionalLight(MutableQuadViewImpl quad) {
        CardinalLighting lighting = this.slice.cardinalLighting();

        /*
         * shader packs do their own lighting on block entities, so we skip ours when one is in use.
         * the second check is for when iris is reloading shaders, as it says no pack is in use until that's done.
         * most shaders turn off directional lighting, which iris does by making every face return the same shade as the top(1.0)
         */
        if (this.shaderPackInUse || lighting.byFace(Direction.WEST) != lighting.west()) return 1.0F;

        Vector3f normal = quad.faceNormal();

        Vector3f light1Direction = lighting == CardinalLighting.NETHER ? Nether_Light1_Direction : Light1_Direction;

        float light0 = Math.max(0.0F, Light0_Direction.dot(normal));
        float light1 = Math.max(0.0F, light1Direction.dot(normal));

        return Math.min(1.0F, (light0 + light1) * MINECRAFT_LIGHT_POWER + MINECRAFT_AMBIENT_LIGHT);
    }

    /**
     * Mirrors {@link net.minecraft.client.renderer.blockentity.BrightnessCombiner},
     * both halves of a double chest use the brightest light of the two
     */
    private int getLightCoords(BlockPos pos, BlockState state) {
        int light = LightCoordsUtil.getLightCoords(LightCoordsUtil.BrightnessGetter.DEFAULT, this.slice, state, pos);

        if (!state.hasProperty(ChestBlock.TYPE) || state.getValue(ChestBlock.TYPE) == ChestType.SINGLE) return light;

        BlockPos otherPos = ChestBlock.getConnectedBlockPos(pos, state);
        BlockState otherState = this.slice.getBlockState(otherPos);

        if (!otherState.is(state.getBlock()) ||
                otherState.getValue(ChestBlock.TYPE) != state.getValue(ChestBlock.TYPE).getOpposite() ||
                otherState.getValue(ChestBlock.FACING) != state.getValue(ChestBlock.FACING)) {
            return light;
        }

        return LightCoordsUtil.max(light, LightCoordsUtil.getLightCoords(this.slice, otherPos));
    }

    public void shadeEntityQuad(BlockPos pos, BlockState state, boolean emissive, MutableQuadViewImpl quad, QuadLightData out) {
        int light = emissive
                ? LightCoordsUtil.FULL_BRIGHT
                : this.getLightCoords(pos, state);

        float brightness = emissive ? 1.0F : computeDirectionalLight(quad);

        //write brightness/ao
        Arrays.fill(out.br, brightness);

        //apply per vertex lightmap (its uniform in this case)
        for (int v = 0; v < BBEEmitter.QUAD_VERTICES; ++v) {
            quad.setLight(v, light);
        }
    }
}
