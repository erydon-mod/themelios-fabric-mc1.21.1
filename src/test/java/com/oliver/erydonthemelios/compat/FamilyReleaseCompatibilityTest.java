package com.oliver.erydonthemelios.compat;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FamilyReleaseCompatibilityTest {
    @Test
    void matchingFamilyVersionsAreAccepted() {
        assertTrue(FamilyReleaseCompatibility.findVersionMismatches(
                "1.6.0",
                Map.of(
                        "erydon", "1.6.0",
                        "themelios", "1.6.0",
                        "daedalon", "1.6.0"
                )
        ).isEmpty());
    }

    @Test
    void oldFamilyVersionsAreRejected() {
        assertEquals(
                java.util.List.of("erydon 1.5.13"),
                FamilyReleaseCompatibility.findVersionMismatches(
                        "1.6.0",
                        Map.of(
                                "erydon", "1.5.13",
                                "themelios", "1.6.0"
                        )
                )
        );
    }
}
