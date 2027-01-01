package com.kushuclient.cosmetics.mixin;

import com.kushuclient.cosmetics.KushuCosmeticsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class PlayerCapeMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void kushu$overrideCape(CallbackInfoReturnable<PlayerSkin> cir) {
        Minecraft mc = Minecraft.getInstance();
        AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
        java.util.UUID selfId = self.getUUID();
        java.util.UUID accountId = mc.getUser() != null ? mc.getUser().getProfileId() : null;
        boolean isMe = (mc.player != null && selfId.equals(mc.player.getUUID()))
            || (accountId != null && selfId.equals(accountId));
        if (!isMe) return;

        Identifier cape = KushuCosmeticsClient.getActiveCape();
        if (cape == null) return;

        PlayerSkin old = cir.getReturnValue();
        ClientAsset.Texture capeAsset = new ClientAsset.ResourceTexture(cape, cape);
        PlayerSkin updated = new PlayerSkin(
            old.body(),
            capeAsset,
            capeAsset,
            old.model(),
            old.secure()
        );
        cir.setReturnValue(updated);
    }
}
