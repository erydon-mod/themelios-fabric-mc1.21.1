package com.oliver.erydonthemelios.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Prevents mixed ERYDON-family releases from loading together.
 */
public final class FamilyReleaseCompatibility {
    private static final List<String> FAMILY_MOD_IDS = List.of(
            "erydon",
            "themelios",
            "erydon_themelios",
            "daedalon"
    );

    private FamilyReleaseCompatibility() {
    }

    public static void enforce(String ownerModId) {
        FabricLoader loader = FabricLoader.getInstance();
        ModContainer owner = loader.getModContainer(ownerModId)
                .orElseThrow(() -> new IllegalStateException(
                        "Missing ERYDON-family mod container: " + ownerModId
                ));
        String expectedRelease =
                owner.getMetadata().getVersion().getFriendlyString();
        Map<String, String> installed = new LinkedHashMap<>();
        for (String modId : FAMILY_MOD_IDS) {
            loader.getModContainer(modId).ifPresent(container ->
                    installed.put(
                            modId,
                            container.getMetadata().getVersion().getFriendlyString()
                    )
            );
        }

        List<String> mismatches =
                findVersionMismatches(expectedRelease, installed);
        if (!mismatches.isEmpty()) {
            throw new IllegalStateException(
                    "Incompatible ERYDON-family versions. "
                            + owner.getMetadata().getName() + " "
                            + expectedRelease
                            + " requires every installed ERYDON-family mod to use "
                            + "exactly " + expectedRelease + "; found "
                            + String.join(", ", mismatches)
                            + ". Update ERYDON, ERYDON Themelios and Daedalon together."
            );
        }
    }

    static List<String> findVersionMismatches(
            String expectedRelease,
            Map<String, String> installed
    ) {
        List<String> mismatches = new ArrayList<>();
        installed.forEach((modId, version) -> {
            if (!expectedRelease.equals(version)) {
                mismatches.add(modId + " " + version);
            }
        });
        return List.copyOf(mismatches);
    }
}
