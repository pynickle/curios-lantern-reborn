package com.euphony.curioslantern.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SizeTierResolverTest {

    @Test
    void largeTagTakesPrecedenceOverMediumStandardAndFallback() {
        assertEquals(Optional.of(SizeTier.LARGE), SizeTierResolver.resolve(true, true, true, true));
        assertEquals(Optional.of(SizeTier.LARGE), SizeTierResolver.resolve(true, false, false, false));
    }

    @Test
    void mediumTagTakesPrecedenceOverStandardAndFallback() {
        assertEquals(Optional.of(SizeTier.MEDIUM), SizeTierResolver.resolve(false, true, true, true));
        assertEquals(Optional.of(SizeTier.MEDIUM), SizeTierResolver.resolve(false, true, false, false));
    }

    @Test
    void standardTagResolvesToStandard() {
        assertEquals(Optional.of(SizeTier.STANDARD), SizeTierResolver.resolve(false, false, true, false));
        assertEquals(Optional.of(SizeTier.STANDARD), SizeTierResolver.resolve(false, false, true, true));
    }

    @Test
    void untaggedLanternBlockFallsBackToStandard() {
        assertEquals(Optional.of(SizeTier.STANDARD), SizeTierResolver.resolve(false, false, false, true));
    }

    @Test
    void nonLanternItemWithoutMatchingTagsResolvesEmpty() {
        assertTrue(SizeTierResolver.resolve(false, false, false, false).isEmpty());
    }
}
