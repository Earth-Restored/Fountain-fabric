package micheal65536.fountain.fabric.content.entities.renderer;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.WitchEntityRenderer;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

public class WitchVariantEntityRenderer extends WitchEntityRenderer {
	private final Identifier texture;

	public WitchVariantEntityRenderer(EntityRendererFactory.Context context, @NotNull String texture) {
		super(context);
		this.texture = new Identifier(texture);
	}

	@Override
	public Identifier getTexture(WitchEntity entity) {
		return EarthTextureResolver.resolve(this.texture, super.getTexture(entity));
	}
}
