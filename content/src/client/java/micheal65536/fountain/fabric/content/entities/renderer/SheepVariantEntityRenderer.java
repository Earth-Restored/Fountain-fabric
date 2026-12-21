package micheal65536.fountain.fabric.content.entities.renderer;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.SheepEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.SheepWoolFeatureRenderer;
import net.minecraft.client.render.entity.model.SheepEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import micheal65536.fountain.fabric.content.entities.model.SheepVariantEntityModel;

public class SheepVariantEntityRenderer extends SheepEntityRenderer {
	private final Identifier texture;
	private final SheepEntityModel<SheepEntity> vanillaModel;
	private final SheepEntityModel<SheepEntity> variantModel;

	public SheepVariantEntityRenderer(EntityRendererFactory.Context context, @NotNull String texture) {
		super(context);
		this.vanillaModel = super.model;
		this.variantModel = new SheepVariantEntityModel<>(context.getPart(SheepVariantEntityModel.ENTITY_MODEL_LAYER));
		this.texture = new Identifier(texture);

		FeatureRenderer<?, ?> featureRenderer = this.features.remove(this.features.size() - 1);
		if (!(featureRenderer instanceof SheepWoolFeatureRenderer)) {
			throw new AssertionError();
		}
		this.addFeature(new SheepVariantWoolFeatureRenderer(this, context.getModelLoader(), this.texture));
	}

	@Override
	public void render(SheepEntity livingEntity, float f, float g, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
		this.model = EarthTextureResolver.hasTexture(this.texture) ? this.variantModel : this.vanillaModel;
		super.render(livingEntity, f, g, matrixStack, vertexConsumerProvider, i);
	}

	@Override
	public Identifier getTexture(SheepEntity sheepEntity) {
		return EarthTextureResolver.resolve(this.texture, super.getTexture(sheepEntity));
	}
}
