package micheal65536.fountain.fabric.content.entities.renderer;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.WolfEntityRenderer;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

public class WolfVariantEntityRenderer extends WolfEntityRenderer {
	private final Identifier texture;

	public WolfVariantEntityRenderer(EntityRendererFactory.Context context, @NotNull String texture) {
		super(context);
		this.texture = new Identifier(texture);
	}

	@Override
	public Identifier getTexture(WolfEntity entity) {
		return EarthTextureResolver.resolve(this.texture, super.getTexture(entity));
	}
}
