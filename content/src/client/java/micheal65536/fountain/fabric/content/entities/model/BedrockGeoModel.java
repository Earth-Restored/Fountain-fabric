package micheal65536.fountain.fabric.content.entities.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class BedrockGeoModel {
	private static final float PIXEL_SCALE = 1.0f / 16.0f;
	private static final Map<String, Optional<BedrockGeoModel>> CACHE = new ConcurrentHashMap<>();

	private final List<GeoBone> bones;
	private final Map<String, GeoBone> boneMap;
	private final boolean isSpider;

	private BedrockGeoModel(List<GeoBone> bones) {
		this.bones = bones;
		this.boneMap = new HashMap<>(bones.size());
		boolean hasLeg4 = false;
		for (GeoBone bone : bones) {
			this.boneMap.put(bone.name, bone);
			if ("leg4".equalsIgnoreCase(bone.name)) {
				hasLeg4 = true;
			}
		}
		this.isSpider = hasLeg4;
	}

	public static void clearCache() {
		CACHE.clear();
	}

	@Nullable
	public static BedrockGeoModel get(@NotNull Identifier modelId) {
		return get(modelId, null);
	}

	@Nullable
	public static BedrockGeoModel get(@NotNull Identifier modelId, @Nullable String geometryName) {
		String key = geometryName == null ? modelId.toString() : (modelId + "#" + geometryName);
		return CACHE.computeIfAbsent(key, ignored -> load(modelId, geometryName)).orElse(null);
	}

	private static Optional<BedrockGeoModel> load(@NotNull Identifier modelId, @Nullable String geometryName) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client == null || client.getResourceManager() == null) {
			return Optional.empty();
		}
		Optional<Resource> resourceOpt = client.getResourceManager().getResource(modelId);
		if (resourceOpt.isEmpty()) {
			return Optional.empty();
		}

		try (InputStreamReader isr = new InputStreamReader(resourceOpt.get().getInputStream(), StandardCharsets.UTF_8);
			 JsonReader reader = new JsonReader(isr)) {
			reader.setLenient(true);
			JsonElement rootEl = JsonParser.parseReader(reader);
			if (!rootEl.isJsonObject()) {
				return Optional.empty();
			}
			JsonObject root = rootEl.getAsJsonObject();

			int texW = 64;
			int texH = 64;
			JsonArray bonesArray = null;

			if (root.has("minecraft:geometry") && root.get("minecraft:geometry").isJsonArray()) {
				JsonArray geoArr = root.getAsJsonArray("minecraft:geometry");
				if (!geoArr.isEmpty() && geoArr.get(0).isJsonObject()) {
					JsonObject first = geoArr.get(0).getAsJsonObject();
					if (first.has("description") && first.get("description").isJsonObject()) {
						JsonObject desc = first.getAsJsonObject("description");
						if (desc.has("texture_width")) texW = desc.get("texture_width").getAsInt();
						if (desc.has("texture_height")) texH = desc.get("texture_height").getAsInt();
					}
					if (first.has("bones") && first.get("bones").isJsonArray()) {
						bonesArray = first.getAsJsonArray("bones");
					}
				}
			} else {
				for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
					if (entry.getKey().startsWith("geometry.") && entry.getValue().isJsonObject()) {
						if (geometryName != null && !entry.getKey().equals(geometryName)) {
							continue;
						}
						JsonObject geo = entry.getValue().getAsJsonObject();
						if (geo.has("texturewidth")) texW = geo.get("texturewidth").getAsInt();
						if (geo.has("textureheight")) texH = geo.get("textureheight").getAsInt();
						if (geo.has("bones") && geo.get("bones").isJsonArray()) {
							bonesArray = geo.getAsJsonArray("bones");
						}
						break;
					}
				}
			}

			if (bonesArray == null) {
				return Optional.empty();
			}

			List<GeoBone> parsedBones = new ArrayList<>();
			for (JsonElement el : bonesArray) {
				if (!el.isJsonObject()) continue;
				JsonObject bObj = el.getAsJsonObject();
				String name = bObj.has("name") ? bObj.get("name").getAsString() : "";
				String parent = bObj.has("parent") ? bObj.get("parent").getAsString() : null;
				float[] pivot = readVec3(bObj.get("pivot"));
				float[] rotation = readVec3(bObj.get("rotation"));
				JsonObject polyMesh = bObj.has("poly_mesh") && bObj.get("poly_mesh").isJsonObject()
						? bObj.getAsJsonObject("poly_mesh")
						: null;
				List<CompiledQuad> quads = polyMesh != null ? compilePolyMesh(polyMesh, texW, texH) : List.of();
				parsedBones.add(new GeoBone(name, parent, pivot[0] * PIXEL_SCALE, pivot[1] * PIXEL_SCALE, pivot[2] * PIXEL_SCALE, rotation[0], rotation[1], rotation[2], quads));
			}

			return Optional.of(new BedrockGeoModel(parsedBones));
		} catch (Exception e) {
			return Optional.empty();
		}
	}

	private static List<CompiledQuad> compilePolyMesh(JsonObject pm, int texW, int texH) {
		List<CompiledQuad> quads = new ArrayList<>();
		boolean normalizedUvs = pm.has("normalized_uvs") && pm.get("normalized_uvs").getAsBoolean();

		float[][] positions = readVec3Array(pm.get("positions"));
		float[][] uvs = readVec2Array(pm.get("uvs"));
		if (!pm.has("polys") || !pm.get("polys").isJsonArray()) {
			return quads;
		}

		JsonArray polys = pm.getAsJsonArray("polys");
		Vector3f e1 = new Vector3f();
		Vector3f e2 = new Vector3f();
		Vector3f normal = new Vector3f();

		for (JsonElement polyEl : polys) {
			if (!polyEl.isJsonArray()) continue;
			JsonArray poly = polyEl.getAsJsonArray();
			int count = poly.size();
			if (count < 3) continue;

			float[] px = new float[count];
			float[] py = new float[count];
			float[] pz = new float[count];
			float[] pu = new float[count];
			float[] pv = new float[count];

			for (int i = 0; i < count; i++) {
				JsonArray v = poly.get(i).getAsJsonArray();
				int posIdx = v.get(0).getAsInt();
				int uvIdx = v.get(2).getAsInt();

				if (posIdx >= 0 && posIdx < positions.length) {
					px[i] = positions[posIdx][0] * PIXEL_SCALE;
					py[i] = positions[posIdx][1] * PIXEL_SCALE;
					pz[i] = positions[posIdx][2] * PIXEL_SCALE;
				}
				if (uvIdx >= 0 && uvIdx < uvs.length) {
					pu[i] = normalizedUvs ? uvs[uvIdx][0] : (uvs[uvIdx][0] / texW);
					pv[i] = normalizedUvs ? (1.0f - uvs[uvIdx][1]) : (uvs[uvIdx][1] / texH);
				}
			}

			// Bedrock poly_mesh is CW; compute outward geometric normal from (v2 - v0) x (v1 - v0)
			e1.set(px[2] - px[0], py[2] - py[0], pz[2] - pz[0]);
			e2.set(px[1] - px[0], py[1] - py[0], pz[1] - pz[0]);
			e1.cross(e2, normal);
			if (normal.lengthSquared() > 1e-6f) {
				normal.normalize();
			} else {
				normal.set(0.0f, 1.0f, 0.0f);
			}

			if (count == 4) {
				quads.add(new CompiledQuad(
						new float[]{px[0], px[3], px[2], px[1]},
						new float[]{py[0], py[3], py[2], py[1]},
						new float[]{pz[0], pz[3], pz[2], pz[1]},
						new float[]{pu[0], pu[3], pu[2], pu[1]},
						new float[]{pv[0], pv[3], pv[2], pv[1]},
						normal.x, normal.y, normal.z
				));
			} else {
				for (int i = 1; i + 1 < count; i++) {
					quads.add(new CompiledQuad(
							new float[]{px[0], px[i + 1], px[i], px[i]},
							new float[]{py[0], py[i + 1], py[i], py[i]},
							new float[]{pz[0], pz[i + 1], pz[i], pz[i]},
							new float[]{pu[0], pu[i + 1], pu[i], pu[i]},
							new float[]{pv[0], pv[i + 1], pv[i], pv[i]},
							normal.x, normal.y, normal.z
					));
				}
			}
		}

		return quads;
	}

	public void render(
			MatrixStack matrices,
			VertexConsumer consumer,
			int light,
			int overlay,
			boolean isSheared,
			boolean isLit,
			float limbPos,
			float limbSpeed,
			float headYawDeg,
			float headPitchDeg) {
		this.render(matrices, consumer, light, overlay, isSheared, isLit, limbPos, limbSpeed, headYawDeg, headPitchDeg, 1.0f, 0.0f);
	}

	public void render(
			MatrixStack matrices,
			VertexConsumer consumer,
			int light,
			int overlay,
			boolean isSheared,
			boolean isLit,
			float limbPos,
			float limbSpeed,
			float headYawDeg,
			float headPitchDeg,
			float vScale,
			float vOffset) {
		Map<String, Matrix4f> frameTransforms = new HashMap<>(this.bones.size());
		Matrix4f basePosMat = matrices.peek().getPositionMatrix();
		Matrix3f baseNormMat = matrices.peek().getNormalMatrix();

		Matrix4f finalPosMat = new Matrix4f();
		Matrix3f boneNormMat = new Matrix3f();
		Vector3f transformedNormal = new Vector3f();

		for (GeoBone bone : this.bones) {
			if (bone.quads.isEmpty()) {
				continue;
			}
			String lower = bone.name.toLowerCase(Locale.ROOT);
			if (lower.contains("blink") || lower.equals("face_attack")) {
				continue;
			}
			if (lower.equals("aggro_head") && !isLit) {
				continue;
			}
			if (isSheared && (lower.startsWith("flowers") || lower.endsWith("_floof"))) {
				continue;
			}

			Matrix4f boneMat = this.computeAnimatedBoneMatrix(bone, frameTransforms, limbPos, limbSpeed, headYawDeg, headPitchDeg);
			finalPosMat.set(basePosMat).mul(boneMat);
			boneMat.normal(boneNormMat);
			boneNormMat.mulLocal(baseNormMat);

			for (CompiledQuad q : bone.quads) {
				transformedNormal.set(q.nx, q.ny, q.nz).mul(boneNormMat);
				if (transformedNormal.lengthSquared() > 1e-6f) {
					transformedNormal.normalize();
				} else {
					transformedNormal.set(0.0f, 1.0f, 0.0f);
				}

				for (int i = 0; i < 4; i++) {
					consumer.vertex(finalPosMat, q.x[i], q.y[i], q.z[i])
							.color(255, 255, 255, 255)
							.texture(q.u[i], q.v[i] * vScale + vOffset)
							.overlay(overlay)
							.light(light)
							.normal(transformedNormal.x, transformedNormal.y, transformedNormal.z)
							.next();
				}
			}
		}
	}

	private Matrix4f computeAnimatedBoneMatrix(
			GeoBone bone,
			Map<String, Matrix4f> cache,
			float limbPos,
			float limbSpeed,
			float headYawDeg,
			float headPitchDeg) {
		Matrix4f cached = cache.get(bone.name);
		if (cached != null) {
			return cached;
		}

		// Base Bedrock bone rotation (X and Y are negated in right-handed OpenGL relative to Bedrock)
		float rx = -bone.rotX;
		float ry = -bone.rotY;
		float rz = bone.rotZ;

		// Procedural animation overlays by standard Bedrock bone name
		String lower = bone.name.toLowerCase(Locale.ROOT);
		float swing = MathHelper.cos(limbPos * 0.6662f) * 40.0f * limbSpeed;

		if (lower.equals("head")) {
			ry -= MathHelper.clamp(headYawDeg, -45.0f, 45.0f);
			rx -= MathHelper.clamp(headPitchDeg, -35.0f, 35.0f);
		} else if (this.isSpider && lower.startsWith("leg")) {
			int legIdx = lower.length() > 3 ? (lower.charAt(3) - '0') : 0;
			boolean isRight = (legIdx % 2) == 0;
			int pair = legIdx / 2; // 0=back, 1=mid-back, 2=mid-front, 3=front
			float[] ySpreads = {45.0f, 22.5f, -22.5f, -45.0f};
			float[] zTilts = {45.0f, 33.3f, 33.3f, 45.0f};
			float spread = pair >= 0 && pair < 4 ? ySpreads[pair] : 0.0f;
			float tilt = pair >= 0 && pair < 4 ? zTilts[pair] : 33.3f;
			rz += isRight ? tilt : -tilt;
			ry += isRight ? spread : -spread;
			float spiderWalk = MathHelper.cos(limbPos * 1.3324f + pair * 1.57f) * 20.0f * limbSpeed;
			ry += isRight ? spiderWalk : -spiderWalk;
		} else if (lower.equals("leg0") || lower.equals("leg3") || lower.equals("frontlegright") || lower.equals("haunchleft")) {
			rx += swing;
		} else if (lower.equals("leg1") || lower.equals("leg2") || lower.equals("frontlegleft") || lower.equals("haunchright")) {
			rx -= swing;
		} else if (lower.equals("arm0") || lower.equals("rightarm")) {
			rx -= swing * 0.7f;
		} else if (lower.equals("arm1") || lower.equals("leftarm")) {
			rx += swing * 0.7f;
		} else if (lower.equals("wing0")) {
			rz += Math.abs(swing) * 0.35f;
		} else if (lower.equals("wing1")) {
			rz -= Math.abs(swing) * 0.35f;
		}

		Matrix4f local = new Matrix4f();
		if (rx != 0.0f || ry != 0.0f || rz != 0.0f) {
			local.translate(bone.px, bone.py, bone.pz)
					.rotateZ((float) Math.toRadians(rz))
					.rotateY((float) Math.toRadians(ry))
					.rotateX((float) Math.toRadians(rx))
					.translate(-bone.px, -bone.py, -bone.pz);
		}

		Matrix4f world;
		if (bone.parent != null && this.boneMap.containsKey(bone.parent)) {
			Matrix4f parentMat = this.computeAnimatedBoneMatrix(this.boneMap.get(bone.parent), cache, limbPos, limbSpeed, headYawDeg, headPitchDeg);
			world = new Matrix4f(parentMat).mul(local);
		} else {
			world = local;
		}

		cache.put(bone.name, world);
		return world;
	}

	private static float[] readVec3(@Nullable JsonElement el) {
		if (el != null && el.isJsonArray()) {
			JsonArray arr = el.getAsJsonArray();
			if (arr.size() >= 3) {
				return new float[]{arr.get(0).getAsFloat(), arr.get(1).getAsFloat(), arr.get(2).getAsFloat()};
			}
		}
		return new float[]{0.0f, 0.0f, 0.0f};
	}

	private static float[][] readVec3Array(@Nullable JsonElement el) {
		if (el == null || !el.isJsonArray()) return new float[0][];
		JsonArray arr = el.getAsJsonArray();
		float[][] result = new float[arr.size()][3];
		for (int i = 0; i < arr.size(); i++) {
			JsonArray item = arr.get(i).getAsJsonArray();
			result[i][0] = item.get(0).getAsFloat();
			result[i][1] = item.get(1).getAsFloat();
			result[i][2] = item.get(2).getAsFloat();
		}
		return result;
	}

	private static float[][] readVec2Array(@Nullable JsonElement el) {
		if (el == null || !el.isJsonArray()) return new float[0][];
		JsonArray arr = el.getAsJsonArray();
		float[][] result = new float[arr.size()][2];
		for (int i = 0; i < arr.size(); i++) {
			JsonArray item = arr.get(i).getAsJsonArray();
			result[i][0] = item.get(0).getAsFloat();
			result[i][1] = item.get(1).getAsFloat();
		}
		return result;
	}

	private record GeoBone(String name, @Nullable String parent, float px, float py, float pz, float rotX, float rotY, float rotZ, List<CompiledQuad> quads) {
	}

	private record CompiledQuad(float[] x, float[] y, float[] z, float[] u, float[] v, float nx, float ny, float nz) {
	}
}
