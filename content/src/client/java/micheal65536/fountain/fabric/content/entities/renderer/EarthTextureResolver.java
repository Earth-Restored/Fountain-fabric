package micheal65536.fountain.fabric.content.entities.renderer;

import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EntityType;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import micheal65536.fountain.fabric.content.entities.model.BedrockGeoModel;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class EarthTextureResolver {
	private static final Map<Identifier, Boolean> CACHE = new ConcurrentHashMap<>();
	private static final Map<EntityType<?>, Identifier> ENTITY_PRIMARY_TEXTURES = new ConcurrentHashMap<>();

	private EarthTextureResolver() {
	}

	public static void registerReloadListener() {
		ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
			@Override
			public Identifier getFabricId() {
				return new Identifier("fountain", "earth_texture_resolver");
			}

			@Override
			public void reload(ResourceManager manager) {
				CACHE.clear();
				BedrockGeoModel.clearCache();
			}
		});
	}

	public static boolean hasTexture(@NotNull Identifier texture) {
		return CACHE.computeIfAbsent(texture, id -> {
			MinecraftClient client = MinecraftClient.getInstance();
			if (client == null || client.getResourceManager() == null) {
				return false;
			}
			return client.getResourceManager().getResource(id).isPresent();
		});
	}

	public static void registerEntityTexture(@NotNull EntityType<?> entityType, @NotNull Identifier texture) {
		ENTITY_PRIMARY_TEXTURES.put(entityType, texture);
	}

	public static boolean hasCustomEntityTexture(@NotNull EntityType<?> entityType) {
		Identifier texture = ENTITY_PRIMARY_TEXTURES.get(entityType);
		return texture != null && hasTexture(texture);
	}

	@NotNull
	public static Identifier resolve(@NotNull Identifier customTexture, @NotNull Identifier fallbackTexture) {
		return hasTexture(customTexture) ? customTexture : fallbackTexture;
	}
}
