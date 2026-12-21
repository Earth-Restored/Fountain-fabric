package micheal65536.fountain.fabric.content;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.client.render.entity.SkeletonEntityRenderer;
import net.minecraft.client.render.entity.SlimeEntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.AbstractSkeletonEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import micheal65536.fountain.fabric.content.entities.BoneShardProjectileEntity;
import micheal65536.fountain.fabric.content.entities.MelonSeedProjectileEntity;
import micheal65536.fountain.fabric.content.entities.RottenFleshProjectileEntity;

import micheal65536.fountain.fabric.content.entities.model.CowVariant2EntityModel;
import micheal65536.fountain.fabric.content.entities.model.PigVariant2EntityModel;
import micheal65536.fountain.fabric.content.entities.model.SheepVariantEntityModel;
import micheal65536.fountain.fabric.content.entities.model.SheepVariantWoolEntityModel;
import micheal65536.fountain.fabric.content.entities.renderer.BoneSpiderEntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.ChickenVariantEntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.CowVariant2EntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.CowVariantEntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.EarthTextureResolver;
import micheal65536.fountain.fabric.content.entities.renderer.IronGolemVariantEntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.JumboRabbitEntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.LlamaVariantEntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.PersonaMobEntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.PigVariant2EntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.PigVariantEntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.RabbitVariantEntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.SheepVariantEntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.SlimeVariantEntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.SnowGolemVariantEntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.WitchVariantEntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.WolfVariantEntityRenderer;
import micheal65536.fountain.fabric.content.entities.renderer.ZombieVariantEntityRenderer;

public class ClientMain implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EarthTextureResolver.registerReloadListener();

		// Fluid & cutout block renderers
		Fluid stillMud = Registries.FLUID.get(new Identifier("fountain", "mud"));
		Fluid flowingMud = Registries.FLUID.get(new Identifier("fountain", "flowing_mud"));
		FluidRenderHandlerRegistry.INSTANCE.register(stillMud, flowingMud, new SimpleFluidRenderHandler(
				new Identifier("minecraft:block/water_still"),
				new Identifier("minecraft:block/water_flow"),
				0x4E331F
		));
		BlockRenderLayerMap.INSTANCE.putFluids(RenderLayer.getTranslucent(), stillMud, flowingMud);
		BlockRenderLayerMap.INSTANCE.putBlock(Registries.BLOCK.get(new Identifier("fountain", "buttercup")), RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(Registries.BLOCK.get(new Identifier("fountain", "pink_daisy")), RenderLayer.getCutout());

		CowVariant2EntityModel.register();
		PigVariant2EntityModel.register();
		SheepVariantEntityModel.register();
		SheepVariantWoolEntityModel.register();

		this.registerEarthMobVariantRenderer("genoa:amber_chicken", "chicken/amber_chicken.png", ChickenVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:bronzed_chicken", "chicken/bronzed_chicken.png", ChickenVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:cluck_shroom", "chicken/cluck_shroom.png", ChickenVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:fancy_chicken", "chicken/fancy_chicken.png", ChickenVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:gold_crested_chicken", "chicken/gold_crested_chicken.png", ChickenVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:midnight_chicken", "chicken/midnight_chicken.png", ChickenVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:skewbald_chicken", "chicken/skewbald_chicken.png", ChickenVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:stormy_chicken", "chicken/stormy_chicken.png", ChickenVariantEntityRenderer::new);

		this.registerEarthMobVariantRenderer("genoa:albino_cow", "cow/albino_cow.png", CowVariant2EntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:ashen_cow", "cow/ashen_cow.png", CowVariant2EntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:cookie_cow", "cow/cookie_cow.png", CowVariant2EntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:cream_cow", "cow/cream_cow.png", CowVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:dairy_cow", "cow/dairy_cow.png", CowVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:moo_bloom", "cow/moo_bloom.png", CowVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:moolip", "cow/moolip.png", CowVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:pinto_cow", "cow/pinto_cow.png", CowVariant2EntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:sunset_cow", "cow/sunset_cow.png", CowVariant2EntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:umbra_cow", "cow/umbra_cow.png", CowVariant2EntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:wooly_cow", "cow/wooly_cow.png", CowVariant2EntityRenderer::new); // TODO: like some time I guess we should make a proper mesh for this (and the umbra cow) but idc

		this.registerEarthMobVariantRenderer("genoa:jolly_llama", "llama/jolly_llama.png", LlamaVariantEntityRenderer::new);

		this.registerEarthMobVariantRenderer("genoa:mottled_pig", "pig/pig_mottled.png", PigVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:mud_pig", "pig/mud_pig.png", PigVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:pale_pig", "pig/pale_pig.png", PigVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:piebald_pig", "pig/piebald_pig.png", PigVariant2EntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:pink_footed_pig", "pig/pink_footed_pig.png", PigVariant2EntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:sooty_pig", "pig/sooty_pig.png", PigVariant2EntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:spotted_pig", "pig/spotted_pig.png", PigVariant2EntityRenderer::new);

		this.registerEarthMobVariantRenderer("genoa:bold_striped_rabbit", "rabbit/bold_striped_rabbit.png", RabbitVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:freckled_rabbit", "rabbit/freckled_rabbit.png", RabbitVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:harelequin_rabbit", "rabbit/harelequin_rabbit.png", RabbitVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:jumbo_rabbit", "rabbit/jumbo_rabbit.png", JumboRabbitEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:muddy_foot_rabbit", "rabbit/muddy_foot_rabbit.png", RabbitVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:vested_rabbit", "rabbit/vested_rabbit.png", RabbitVariantEntityRenderer::new);

		this.registerEarthMobVariantRenderer("genoa:flecked_sheep", "sheep/flecked_sheep.png", SheepVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:fuzzy_sheep", "sheep/fuzzy_sheep.png", SheepVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:horned_sheep", "sheep/horned_sheep.png", SheepVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:inky_sheep", "sheep/inky_sheep.png", SheepVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:long_nosed_sheep", "sheep/long_nosed_sheep.png", SheepVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:patched_sheep", "sheep/patched_sheep.png", SheepVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:rainbow_sheep", "sheep/rainbow_sheep.png", SheepVariantEntityRenderer::new); // TODO: fix model
		this.registerEarthMobVariantRenderer("genoa:rocky_sheep", "sheep/rocky_sheep.png", SheepVariantEntityRenderer::new);

		this.registerEarthMobVariantRenderer("genoa:genoa_slime", (EntityRendererFactory<SlimeEntity>) SlimeEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:genoa_slime_half", (EntityRendererFactory<SlimeEntity>) SlimeEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:genoa_slime_quarter", (EntityRendererFactory<SlimeEntity>) SlimeEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:tropical_slime", "slime/tropical_slime.png", SlimeVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:furnace_golem", "golem/furnace_golem.png", IronGolemVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:melon_golem", "golem/melon_golem.png", SnowGolemVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:bone_spider", "spider/bone_spider.png", BoneSpiderEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:skeleton_wolf", "wolf/skeleton_wolf.png", WolfVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:bouldering_zombie", "zombie/bouldering_zombie.png", ZombieVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:lobber_zombie", "zombie/lobber_zombie.png", ZombieVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:viler_witch", "witch/viler_witch.png", WitchVariantEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:oobe_skeleton", (EntityRendererFactory<AbstractSkeletonEntity>) SkeletonEntityRenderer::new);
		this.registerEarthMobVariantRenderer("fountain:persona_mob", "persona_mob.png", PersonaMobEntityRenderer::new);

		this.registerEarthMobVariantRenderer("genoa:melon_seed_projectile", (EntityRendererFactory<MelonSeedProjectileEntity>) FlyingItemEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:bone_shard", (EntityRendererFactory<BoneShardProjectileEntity>) FlyingItemEntityRenderer::new);
		this.registerEarthMobVariantRenderer("genoa:rotten_flesh_projectile", (EntityRendererFactory<RottenFleshProjectileEntity>) FlyingItemEntityRenderer::new);
	}

	private void registerEarthMobVariantRenderer(@NotNull String type, @NotNull EntityRendererFactory<?> entityRendererFactory) {
		EntityRendererRegistry.register(Registries.ENTITY_TYPE.get(new Identifier(type)), (EntityRendererFactory) entityRendererFactory);
	}

	private void registerEarthMobVariantRenderer(@NotNull String type, @NotNull String textureName, @NotNull VariantEntityRendererFactory<?> entityRendererFactory) {
		EntityRendererRegistry.register(Registries.ENTITY_TYPE.get(new Identifier(type)), context -> (EntityRenderer<Entity>) entityRendererFactory.getInstance(context, "fountain:textures/entity/" + textureName));
	}

	private interface VariantEntityRendererFactory<T extends EntityRenderer<?>> {
		T getInstance(@NotNull EntityRendererFactory.Context context, @NotNull String textureName);
	}
}