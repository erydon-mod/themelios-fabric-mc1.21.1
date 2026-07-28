package com.oliver.erydonthemelios.client.texturealias;

import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourceType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CollectionResourcePackCompatibilityTest {
    private static final String CURRENT_MARKER =
            "{\"schema\":1,\"family_asset_generation\":2,\"release\":\"1.5.13\",\"resolution\":64}";

    @Test
    void marksKnownOfficialOnePointFiveTwelvePackTooOld() {
        assertTrue(CollectionResourcePackCompatibility.shouldMarkTooOld(
                "file/ERYDON-Collection-64x-v1.5.12.zip",
                "ERYDON Collection 64x v1.5.12"
        ));
    }

    @Test
    void acceptsCurrentOnePointFiveThirteenPackProfile() {
        assertFalse(CollectionResourcePackCompatibility.shouldMarkTooOld(
                "file/ERYDON-Collection-32x-v1.5.13.zip",
                "ERYDON Collection 32x v1.5.13"
        ));
    }

    @Test
    void disablesKnownOfficialPackWithoutGenerationMarker() {
        TextureAliasTestSupport.FakePack oldPack =
                new TextureAliasTestSupport.FakePack("old-collection");
        ResourcePack disabled = CollectionResourcePackCompatibility.disableIfLegacy(
                "file/ERYDON-Collection-64x-v1.5.12.zip",
                "ERYDON Collection 64x v1.5.12",
                oldPack
        );

        assertNotSame(oldPack, disabled);
        assertTrue(disabled.getNamespaces(ResourceType.CLIENT_RESOURCES).isEmpty());
        disabled.close();
    }

    @Test
    void acceptsGenerationTwoMarkerAndLeavesPhysicalOverridesAlone() {
        TextureAliasTestSupport.FakePack currentPack =
                new TextureAliasTestSupport.FakePack("current-collection");
        currentPack.put(
                CollectionResourcePackCompatibility.COLLECTION_MARKER_ID,
                CURRENT_MARKER
        );
        assertSame(currentPack, CollectionResourcePackCompatibility.disableIfLegacy(
                "file/ERYDON-Collection-64x-v1.5.13.zip",
                "ERYDON Collection 64x v1.5.13",
                currentPack
        ));

        TextureAliasTestSupport.FakePack physicalOverride =
                new TextureAliasTestSupport.FakePack("physical-override");
        assertSame(physicalOverride, CollectionResourcePackCompatibility.disableIfLegacy(
                "file/my-erydon-block-fix.zip",
                "One ERYDON block override",
                physicalOverride
        ));
    }
}
