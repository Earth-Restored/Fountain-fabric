package micheal65536.fountain.fabric.content.entities.renderer;

import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.util.math.RotationAxis;

import java.util.HashMap;
import java.util.Map;

public final class EarthSpawnEggItemRenderer implements BuiltinItemRendererRegistry.DynamicItemRenderer {
	public static boolean renderingItemPreview = false;

	private ClientWorld cachedWorld = null;
	private final Map<EntityType<?>, Entity> entityCache = new HashMap<>();

	@Override
	public void render(ItemStack stack, ModelTransformationMode mode, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
		if (!(stack.getItem() instanceof SpawnEggItem spawnEggItem)) {
			return;
		}

		MinecraftClient client = MinecraftClient.getInstance();
		ClientWorld world = client.world;
		if (world == null) {
			return;
		}

		if (this.cachedWorld != world) {
			this.entityCache.clear();
			this.cachedWorld = world;
		}

		EntityType<?> entityType = spawnEggItem.getEntityType(stack);
		Entity entity = this.entityCache.computeIfAbsent(entityType, type -> {
			Entity created = type.create(world);
			if (created instanceof LivingEntity living) {
				living.bodyYaw = 0.0f;
				living.prevBodyYaw = 0.0f;
				living.headYaw = 0.0f;
				living.prevHeadYaw = 0.0f;
			}
			return created;
		});

		if (entity == null) {
			return;
		}

		float width = Math.max(entity.getWidth(), 0.4f);
		float height = Math.max(entity.getHeight(), 0.4f);
		float maxDim = Math.max(width, height);
		float scale = 0.52f / Math.max(maxDim, 0.85f);

		matrices.push();
		matrices.translate(0.5, 0.5 - (height * scale * 0.45), 0.5);

		if (mode == ModelTransformationMode.GUI) {
			matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(15.0f));
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-35.0f));
		} else {
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(0.0f));
		}

		matrices.scale(scale, scale, scale);

		EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
		renderingItemPreview = true;
		try {
			dispatcher.setRenderShadows(false);
			dispatcher.render(entity, 0.0, 0.0, 0.0, 0.0f, 0.0f, matrices, vertexConsumers, light);
		} finally {
			dispatcher.setRenderShadows(true);
			renderingItemPreview = false;
			matrices.pop();
		}
	}
}
