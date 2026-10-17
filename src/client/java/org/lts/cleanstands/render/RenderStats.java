package org.lts.cleanstands.render;

import java.util.Arrays;

public final class RenderStats {
    private static final long WINDOW_NANOS = 500_000_000L;

    public static int frame;

    public static int framesDrawn;
    public static int framesOccluded;
    public static int standsDrawn;
    public static int standsOccluded;
    public static int standsNameOnly;
    public static int signsDrawn;
    public static int signsOffscreen;
    public static long quadsChecked;
    public static long quadsCulled;
    public static long textReused;
    public static long textBuilt;
    public static long itemReused;
    public static long itemBuilt;

    private static final long[] SUM = new long[Counter.values().length];
    private static int framesInWindow;
    private static long windowStart = System.nanoTime();
    private static volatile Snapshot latest = Snapshot.EMPTY;

    private RenderStats() {
    }

    public static void beginFrame() {
        if (frame != 0) {
            accumulate();
        }
        frame++;
        framesDrawn = 0;
        framesOccluded = 0;
        standsDrawn = 0;
        standsOccluded = 0;
        standsNameOnly = 0;
        signsDrawn = 0;
        signsOffscreen = 0;
        quadsChecked = 0;
        quadsCulled = 0;
        textReused = 0;
        textBuilt = 0;
        itemReused = 0;
        itemBuilt = 0;
    }

    private static void accumulate() {
        SUM[Counter.FRAMES_DRAWN.ordinal()] += framesDrawn;
        SUM[Counter.FRAMES_OCCLUDED.ordinal()] += framesOccluded;
        SUM[Counter.STANDS_DRAWN.ordinal()] += standsDrawn;
        SUM[Counter.STANDS_OCCLUDED.ordinal()] += standsOccluded;
        SUM[Counter.STANDS_NAME_ONLY.ordinal()] += standsNameOnly;
        SUM[Counter.SIGNS_DRAWN.ordinal()] += signsDrawn;
        SUM[Counter.SIGNS_OFFSCREEN.ordinal()] += signsOffscreen;
        SUM[Counter.QUADS_CHECKED.ordinal()] += quadsChecked;
        SUM[Counter.QUADS_CULLED.ordinal()] += quadsCulled;
        SUM[Counter.TEXT_REUSED.ordinal()] += textReused;
        SUM[Counter.TEXT_BUILT.ordinal()] += textBuilt;
        SUM[Counter.ITEM_REUSED.ordinal()] += itemReused;
        SUM[Counter.ITEM_BUILT.ordinal()] += itemBuilt;
        framesInWindow++;
        long now = System.nanoTime();
        if (now - windowStart >= WINDOW_NANOS) {
            latest = Snapshot.average(SUM, framesInWindow);
            Arrays.fill(SUM, 0L);
            framesInWindow = 0;
            windowStart = now;
        }
    }

    public static Snapshot latest() {
        return latest;
    }

    private enum Counter {
        FRAMES_DRAWN, FRAMES_OCCLUDED, STANDS_DRAWN, STANDS_OCCLUDED, STANDS_NAME_ONLY, SIGNS_DRAWN, SIGNS_OFFSCREEN,
        QUADS_CHECKED, QUADS_CULLED, TEXT_REUSED, TEXT_BUILT, ITEM_REUSED, ITEM_BUILT
    }

    public record Snapshot(int framesDrawn, int framesOccluded, int standsDrawn, int standsOccluded, int standsNameOnly,
                           int signsDrawn, int signsOffscreen, long quadsChecked, long quadsCulled,
                           long textReused, long textBuilt, long itemReused, long itemBuilt, boolean live) {
        public static final Snapshot EMPTY = new Snapshot(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false);

        static Snapshot average(long[] sum, int frames) {
            if (frames <= 0) {
                return EMPTY;
            }
            return new Snapshot(
                    avg(sum, Counter.FRAMES_DRAWN, frames), avg(sum, Counter.FRAMES_OCCLUDED, frames),
                    avg(sum, Counter.STANDS_DRAWN, frames), avg(sum, Counter.STANDS_OCCLUDED, frames),
                    avg(sum, Counter.STANDS_NAME_ONLY, frames),
                    avg(sum, Counter.SIGNS_DRAWN, frames), avg(sum, Counter.SIGNS_OFFSCREEN, frames),
                    avg(sum, Counter.QUADS_CHECKED, frames), avg(sum, Counter.QUADS_CULLED, frames),
                    avg(sum, Counter.TEXT_REUSED, frames), avg(sum, Counter.TEXT_BUILT, frames),
                    avg(sum, Counter.ITEM_REUSED, frames), avg(sum, Counter.ITEM_BUILT, frames), true);
        }

        private static int avg(long[] sum, Counter counter, int frames) {
            return (int) Math.round(sum[counter.ordinal()] / (double) frames);
        }

        public int percent(long part, long whole) {
            return whole <= 0 ? 0 : (int) Math.round(part * 100.0 / whole);
        }
    }
}
