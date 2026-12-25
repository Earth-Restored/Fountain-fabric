package micheal65536.fountain.fabric.generator.blocks.mixins;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import micheal65536.fountain.fabric.generator.blocks.EarthConstraintBlock;

@Mixin(LivingEntity.class)
public class LivingEntitySightMixin {
	@Inject(method = "canSee(Lnet/minecraft/entity/Entity;)Z", at = @At("HEAD"))
	private void onCanSeeHead(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		EarthConstraintBlock.IGNORE_FOR_SIGHT.set(true);
	}

	@Inject(method = "canSee(Lnet/minecraft/entity/Entity;)Z", at = @At("RETURN"))
	private void onCanSeeReturn(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		EarthConstraintBlock.IGNORE_FOR_SIGHT.set(false);
	}
}
