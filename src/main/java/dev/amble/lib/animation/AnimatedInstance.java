package dev.amble.lib.animation;

import dev.amble.lib.client.bedrock.BedrockAnimationReference;
import net.minecraft.entity.AnimationState;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public interface AnimatedInstance extends BedrockModelProvider, EffectProvider {
	UUID getUuid();
	int getAge();
	AnimationState getAnimationState();

	default void playAnimation(BedrockAnimationReference animation) {
		if (this.getWorld() != null && this.getWorld().isClient()) {
			this.getAnimationState().start(this.getAge());
			AnimationTracker.playLocal(this, animation);
			return;
		}

		AnimationTracker.getInstance().add(this.getUuid(), animation);
	}

	default void stopAnimation() {
		if (this.getWorld() != null && this.getWorld().isClient()) {
			AnimationTracker.getInstance(this.getWorld()).removeLocal(this);
			return;
		}

		AnimationTracker.getInstance().remove(this);
	}

	@Nullable
	default BedrockAnimationReference getCurrentAnimation() {
		return AnimationTracker.getInstance(this.getWorld()).get(this);
	}

	default boolean isAnimationDirty() {
		return AnimationTracker.getInstance(this.getWorld()).isDirty(this);
	}

	default long getAnimationElapsedTicks() {
		return AnimationTracker.getInstance(this.getWorld()).getElapsedTicks(this);
	}
}
