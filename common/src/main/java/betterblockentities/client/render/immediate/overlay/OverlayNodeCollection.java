package betterblockentities.client.render.immediate.overlay;

/* minecraft */
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;

/* mojang */
import com.mojang.blaze3d.vertex.PoseStack;

/* java/misc */
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class OverlayNodeCollection {
    private static final Map<OverlayDrawPhase, List<OverlaySubmit<?>>> submits = new EnumMap<>(OverlayDrawPhase.class);

    static {
        for (OverlayDrawPhase phase : OverlayDrawPhase.values()) {
            submits.put(phase, new ArrayList<>());
        }
    }

    public static <S> void submitCrumblingOverlay(PoseStack poseStack, Model<? super S> model, S state, int light, int overlayCoords, int tint, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay, OverlayDrawPhase phase) {
        OverlaySubmit<?> overlaySubmit = new OverlaySubmit<>(poseStack.last().copy(), model, state, light, overlayCoords, tint, crumblingOverlay);
        submits.get(phase).add(overlaySubmit);
    }

    public static List<OverlaySubmit<?>> getSubmits(OverlayDrawPhase phase) {
        return submits.get(phase);
    }

    public static void clearSubmits(OverlayDrawPhase phase) {
        submits.get(phase).clear();
    }

    public record OverlaySubmit<S>(
            PoseStack.Pose poseStack,
            Model<? super S> model,
            S state,
            int lightCoords,
            int overlayCoords,
            int tintedColor,
            ModelFeatureRenderer.CrumblingOverlay crumblingOverlay
    ) { }
}
