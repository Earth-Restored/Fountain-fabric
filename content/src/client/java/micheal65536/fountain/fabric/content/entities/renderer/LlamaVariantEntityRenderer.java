package micheal65536.fountain.fabric.content.entities.renderer;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LlamaEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

public class LlamaVariantEntityRenderer extends LlamaEntityRenderer {
	private final Identifier texture;

	public LlamaVariantEntityRenderer(EntityRendererFactory.Context context, @NotNull String texture) {
		super(context, EntityModelLayers.LLAMA);
		this.texture = new Identifier(texture);
	}

	@Override
	public Identifier getTexture(LlamaEntity llamaEntity) {
		return EarthTextureResolver.resolve(this.texture, super.getTexture(llamaEntity));
	}
}
