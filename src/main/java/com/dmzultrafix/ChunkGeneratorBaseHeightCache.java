package com.dmzultrafix;

import java.lang.ref.WeakReference;
import java.util.Arrays;

/**
 * Lock-free thread-local cache for NoiseBasedChunkGenerator base-height lookups.
 * Eliminates duplicate 3D density-function evaluations (e.g. DragonMineZ: Terra's
 * 44 KB offset spline) during DMZ Ultra site surveys (PlaceBuilder, SchoolPlace, etc.).
 */
public final class ChunkGeneratorBaseHeightCache {
    static final int CACHE_SIZE = 4096;
    private static final int MASK = CACHE_SIZE - 1;

    private static final ThreadLocal<SlotTable> LOCAL_CACHE = ThreadLocal.withInitial(SlotTable::new);

    private ChunkGeneratorBaseHeightCache() {
    }

    public static int get(
            Object generator,
            Object randomState,
            int minY,
            int height,
            int x,
            int z,
            int heightmapKind
    ) {
        SlotTable table = LOCAL_CACHE.get();
        if (!table.matches(generator, randomState, minY, height)) {
            return Integer.MIN_VALUE;
        }
        long key = packKey(x, z, heightmapKind);
        int idx = mix(key) & MASK;
        if (table.occupied[idx] && table.keys[idx] == key) {
            return table.values[idx];
        }
        return Integer.MIN_VALUE;
    }

    public static void put(
            Object generator,
            Object randomState,
            int minY,
            int height,
            int x,
            int z,
            int heightmapKind,
            int result
    ) {
        if (result == Integer.MIN_VALUE) {
            return;
        }
        SlotTable table = LOCAL_CACHE.get();
        table.ensureContext(generator, randomState, minY, height);
        long key = packKey(x, z, heightmapKind);
        int idx = mix(key) & MASK;
        table.keys[idx] = key;
        table.values[idx] = result;
        table.occupied[idx] = true;
    }

    public static void clearThreadLocal() {
        LOCAL_CACHE.remove();
    }

    static long packKey(int x, int z, int heightmapKind) {
        // Pack (29 bits x, 29 bits z, 6 bits heightmapKind) cleanly for all world coords +/-268M
        long lx = ((long) x) & 0x1FFFFFFFL;
        long lz = ((long) z) & 0x1FFFFFFFL;
        long lk = ((long) heightmapKind) & 0x3FL;
        return (lx << 35) | (lz << 6) | lk;
    }

    private static int mix(long z) {
        z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        return (int) (z ^ (z >>> 31));
    }

    private static final class SlotTable {
        private WeakReference<Object> generatorRef;
        private WeakReference<Object> randomStateRef;
        private int minY;
        private int height;
        private final long[] keys = new long[CACHE_SIZE];
        private final int[] values = new int[CACHE_SIZE];
        private final boolean[] occupied = new boolean[CACHE_SIZE];

        boolean matches(Object generator, Object randomState, int minY, int height) {
            return generator != null
                    && randomState != null
                    && this.minY == minY
                    && this.height == height
                    && generatorRef != null
                    && randomStateRef != null
                    && generatorRef.get() == generator
                    && randomStateRef.get() == randomState;
        }

        void ensureContext(Object generator, Object randomState, int minY, int height) {
            if (!matches(generator, randomState, minY, height)) {
                this.generatorRef = new WeakReference<>(generator);
                this.randomStateRef = new WeakReference<>(randomState);
                this.minY = minY;
                this.height = height;
                Arrays.fill(this.occupied, false);
            }
        }
    }
}
