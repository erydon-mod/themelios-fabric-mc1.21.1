package com.oliver.erydonthemelios.mixin.client.texturealias;

import com.oliver.erydonthemelios.client.texturealias.FamilyTextureAliasCoordinator;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourcePackProfile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ResourcePackProfile.class, priority = 900)
abstract class ResourcePackProfileMixin {
    @Inject(method = "createResourcePack", at = @At("RETURN"), cancellable = true)
    private void themelios$wrapExactTextureAliasPack(
            CallbackInfoReturnable<ResourcePack> info
    ) {
        ResourcePack pack = info.getReturnValue();
        ResourcePack wrapped =
                FamilyTextureAliasCoordinator.wrapFamilyNamespaces(pack);
        if (wrapped != pack) {
            info.setReturnValue(wrapped);
        }
    }
}
