package micheal65536.fountain.fabric.content.entities.renderer;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.CowEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.CowEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import micheal65536.fountain.fabric.content.entities.model.CowVariant2EntityModel;

public class CowVariant2EntityRenderer extends CowEntityRenderer {
	private final Identifier texture;
	private final CowEntityModel<CowEntity> vanillaModel;
	private final CowEntityModel<CowEntity> variantModel;

	public CowVariant2EntityRenderer(EntityRendererFactory.Context context, @NotNull String texture) {
		super(context);
		this.vanillaModel = super.model;
		this.variantModel = new CowVariant2EntityModel<>(context.getPart(CowVariant2EntityModel.ENTITY_MODEL_LAYER));
		this.texture = new Identifier(texture);
	}

	@Override
	public void render(CowEntity livingEntity, float f, float g, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
		this.model = EarthTextureResolver.hasTexture(this.texture) ? this.variantModel : this.vanillaModel;
		super.render(livingEntity, f, g, matrixStack, vertexConsumerProvider, i);
	}

	@Override
	public Identifier getTexture(CowEntity cowEntity) {
		return EarthTextureResolver.resolve(this.texture, super.getTexture(cowEntity));
	}
}
