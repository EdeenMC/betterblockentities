package betterblockentities.client.chunk.util;

/* local */
import betterblockentities.platform.GlobalScope;

/* iris */
import net.irisshaders.iris.api.v0.IrisApi;

public class IrisCompat {
    private static final boolean IRIS_LOADED = GlobalScope.platformAccess.isModLoaded("iris");

    /** see {@link IrisApi#isShaderPackInUse()}, false when iris is not installed */
    public static boolean isShaderPackInUse() {
        return IRIS_LOADED && IrisApi.getInstance().isShaderPackInUse();
    }
}
