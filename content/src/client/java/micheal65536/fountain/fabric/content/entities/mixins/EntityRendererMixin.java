package micheal65536.fountain.fabric.content.entities.mixins;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import micheal65536.fountain.fabric.content.entities.FlowerCowEntity;
import micheal65536.fountain.fabric.content.entities.FurnaceGolemEntity;
import micheal65536.fountain.fabric.content.entities.MuddyPigEntity;
import micheal65536.fountain.fabric.content.entities.WoolyCowEntity;
import micheal65536.fountain.fabric.content.entities.renderer.EarthSpawnEggItemRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.EarthTextureResolver;

// Purely client-side floating identification tag for Earth mobs when editing buildplates in Java.
// Never mutates server-side CustomName NBT so MCE Bedrock clients and saved worlds remain clean.
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity> {
	@Shadow
	@Final
	protected EntityRenderDispatcher dispatcher;

	@Shadow
	protected abstract boolean hasLabel(T entity);

	@Shadow
	protected abstract void renderLabelIfPresent(T entity, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, float tickDelta);

	@Unique
	private static boolean fountain$isEarthMob(Entity entity) {
		Identifier id = Registries.ENTITY_TYPE.getId(entity.getType());
		return "genoa".equals(id.getNamespace()) || ("fountain".equals(id.getNamespace()) && "persona_mob".equals(id.getPath()));
	}

	@Inject(
			method = "render(Lnet/minecraft/entity/Entity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
			at = @At("HEAD"),
			cancellable = true
	)
	private void fountain$renderEarthMobLabel(T entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
		if (EarthSpawnEggItemRenderer.renderingItemPreview) {
			ci.cancel();
			return;
		}
		// Only show the floating identification tag when falling back to vanilla textures (no resource pack loaded for this mob).
		// Injected in EntityRenderer.render instead of hasLabel because LivingEntityRenderer/MobEntityRenderer override hasLabel.
		if (fountain$isEarthMob(entity)
				&& !EarthTextureResolver.hasCustomEntityTexture(entity.getType())
				&& !entity.isInvisible()
				&& MinecraftClient.isHudEnabled()
				&& this.dispatcher.getSquaredDistanceToCamera(entity) < 24.0 * 24.0
				&& !this.hasLabel(entity)) {
			this.renderLabelIfPresent(entity, entity.getDisplayName(), matrices, vertexConsumers, light, tickDelta);
			ci.cancel();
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
