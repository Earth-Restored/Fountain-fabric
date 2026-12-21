package micheal65536.fountain.fabric.content.entities.mixins;

import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.registry.Registries;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import micheal65536.fountain.fabric.content.entities.FlowerCowEntity;
import micheal65536.fountain.fabric.content.entities.FurnaceGolemEntity;
import micheal65536.fountain.fabric.content.entities.MuddyPigEntity;
import micheal65536.fountain.fabric.content.entities.WoolyCowEntity;

// Purely client-side floating identification tag for Earth mobs when editing buildplates in Java.
// Never mutates server-side CustomName NBT so MCE Bedrock clients and saved worlds remain clean.
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity> {
	@Shadow
	@Final
	protected EntityRenderDispatcher dispatcher;

	@Unique
	private static boolean fountain$isEarthMob(Entity entity) {
		Identifier id = Registries.ENTITY_TYPE.getId(entity.getType());
		return "genoa".equals(id.getNamespace()) || ("fountain".equals(id.getNamespace()) && "persona_mob".equals(id.getPath()));
	}

	@Inject(method = "hasLabel(Lnet/minecraft/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
	private void fountain$showEarthMobLabel(T entity, CallbackInfoReturnable<Boolean> cir) {
		if (fountain$isEarthMob(entity) && !entity.isInvisible() && this.dispatcher.getSquaredDistanceToCamera(entity) < 24.0 * 24.0) {
			cir.setReturnValue(true);
		}
	}

	@ModifyVariable(
			method = "renderLabelIfPresent(Lnet/minecraft/entity/Entity;Lnet/minecraft/text/Text;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IF)V",
			at = @At("HEAD"),
			argsOnly = true
	)
	private Text fountain$formatEarthMobLabel(Text text, T entity) {
		if (!fountain$isEarthMob(entity) || entity.hasCustomName()) {
			return text;
		}
		MutableText label = text.copy().formatted(Formatting.AQUA);
		if (entity instanceof WoolyCowEntity woolyCow && woolyCow.isSheared()) {
			label.append(Text.literal(" (Sheared)").formatted(Formatting.GRAY));
		} else if (entity instanceof FlowerCowEntity flowerCow && flowerCow.isSheared()) {
			label.append(Text.literal(" (Sheared)").formatted(Formatting.GRAY));
		} else if (entity instanceof MuddyPigEntity muddyPig) {
			label.append(Text.literal(muddyPig.isDried() ? " (Dried)" : " (Muddy)").formatted(Formatting.GRAY));
		} else if (entity instanceof FurnaceGolemEntity furnaceGolem && furnaceGolem.isAggravated()) {
			label.append(Text.literal(" (Lit)").formatted(Formatting.GOLD));
		}
		return label;
	}
}
