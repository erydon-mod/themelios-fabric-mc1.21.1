package com.oliver.erydonthemelios.client.texturealias;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resource.InputSupplier;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourcePackInfo;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Marks official pre-generation-2 ERYDON Collection packs as older releases while
 * leaving small third-party physical override packs alone.
 */
public final class CollectionResourcePackCompatibility {
    public static final Identifier COLLECTION_MARKER_ID =
            Identifier.of("erydon", "erydon_collection_pack.json");

    private static final Logger LOGGER =
            LoggerFactory.getLogger("ERYDON/ResourcePackCompatibility");
    private static final int CURRENT_FAMILY_ASSET_GENERATION = 2;

    private CollectionResourcePackCompatibility() {
    }

    public static boolean shouldMarkTooOld(String profileId, String description) {
        return looksLikeOfficialCollectionPack(profileId, description)
                && !declaresCurrentRelease(profileId, description);
    }

    public static ResourcePack disableIfLegacy(
            String profileId,
            String description,
            ResourcePack pack
    ) {
        if (!looksLikeOfficialCollectionPack(profileId, description)) {
            return pack;
        }

        try {
            if (hasCurrentMarker(pack)) {
                return pack;
            }
        } catch (IOException | RuntimeException exception) {
            LOGGER.warn("Could not read the ERYDON Collection compatibility marker from '{}'.",
                    profileId, exception);
        }

        LOGGER.warn("Ignoring assets from incompatible older ERYDON Collection pack '{}'.",
                profileId);
        return new DisabledLegacyCollectionPack(pack);
    }

    static boolean looksLikeOfficialCollectionPack(String profileId, String description) {
        String signal = (profileId + " " + description).toLowerCase(Locale.ROOT);
        if (!signal.contains("erydon")) {
            return false;
        }

        String compact = signal.replaceAll("[^a-z0-9]+", "");
        return signal.contains("erydon collection 32x")
                || signal.contains("erydon collection 64x")
                || signal.contains("erydon family") && (
                signal.contains("16x lite") || signal.contains("64x pbr"))
                || compact.contains("erydoncollection32x")
                || compact.contains("erydoncollection64x")
                || compact.contains("erydonrp16xlite")
                || compact.contains("erydonrp64xpbr");
    }

    private static boolean declaresCurrentRelease(String profileId, String description) {
        String signal = (profileId + " " + description).toLowerCase(Locale.ROOT);
        return signal.contains("v1.5.13")
                || signal.contains(" 1.5.13")
                || signal.contains("v1.6.")
                || signal.contains(" 1.6.");
    }

    private static boolean hasCurrentMarker(ResourcePack pack) throws IOException {
        InputSupplier<InputStream> supplier =
                pack.open(ResourceType.CLIENT_RESOURCES, COLLECTION_MARKER_ID);
        if (supplier == null) {
            return false;
        }

        try (InputStream input = supplier.get();
             InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            JsonObject marker = JsonParser.parseReader(reader).getAsJsonObject();
            return marker.has("schema")
                    && marker.get("schema").getAsInt() == 1
                    && marker.has("family_asset_generation")
                    && marker.get("family_asset_generation").getAsInt()
                    >= CURRENT_FAMILY_ASSET_GENERATION;
        }
    }

    private static final class DisabledLegacyCollectionPack implements ResourcePack {
        private final ResourcePack delegate;

        private DisabledLegacyCollectionPack(ResourcePack delegate) {
            this.delegate = delegate;
        }

        @Override
        public InputSupplier<InputStream> openRoot(String... segments) {
            return delegate.openRoot(segments);
        }

        @Override
        public InputSupplier<InputStream> open(ResourceType type, Identifier id) {
            return null;
        }

        @Override
        public void findResources(
                ResourceType type,
                String namespace,
                String prefix,
                ResultConsumer consumer
        ) {
        }

        @Override
        public java.util.Set<String> getNamespaces(ResourceType type) {
            return java.util.Set.of();
        }

        @Override
        public <T> T parseMetadata(
                net.minecraft.resource.metadata.ResourceMetadataReader<T> metaReader
        ) throws IOException {
            return delegate.parseMetadata(metaReader);
        }

        @Override
        public ResourcePackInfo getInfo() {
            return delegate.getInfo();
        }

        @Override
        public void close() {
            delegate.close();
        }
    }
}
