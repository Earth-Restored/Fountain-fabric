package micheal65536.fountain.fabric.content.entities.renderer;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.PigEntityRenderer;
import net.minecraft.client.render.entity.model.PigEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import micheal65536.fountain.fabric.content.entities.model.PigVariant2EntityModel;

public class PigVariant2EntityRenderer extends PigEntityRenderer {
	private final Identifier texture;
	private final PigEntityModel<PigEntity> vanillaModel;
	private final PigEntityModel<PigEntity> variantModel;

	public PigVariant2EntityRenderer(EntityRendererFactory.Context context, @NotNull String texture) {
		super(context);
		this.vanillaModel = super.model;
		this.variantModel = new PigEntityModel<>(context.getPart(PigVariant2EntityModel.ENTITY_MODEL_LAYER));
		this.texture = new Identifier(texture);
	}

	@Override
	public void render(PigEntity livingEntity, float f, float g, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
		this.model = EarthTextureResolver.hasTexture(this.texture) ? this.variantModel : this.vanillaModel;
		super.render(livingEntity, f, g, matrixStack, vertexConsumerProvider, i);
	}

	@Override
	public Identifier getTexture(PigEntity pigEntity) {
		return EarthTextureResolver.resolve(this.texture, super.getTexture(pigEntity));
	}
}
