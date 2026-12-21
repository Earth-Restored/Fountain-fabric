package micheal65536.fountain.fabric.content.entities.renderer;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.ZombieEntityRenderer;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

public class ZombieVariantEntityRenderer extends ZombieEntityRenderer {
	private final Identifier texture;

	public ZombieVariantEntityRenderer(EntityRendererFactory.Context context, @NotNull String texture) {
		super(context);
		this.texture = new Identifier(texture);
	}

	@Override
	public Identifier getTexture(ZombieEntity entity) {
		return EarthTextureResolver.resolve(this.texture, super.getTexture(entity));
	}
}
