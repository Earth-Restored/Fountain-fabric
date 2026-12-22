package micheal65536.fountain.fabric.content.entities.renderer;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import micheal65536.fountain.fabric.content.entities.FlowerCowEntity;
import micheal65536.fountain.fabric.content.entities.FurnaceGolemEntity;
import micheal65536.fountain.fabric.content.entities.MuddyPigEntity;
import micheal65536.fountain.fabric.content.entities.SkeletonWolfEntity;
import micheal65536.fountain.fabric.content.entities.TropicalSlimeEntity;
import micheal65536.fountain.fabric.content.entities.WoolyCowEntity;
import micheal65536.fountain.fabric.content.entities.model.BedrockGeoModel;

public final class EarthGeoAwareEntityRenderer<T extends Entity> extends EntityRenderer<T> {
	private static final Identifier TROPICAL_SLIME_SHELL_TEX = new Identifier("fountain", "textures/entity/slime/tropical_slime_shell.png");

	private final EntityRenderer<T> fallbackRenderer;
	private final Identifier geoModelId;
	private final Identifier primaryTexture;
	@Nullable
	private final Identifier altTexture;

	public EarthGeoAwareEntityRenderer(
			@NotNull EntityRendererFactory.Context context,
			@NotNull EntityRenderer<T> fallbackRenderer,
			@NotNull Identifier geoModelId,
			@NotNull Identifier primaryTexture,
			@Nullable Identifier altTexture) {
		super(context);
		this.fallbackRenderer = fallbackRenderer;
		this.geoModelId = geoModelId;
		this.primaryTexture = primaryTexture;
		this.altTexture = altTexture;
	}

	@Override
	public void render(T entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
		BedrockGeoModel geo = BedrockGeoModel.get(this.geoModelId);
		Identifier activeTexture = this.selectActiveTexture(entity);
		if (geo == null || !EarthTextureResolver.hasTexture(activeTexture)) {
			this.fallbackRenderer.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
			return;
		}

		matrices.push();

		float bodyYaw = yaw;
		float headYaw = 0.0f;
		float headPitch = 0.0f;
		float limbPos = 0.0f;
		float limbSpeed = 0.0f;
		float scale = 1.0f;
		int overlay = OverlayTexture.DEFAULT_UV;

		if (entity instanceof LivingEntity living) {
			bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, living.prevBodyYaw, living.bodyYaw);
			float lerpedHeadYaw = MathHelper.lerpAngleDegrees(tickDelta, living.prevHeadYaw, living.headYaw);
			headYaw = MathHelper.wrapDegrees(lerpedHeadYaw - bodyYaw);
			headPitch = MathHelper.lerp(tickDelta, living.prevPitch, living.getPitch());
			limbPos = living.limbAnimator.getPos(tickDelta);
			limbSpeed = living.limbAnimator.getSpeed(tickDelta);
			if (living.isBaby()) {
				scale = 0.5f;
			}
			if (living instanceof SlimeEntity slime) {
				scale = 0.999f * slime.getSize();
			}
			overlay = LivingEntityRenderer.getOverlay(living, 0.0f);
		}

		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - bodyYaw));
		if (scale != 1.0f) {
			matrices.scale(scale, scale, scale);
		}

		boolean isSheared = (entity instanceof SheepEntity sheep && sheep.isSheared())
				|| (entity instanceof WoolyCowEntity woolyCow && woolyCow.isSheared())
				|| (entity instanceof FlowerCowEntity flowerCow && flowerCow.isSheared());
		boolean isLit = entity instanceof FurnaceGolemEntity furnaceGolem && furnaceGolem.isAggravated();

		boolean isTropicalSlime = entity instanceof TropicalSlimeEntity;
		RenderLayer coreLayer = isTropicalSlime
				? RenderLayer.getEntityCutout(activeTexture)
				: RenderLayer.getEntityCutoutNoCull(activeTexture);
		VertexConsumer consumer = vertexConsumers.getBuffer(coreLayer);
		float vScale = 1.0f;
		float vOffset = 0.0f;
		if (isTropicalSlime) {
			int frame = ((int) Math.floor(((entity.age + tickDelta) / 20.0f) * 17.0f)) % 48;
			if (frame < 0) frame += 48;
			vScale = 1.0f / 48.0f;
			vOffset = frame / 48.0f;
		}
		geo.render(matrices, consumer, light, overlay, isSheared, isLit, limbPos, limbSpeed, headYaw, headPitch, vScale, vOffset);

		if (isTropicalSlime && EarthTextureResolver.hasTexture(TROPICAL_SLIME_SHELL_TEX)) {
			BedrockGeoModel shellGeo = BedrockGeoModel.get(this.geoModelId, "geometry.genoa.tropical_slime_shell");
			if (shellGeo != null) {
				VertexConsumer shellConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(TROPICAL_SLIME_SHELL_TEX));
				shellGeo.render(matrices, shellConsumer, light, overlay, false, false, limbPos, limbSpeed, headYaw, headPitch);
			}
		}

		matrices.pop();

		if (this.hasLabel(entity)) {
			this.renderLabelIfPresent(entity, entity.getDisplayName(), matrices, vertexConsumers, light, tickDelta);
		}
	}

	@Override
	public Identifier getTexture(T entity) {
		Identifier active = this.selectActiveTexture(entity);
		return EarthTextureResolver.resolve(active, this.fallbackRenderer.getTexture(entity));
	}

	private Identifier selectActiveTexture(T entity) {
		if (this.altTexture != null && EarthTextureResolver.hasTexture(this.altTexture)) {
			if (entity instanceof MuddyPigEntity muddyPig && muddyPig.isDried()) {
				return this.altTexture;
			}
			if (entity instanceof WoolyCowEntity woolyCow && woolyCow.isSheared()) {
				return this.altTexture;
			}
			if (entity instanceof SkeletonWolfEntity wolf && wolf.hasAngerTime()) {
				return this.altTexture;
			}
		}
		return this.primaryTexture;
	}
}
