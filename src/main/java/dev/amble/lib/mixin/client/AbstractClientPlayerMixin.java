package dev.amble.lib.mixin.client;

import dev.amble.lib.skin.SkinData;
import dev.amble.lib.skin.SkinTracker;
import dev.amble.lib.skin.client.SkinGrabber;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class AbstractClientPlayerMixin {
	@Unique @Nullable private SkinData lastSkin = null;

	@Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
	private void amblekit$getSkinTextures(CallbackInfoReturnable<SkinTextures> cir) {
		AbstractClientPlayerEntity player = (AbstractClientPlayerEntity) (Object) this;

		SkinData data = SkinTracker.getInstance().get(player.getUuid());
		if (data == null) return;

		SkinTextures original = cir.getReturnValue();
		Identifier id = data.get();

		if (id == null) {
			id = original.texture();
		} else if (SkinGrabber.isMissingTexture(id) && lastSkin != null) {
			id = lastSkin.get();
		} else {
			lastSkin = data;
		}

		cir.setReturnValue(new SkinTextures(
				id,
				original.textureUrl(),
				original.capeTexture(),
				original.elytraTexture(),
				data.slim() ? SkinTextures.Model.SLIM : SkinTextures.Model.WIDE,
				original.secure()));
	}
}