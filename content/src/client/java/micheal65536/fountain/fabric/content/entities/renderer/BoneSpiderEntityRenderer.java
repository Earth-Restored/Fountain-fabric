package micheal65536.fountain.fabric.content.entities.renderer;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.SpiderEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

public class BoneSpiderEntityRenderer extends SpiderEntityRenderer<SpiderEntity> {
	private final Identifier texture;

	public BoneSpiderEntityRenderer(EntityRendererFactory.Context context, @NotNull String texture) {
		super(context);
		this.texture = new Identifier(texture);
	}

	@Override
	protected void scale(SpiderEntity entity, MatrixStack matrices, float amount) {
		super.scale(entity, matrices, amount);
		matrices.scale(0.6f, 0.6f, 0.6f);
	}

	@Override
	public Identifier getTexture(SpiderEntity entity) {
		return EarthTextureResolver.resolve(this.texture, super.getTexture(entity));
	}
}
