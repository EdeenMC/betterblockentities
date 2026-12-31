package betterblockentities.client.chunk.section;

/* minecraft */
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Util;

/* java/misc */
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class SectionRebuildCallbacks {
    private SectionRebuildCallbacks() {}

    private record Callback(Runnable runnable, long requestTime) {}

    private static final ConcurrentHashMap<Long, ConcurrentLinkedQueue<Callback>> waiting = new ConcurrentHashMap<>();

    public static long keyFromBlockPos(BlockPos pos) {
        int sectionX = pos.getX() >> 4;
        int sectionY = pos.getY() >> 4;
        int sectionZ = pos.getZ() >> 4;
        return keyFromSectionPos(sectionX, sectionY, sectionZ);
    }

    public static long keyFromSectionPos(int sectionX, int sectionY, int sectionZ) {
        return (((long) sectionX & 0x3FFFFF) << 42)
                | (((long) sectionY & 0xFFFFF)  << 22)
                |  ((long) sectionZ & 0x3FFFFF);
    }

    public static void await(BlockPos pos, Runnable runnable) {
        long key = keyFromBlockPos(pos);
        waiting.computeIfAbsent(key, k -> new ConcurrentLinkedQueue<>()).add(new Callback(runnable, Util.getNanos()));
    }

    public static void remove(BlockPos pos) {
        long key = keyFromBlockPos(pos);
        waiting.remove(key);
    }

    public static void clear() {
        waiting.clear();
    }

    public static boolean isEmpty() {
        return waiting.isEmpty();
    }

    /** Runs the fence callbacks waiting on this section key that were added before this build started */
    public static void fireIfWaiting(long key, long buildTime) {
        ConcurrentLinkedQueue<Callback> queue = waiting.get(key);
        if (queue == null) return;

        /* builds that started before the request might not have the block in them yet, keep waiting for a newer one */
        ArrayList<Runnable> work = new ArrayList<>();
        for (Iterator<Callback> it = queue.iterator(); it.hasNext();) {
            Callback callback = it.next();
            if (callback.requestTime() <= buildTime) {
                work.add(callback.runnable());
                it.remove();
            }
        }

        if (queue.isEmpty()) waiting.remove(key);
        if (work.isEmpty()) return;

        /* fail-safe, sub-schedule to main thread */
        Minecraft.getInstance().execute(() -> {
            for (Runnable runnable : work) {
                try {
                    runnable.run();
                } catch (Throwable t) {
                    // TODO: log properly
                    t.printStackTrace();
                }
            }
        });
    }
}
