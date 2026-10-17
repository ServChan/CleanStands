package org.lts.cleanstands.render;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RenderHelpersTest {
    @Test
    public void testSectionSpanLimit() {
        assertTrue(SectionVisibility.spansFewSections(4, 4));
        assertTrue(SectionVisibility.spansFewSections(-1, 1));
        assertFalse(SectionVisibility.spansFewSections(0, SectionVisibility.MAX_SECTIONS_PER_AXIS));
        assertFalse(SectionVisibility.spansFewSections(2, 1));
    }

    @Test
    public void testItemModelCacheRefreshWindow() {
        assertTrue(ItemModelCache.isFresh(1_000L, 1_000L));
        assertTrue(ItemModelCache.isFresh(1_000L, 1_000L + ItemModelCache.REFRESH_MILLIS - 1));
        assertFalse(ItemModelCache.isFresh(1_000L, 1_000L + ItemModelCache.REFRESH_MILLIS));
        assertFalse(ItemModelCache.isFresh(5_000L, 1_000L), "a clock jump backwards forces a rebuild");
    }

    @Test
    public void testStatsPercent() {
        RenderStats.Snapshot stats = RenderStats.Snapshot.EMPTY;
        assertEquals(0, stats.percent(5, 0));
        assertEquals(50, stats.percent(5, 10));
        assertEquals(33, stats.percent(1, 3));
    }
}
