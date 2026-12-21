package micheal65536.fountain.fabric.content.entities.renderer;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.IronGolemEntityRenderer;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

public class IronGolemVariantEntityRenderer extends IronGolemEntityRenderer {
	private final Identifier texture;

	public IronGolemVariantEntityRenderer(EntityRendererFactory.Context context, @NotNull String texture) {
		super(context);
		this.texture = new Identifier(texture);
	}

	@Override
	public Identifier getTexture(IronGolemEntity entity) {
		return EarthTextureResolver.resolve(this.texture, super.getTexture(entity));
	}
}
