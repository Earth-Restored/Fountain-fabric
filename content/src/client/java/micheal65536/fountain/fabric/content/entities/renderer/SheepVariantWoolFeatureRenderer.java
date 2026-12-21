package micheal65536.fountain.fabric.content.entities.renderer;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.EntityModelLoader;
import net.minecraft.client.render.entity.model.SheepEntityModel;
import net.minecraft.client.render.entity.model.SheepWoolEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import micheal65536.fountain.fabric.content.entities.SheepVariantEntity;
import micheal65536.fountain.fabric.content.entities.model.SheepVariantWoolEntityModel;

public class SheepVariantWoolFeatureRenderer extends FeatureRenderer<SheepEntity, SheepEntityModel<SheepEntity>> {
	private static final Identifier VANILLA_SKIN = new Identifier("textures/entity/sheep/sheep_fur.png");

	private final SheepVariantWoolEntityModel<SheepEntity> variantModel;
	private final SheepWoolEntityModel<SheepEntity> vanillaModel;
	private final Identifier customTexture;

	public SheepVariantWoolFeatureRenderer(FeatureRendererContext<SheepEntity, SheepEntityModel<SheepEntity>> context, EntityModelLoader loader, @NotNull Identifier customTexture) {
		super(context);
		this.variantModel = new SheepVariantWoolEntityModel<>(loader.getModelPart(SheepVariantWoolEntityModel.ENTITY_MODEL_LAYER));
		this.vanillaModel = new SheepWoolEntityModel<>(loader.getModelPart(EntityModelLayers.SHEEP_FUR));
		this.customTexture = customTexture;
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, SheepEntity entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
		if (entity.isSheared()) {
			return;
		}

		boolean useCustom = EarthTextureResolver.hasTexture(this.customTexture);
		DyeColor dyeColor = (useCustom && entity instanceof SheepVariantEntity && !((SheepVariantEntity) entity).dyeable) ? null : entity.getColor();
		float[] rgb = dyeColor != null ? SheepEntity.getRgbColor(dyeColor) : new float[] { 1.0f, 1.0f, 1.0f };

		if (useCustom) {
			FeatureRenderer.render(this.getContextModel(), this.variantModel, this.customTexture, matrices, vertexConsumers, light, entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch, tickDelta, rgb[0], rgb[1], rgb[2]);
		} else {
			FeatureRenderer.render(this.getContextModel(), this.vanillaModel, VANILLA_SKIN, matrices, vertexConsumers, light, entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch, tickDelta, rgb[0], rgb[1], rgb[2]);
		}
	}
}
