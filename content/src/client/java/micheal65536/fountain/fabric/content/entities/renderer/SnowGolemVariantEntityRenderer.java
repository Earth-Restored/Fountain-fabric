package micheal65536.fountain.fabric.content.entities.renderer;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.SnowGolemEntityRenderer;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

public class SnowGolemVariantEntityRenderer extends SnowGolemEntityRenderer {
	private final Identifier texture;

	public SnowGolemVariantEntityRenderer(EntityRendererFactory.Context context, @NotNull String texture) {
		super(context);
		this.texture = new Identifier(texture);
	}

	@Override
	public Identifier getTexture(SnowGolemEntity entity) {
		return EarthTextureResolver.resolve(this.texture, super.getTexture(entity));
	}
}
