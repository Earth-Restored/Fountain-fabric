package micheal65536.fountain.fabric.content.entities.renderer;

import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import micheal65536.fountain.fabric.content.entities.PersonaMobEntity;

public class PersonaMobEntityRenderer extends BipedEntityRenderer<PersonaMobEntity, PlayerEntityModel<PersonaMobEntity>> {
	private static final Identifier STEVE_TEXTURE = new Identifier("textures/entity/player/wide/steve.png");
	private final Identifier customTexture;

	public PersonaMobEntityRenderer(EntityRendererFactory.Context context, @NotNull String texture) {
		super(context, new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false), 0.5f);
		this.customTexture = new Identifier(texture);
	}

	@Override
	public Identifier getTexture(PersonaMobEntity entity) {
		return EarthTextureResolver.resolve(this.customTexture, STEVE_TEXTURE);
	}
}
