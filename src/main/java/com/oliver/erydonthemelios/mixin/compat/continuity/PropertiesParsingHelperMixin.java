package com.oliver.erydonthemelios.mixin.compat.continuity;

import com.oliver.erydonthemelios.ErydonThemelios;
import com.oliver.erydonthemelios.migration.ThemeliosIdMigration;
import me.pepperbell.continuity.client.properties.PropertiesParsingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.function.Predicate;

@Mixin(value = PropertiesParsingHelper.class, remap = false)
public abstract class PropertiesParsingHelperMixin {
    @Unique
    private static final String THEMELIOS_ERYDON_NAMESPACE = "erydon:";

    @Inject(method = "parseBlockStates", at = @At("HEAD"), cancellable = true, remap = false)
    private static void themelios$rewriteErydonMatchBlocks(Properties properties, String key, Identifier fileId, String packName, CallbackInfoReturnable<Predicate<BlockState>> cir) {
        if (!themelios$shouldRewrite(key)) {
            return;
        }

        String value = properties.getProperty(key);
        if (value == null || !value.contains(THEMELIOS_ERYDON_NAMESPACE)) {
            return;
        }

        RewriteResult result = themelios$rewriteBlockList(value);
        if (!result.changed()) {
            return;
        }

        if (result.tokens().isEmpty()) {
            cir.setReturnValue(state -> false);
            return;
        }

        properties.setProperty(key, String.join(" ", result.tokens()));
    }

    @Unique
    private static boolean themelios$shouldRewrite(String key) {
        if (!"matchBlocks".equals(key) && !"connectBlocks".equals(key)) {
            return false;
        }

        return !FabricLoader.getInstance().isModLoaded("erydon");
    }

    @Unique
    private static RewriteResult themelios$rewriteBlockList(String value) {
        String[] rawTokens = value.trim().split("\\s+");
        List<String> rewrittenTokens = new ArrayList<>(rawTokens.length);
        boolean changed = false;

        for (String token : rawTokens) {
            if (token.isBlank()) {
                continue;
            }

            String rewritten = themelios$rewriteBlockToken(token);
            if (rewritten == null) {
                changed = true;
                continue;
            }

            if (!rewritten.equals(token)) {
                changed = true;
            }
            rewrittenTokens.add(rewritten);
        }

        return new RewriteResult(rewrittenTokens, changed);
    }

    @Unique
    private static String themelios$rewriteBlockToken(String token) {
        if (!token.startsWith(THEMELIOS_ERYDON_NAMESPACE)) {
            return token;
        }

        int propertyStart = token.indexOf(':', THEMELIOS_ERYDON_NAMESPACE.length());
        String path = propertyStart >= 0 ? token.substring(THEMELIOS_ERYDON_NAMESPACE.length(), propertyStart) : token.substring(THEMELIOS_ERYDON_NAMESPACE.length());
        String propertySuffix = propertyStart >= 0 ? token.substring(propertyStart) : "";

        if (path.isBlank()) {
            return token;
        }

        String canonicalPath = ThemeliosIdMigration.canonicalPath(path);
        Identifier themeliosId = Identifier.of(ErydonThemelios.MOD_ID, canonicalPath);
        if (!Registries.BLOCK.containsId(themeliosId)) {
            return null;
        }

        return themeliosId + propertySuffix;
    }

    @Unique
    private record RewriteResult(List<String> tokens, boolean changed) {
    }
}
