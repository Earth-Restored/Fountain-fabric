package micheal65536.fountain.fabric.content.entities.renderer;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.RabbitEntity;
import org.jetbrains.annotations.NotNull;

public class JumboRabbitEntityRenderer extends RabbitVariantEntityRenderer {
	public JumboRabbitEntityRenderer(EntityRendererFactory.Context context, @NotNull String texture) {
		super(context, texture);
	}

	@Override
	protected void scale(RabbitEntity entity, MatrixStack matrices, float amount) {
		super.scale(entity, matrices, amount);
		matrices.scale(1.8f, 1.8f, 1.8f);
	}
}
