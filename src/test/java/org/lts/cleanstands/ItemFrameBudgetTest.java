package org.lts.cleanstands;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ItemFrameBudgetTest {
    @Test
    public void testNearestFramesAreKept() {
        long[] packed = {
                ItemFrameBudgetManager.pack(400.0, 7),
                ItemFrameBudgetManager.pack(1.0, 42),
                ItemFrameBudgetManager.pack(25.0, 3),
                ItemFrameBudgetManager.pack(9.0, 100),
                ItemFrameBudgetManager.pack(10_000.0, 1)
        };
        assertArrayEquals(new int[]{3, 42, 100}, ItemFrameBudgetManager.nearestIds(packed, packed.length, 3));
    }

    @Test
    public void testEqualDistancesBreakTiesByLowerId() {
        long[] packed = {
                ItemFrameBudgetManager.pack(16.0, 9),
                ItemFrameBudgetManager.pack(16.0, 2),
                ItemFrameBudgetManager.pack(16.0, 5)
        };
        assertArrayEquals(new int[]{2, 5}, ItemFrameBudgetManager.nearestIds(packed, packed.length, 2));
    }

    @Test
    public void testOnlyTheFilledPrefixIsConsidered() {
        long[] packed = new long[8];
        packed[0] = ItemFrameBudgetManager.pack(4.0, 11);
        packed[1] = ItemFrameBudgetManager.pack(1.0, 12);
        assertArrayEquals(new int[]{12}, ItemFrameBudgetManager.nearestIds(packed, 2, 1));
    }

    @Test
    public void testLargeFrameCountsStayOrdered() {
        int count = 5000;
        long[] packed = new long[count];
        for (int i = 0; i < count; i++) {
            packed[i] = ItemFrameBudgetManager.pack((count - i) * 0.5, i);
        }
        int[] kept = ItemFrameBudgetManager.nearestIds(packed, count, 128);
        assertEquals(128, kept.length);
        assertEquals(count - 128, kept[0]);
        assertEquals(count - 1, kept[127]);
    }
}
