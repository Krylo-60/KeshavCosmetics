package com.kushuclient.cosmetics.mixin;

import com.kushuclient.cosmetics.KushuCosmeticsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class PlayerCapeMixin {
    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void kushu$overrideCape(CallbackInfoReturnable<SkinTextures> cir) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        if (!self.getUuid().equals(mc.player.getUuid())) return;

        Identifier cape = KushuCosmeticsClient.getActiveCape();
        if (cape == null) return;

        SkinTextures old = cir.getReturnValue();
        SkinTextures updated = new SkinTextures(
            old.texture(),
            old.textureUrl(),
            cape,
            cape,
            old.model(),
            old.secure()
        );
        cir.setReturnValue(updated);
    }
}
