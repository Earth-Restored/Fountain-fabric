package micheal65536.fountain.fabric.content;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.DefaultAttributeRegistry;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.fluid.FlowableFluid;
import net.minecraft.item.BedItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BucketItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import micheal65536.fountain.fabric.content.blocks.AdventureChestBlock;
import micheal65536.fountain.fabric.content.blocks.MudFluid;
import micheal65536.fountain.fabric.content.blocks.MudFluidBlock;
import micheal65536.fountain.fabric.content.blocks.RainbowBedBlock;
import micheal65536.fountain.fabric.content.blocks.RainbowCarpetBlock;
import micheal65536.fountain.fabric.content.blocks.RainbowWoolBlock;
import micheal65536.fountain.fabric.content.entities.BoneShardProjectileEntity;
import micheal65536.fountain.fabric.content.entities.BoneSpiderEntity;
import micheal65536.fountain.fabric.content.entities.BoulderingZombieEntity;
import micheal65536.fountain.fabric.content.entities.ChickenVariantEntity;
import micheal65536.fountain.fabric.content.entities.CluckshroomEntity;
import micheal65536.fountain.fabric.content.entities.FancyChickenEntity;
import micheal65536.fountain.fabric.content.entities.FlowerCowEntity;
import micheal65536.fountain.fabric.content.entities.FurnaceGolemEntity;
import micheal65536.fountain.fabric.content.entities.FuzzySheepEntity;
import micheal65536.fountain.fabric.content.entities.GenoaSlimeEntity;
import micheal65536.fountain.fabric.content.entities.HornedSheepEntity;
import micheal65536.fountain.fabric.content.entities.JollyLlamaEntity;
import micheal65536.fountain.fabric.content.entities.LobberZombieEntity;
import micheal65536.fountain.fabric.content.entities.MelonGolemEntity;
import micheal65536.fountain.fabric.content.entities.MelonSeedProjectileEntity;
import micheal65536.fountain.fabric.content.entities.MuddyPigEntity;
import micheal65536.fountain.fabric.content.entities.PersonaMobEntity;
import micheal65536.fountain.fabric.content.entities.PersonaMobSkinPacket;
import micheal65536.fountain.fabric.content.entities.RainbowSheepEntity;
import micheal65536.fountain.fabric.content.entities.RottenFleshProjectileEntity;
import micheal65536.fountain.fabric.content.entities.SheepVariantEntity;
import micheal65536.fountain.fabric.content.entities.SkeletonWolfEntity;
import micheal65536.fountain.fabric.content.entities.TropicalSlimeEntity;
import micheal65536.fountain.fabric.content.entities.VilerWitchEntity;
import micheal65536.fountain.fabric.content.entities.WoolyCowEntity;
import micheal65536.fountain.fabric.content.entities.mixins.EntityTypeAccessor;

import java.util.ArrayList;
import java.util.List;

public class Main implements ModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("fountain-content");

	public static final RegistryKey<ItemGroup> EARTH_ITEM_GROUP_KEY = RegistryKey.of(RegistryKeys.ITEM_GROUP, new Identifier("fountain", "earth"));

	private final List<Item> earthTabBlocksAndItems = new ArrayList<>();
	private final List<Item> earthTabSpawnEggs = new ArrayList<>();

	@Override
	public void onInitialize() {
		// blocks/items

		Block rainbowWoolBlock = new RainbowWoolBlock(AbstractBlock.Settings.copy(Registries.BLOCK.get(new Identifier("white_wool"))).mapColor(DyeColor.RED));
		BlockItem rainbowWoolBlockItem = new BlockItem(rainbowWoolBlock, new Item.Settings());
		Registry.register(Registries.BLOCK, new Identifier("fountain", "rainbow_wool"), rainbowWoolBlock);
		Registry.register(Registries.ITEM, new Identifier("fountain", "rainbow_wool"), rainbowWoolBlockItem);
		this.earthTabBlocksAndItems.add(rainbowWoolBlockItem);

		Block rainbowCarpetBlock = new RainbowCarpetBlock(AbstractBlock.Settings.copy(Registries.BLOCK.get(new Identifier("white_carpet"))).mapColor(DyeColor.RED));
		BlockItem rainbowCarpetBlockItem = new BlockItem(rainbowCarpetBlock, new Item.Settings());
		Registry.register(Registries.BLOCK, new Identifier("fountain", "rainbow_carpet"), rainbowCarpetBlock);
		Registry.register(Registries.ITEM, new Identifier("fountain", "rainbow_carpet"), rainbowCarpetBlockItem);
		this.earthTabBlocksAndItems.add(rainbowCarpetBlockItem);

		Block rainbowBedBlock = new RainbowBedBlock(AbstractBlock.Settings.copy(Blocks.RED_BED));
		Item rainbowBedItem = new BedItem(rainbowBedBlock, new Item.Settings().maxCount(1));
		Registry.register(Registries.BLOCK, new Identifier("fountain", "rainbow_bed"), rainbowBedBlock);
		Registry.register(Registries.ITEM, new Identifier("fountain", "rainbow_bed"), rainbowBedItem);
		this.earthTabBlocksAndItems.add(rainbowBedItem);

		Block buttercupBlock = new FlowerBlock(StatusEffects.SATURATION, 0.35F, AbstractBlock.Settings.copy(Blocks.DANDELION));
		BlockItem buttercupItem = new BlockItem(buttercupBlock, new Item.Settings());
		Registry.register(Registries.BLOCK, new Identifier("fountain", "buttercup"), buttercupBlock);
		Registry.register(Registries.ITEM, new Identifier("fountain", "buttercup"), buttercupItem);
		this.earthTabBlocksAndItems.add(buttercupItem);

		Block pinkDaisyBlock = new FlowerBlock(StatusEffects.REGENERATION, 8.0F, AbstractBlock.Settings.copy(Blocks.OXEYE_DAISY));
		BlockItem pinkDaisyItem = new BlockItem(pinkDaisyBlock, new Item.Settings());
		Registry.register(Registries.BLOCK, new Identifier("fountain", "pink_daisy"), pinkDaisyBlock);
		Registry.register(Registries.ITEM, new Identifier("fountain", "pink_daisy"), pinkDaisyItem);
		this.earthTabBlocksAndItems.add(pinkDaisyItem);

		FlowableFluid stillMudFluid = Registry.register(Registries.FLUID, new Identifier("fountain", "mud"), new MudFluid.Still());
		Registry.register(Registries.FLUID, new Identifier("fountain", "flowing_mud"), new MudFluid.Flowing());
		Block mudFluidBlock = new MudFluidBlock(stillMudFluid, AbstractBlock.Settings.copy(Blocks.WATER).mapColor(DyeColor.BROWN));
		Registry.register(Registries.BLOCK, new Identifier("fountain", "mud"), mudFluidBlock);
		Item mudBucketItem = new BucketItem(stillMudFluid, new Item.Settings().recipeRemainder(Items.BUCKET).maxCount(1));
		Registry.register(Registries.ITEM, new Identifier("fountain", "mud_bucket"), mudBucketItem);
		this.earthTabBlocksAndItems.add(mudBucketItem);

		Item fancyFeatherItem = new Item(new Item.Settings());
		Registry.register(Registries.ITEM, new Identifier("fountain", "fancy_feather"), fancyFeatherItem);
		this.earthTabBlocksAndItems.add(fancyFeatherItem);

		Item hornItem = new Item(new Item.Settings());
		Registry.register(Registries.ITEM, new Identifier("fountain", "horn"), hornItem);
		this.earthTabBlocksAndItems.add(hornItem);

		// adventure chests
		for (String chestName : new String[] {
				"adventure_chest",
				"adventure_chest_common",
				"adventure_chest_uncommon",
				"adventure_chest_rare",
				"adventure_chest_epic",
				"adventure_chest_legendary"
		}) {
			Block chestBlock = new AdventureChestBlock(AbstractBlock.Settings.copy(Blocks.CHEST).strength(3.0F, 3600000.0F).dropsNothing());
			BlockItem chestItem = new BlockItem(chestBlock, new Item.Settings());
			Registry.register(Registries.BLOCK, new Identifier("fountain", chestName), chestBlock);
			Registry.register(Registries.ITEM, new Identifier("fountain", chestName), chestItem);
			this.earthTabBlocksAndItems.add(chestItem);
		}

		// entities — chickens

		this.registerEarthMobVariant("minecraft:chicken", "genoa:amber_chicken", ChickenVariantEntity::new, 0xD17B29, 0x8F4212);
		this.registerEarthMobVariant("minecraft:chicken", "genoa:bronzed_chicken", ChickenVariantEntity::new, 0xA45C36, 0x4E2918);
		this.registerEarthMobVariant("minecraft:chicken", "genoa:cluck_shroom", CluckshroomEntity::new, 0xB82924, 0xF0E6D8);
		this.registerEarthMobVariant("minecraft:chicken", "genoa:fancy_chicken", FancyChickenEntity::new, 0xD95B26, 0x2F7A4D);
		this.registerEarthMobVariant("minecraft:chicken", "genoa:gold_crested_chicken", ChickenVariantEntity::new, 0xE6D8B8, 0xF2C12E);
		this.registerEarthMobVariant("minecraft:chicken", "genoa:midnight_chicken", ChickenVariantEntity::new, 0x1D1E2C, 0x4E547A);
		this.registerEarthMobVariant("minecraft:chicken", "genoa:skewbald_chicken", ChickenVariantEntity::new, 0xEFECE6, 0x9B5C33);
		this.registerEarthMobVariant("minecraft:chicken", "genoa:stormy_chicken", ChickenVariantEntity::new, 0x5A636E, 0xB8C2CC);

		// entities — cows

		this.registerEarthMobVariant("minecraft:cow", "genoa:albino_cow", 0xF5F2EB, 0xE6B8B8);
		this.registerEarthMobVariant("minecraft:cow", "genoa:ashen_cow", 0x524F4E, 0x9A9694);
		this.registerEarthMobVariant("minecraft:cow", "genoa:cookie_cow", 0xC89564, 0x4D2C16);
		this.registerEarthMobVariant("minecraft:cow", "genoa:cream_cow", 0xE8D5B5, 0xC4A378);
		this.registerEarthMobVariant("minecraft:cow", "genoa:dairy_cow", 0xF2F2F2, 0x222222);
		this.registerEarthMobVariant("minecraft:cow", "genoa:moo_bloom", (EntityType.EntityFactory<FlowerCowEntity>) (entityType, world) -> new FlowerCowEntity(entityType, world, FlowerCowEntity.Variant.MOOBLOOM), 0xF5D142, 0x9E7A16);
		this.registerEarthMobVariant("minecraft:cow", "genoa:moolip", (EntityType.EntityFactory<FlowerCowEntity>) (entityType, world) -> new FlowerCowEntity(entityType, world, FlowerCowEntity.Variant.MOOLIP), 0xF2A6C2, 0xC95B86);
		this.registerEarthMobVariant("minecraft:cow", "genoa:pinto_cow", 0xECE7DF, 0x8C4A27);
		this.registerEarthMobVariant("minecraft:cow", "genoa:sunset_cow", 0xC95B2B, 0xF0A848);
		this.registerEarthMobVariant("minecraft:cow", "genoa:umbra_cow", (EntityType.EntityFactory<WoolyCowEntity>) (entityType, world) -> new WoolyCowEntity(entityType, world, DyeColor.BLACK), 0x2E2238, 0x5E4A70);
		this.registerEarthMobVariant("minecraft:cow", "genoa:wooly_cow", (EntityType.EntityFactory<WoolyCowEntity>) (entityType, world) -> new WoolyCowEntity(entityType, world, DyeColor.BROWN), 0x8C5835, 0x59341B);

		this.registerEarthMobVariant("minecraft:iron_golem", "genoa:furnace_golem", FurnaceGolemEntity::new, 0x4A4A4A, 0xF06818);
		this.registerEarthMobVariant("minecraft:llama", "genoa:jolly_llama", JollyLlamaEntity::new, 0x8C4A2B, 0xC92A2A, null, null, JollyLlamaEntity.createJollyLlamaAttributes());

		// entities — pigs

		this.registerEarthMobVariant("minecraft:pig", "genoa:mottled_pig", 0xE3A49C, 0x7A4B3A);
		this.registerEarthMobVariant("minecraft:pig", "genoa:mud_pig", MuddyPigEntity::new, 0x5C3D28, 0xE89FA0);
		this.registerEarthMobVariant("minecraft:pig", "genoa:pale_pig", 0xF7E4E1, 0xD9B6B0);
		this.registerEarthMobVariant("minecraft:pig", "genoa:piebald_pig", 0xEFA8A1, 0x2B2523);
		this.registerEarthMobVariant("minecraft:pig", "genoa:pink_footed_pig", 0x453B38, 0xF29EA3);
		this.registerEarthMobVariant("minecraft:pig", "genoa:sooty_pig", 0x6B5A56, 0x2E2624);
		this.registerEarthMobVariant("minecraft:pig", "genoa:spotted_pig", 0xF0A5A2, 0xA85C3A);

		// entities — rabbits

		this.registerEarthMobVariant("minecraft:rabbit", "genoa:bold_striped_rabbit", 0xE8E2D8, 0x2D2826);
		this.registerEarthMobVariant("minecraft:rabbit", "genoa:freckled_rabbit", 0xEFE9DF, 0xA87C56);
		this.registerEarthMobVariant("minecraft:rabbit", "genoa:harelequin_rabbit", 0xC77B3E, 0x332D2B);
		this.registerEarthMobVariant("minecraft:rabbit", "genoa:jumbo_rabbit", null, 0x8C6239, 0x593A1E, 0.7f, 1.2f, null);
		this.registerEarthMobVariant("minecraft:rabbit", "genoa:muddy_foot_rabbit", 0xD9C8B2, 0x593C28);
		this.registerEarthMobVariant("minecraft:rabbit", "genoa:vested_rabbit", 0xF2EEE6, 0x4A3B32);

		// entities — sheep

		this.registerEarthMobVariant("minecraft:sheep", "genoa:flecked_sheep", SheepVariantEntity.createFactory(true, DyeColor.BROWN), 0xE6DFD3, 0x6E4B32);
		this.registerEarthMobVariant("minecraft:sheep", "genoa:fuzzy_sheep", FuzzySheepEntity::new, 0xF7F5F0, 0xD9CFC1);
		this.registerEarthMobVariant("minecraft:sheep", "genoa:horned_sheep", HornedSheepEntity::new, 0xC9B99F, 0x594230, null, null, HornedSheepEntity.createHornedSheepAttributes());
		this.registerEarthMobVariant("minecraft:sheep", "genoa:inky_sheep", SheepVariantEntity.createFactory(true, DyeColor.BLACK), 0xD8D8D8, 0x1E1E24);
		this.registerEarthMobVariant("minecraft:sheep", "genoa:long_nosed_sheep", SheepVariantEntity.createFactory(true, DyeColor.BROWN), 0xB89B7A, 0x5E432C);
		this.registerEarthMobVariant("minecraft:sheep", "genoa:patched_sheep", SheepVariantEntity.createFactory(true, DyeColor.WHITE), 0xEDEBE6, 0x7A736A);
		this.registerEarthMobVariant("minecraft:sheep", "genoa:rainbow_sheep", RainbowSheepEntity::new, 0xE84141, 0x3BA6E8);
		this.registerEarthMobVariant("minecraft:sheep", "genoa:rocky_sheep", SheepVariantEntity.createFactory(true, DyeColor.GRAY), 0x7C8085, 0x45484D);

		// entities — slimes

		this.registerEarthMobVariant("minecraft:slime", "genoa:genoa_slime", (EntityType.EntityFactory<GenoaSlimeEntity>) (entityType, world) -> new GenoaSlimeEntity(entityType, world, 4), 0x51A03E, 0x7EBF6E);
		this.registerEarthMobVariant("minecraft:slime", "genoa:genoa_slime_half", (EntityType.EntityFactory<GenoaSlimeEntity>) (entityType, world) -> new GenoaSlimeEntity(entityType, world, 2), 0x51A03E, 0x99D48A);
		this.registerEarthMobVariant("minecraft:slime", "genoa:genoa_slime_quarter", (EntityType.EntityFactory<GenoaSlimeEntity>) (entityType, world) -> new GenoaSlimeEntity(entityType, world, 1), 0x51A03E, 0xB6E6AA);
		this.registerEarthMobVariant("minecraft:slime", "genoa:tropical_slime", TropicalSlimeEntity::new, 0x33A8C7, 0xF57E20, null, null, TropicalSlimeEntity.createTropicalSlimeAttributes());

		// entities — golems & hostiles

		this.registerEarthMobVariant("minecraft:snow_golem", "genoa:melon_golem", MelonGolemEntity::new, 0x62A832, 0xE6ECEC);
		this.registerEarthMobVariant("minecraft:spider", "genoa:bone_spider", BoneSpiderEntity::new, 0x4A2E4B, 0xD9D2C5, 0.6f, 0.7f, BoneSpiderEntity.createBoneSpiderAttributes());
		this.registerEarthMobVariant("minecraft:wolf", "genoa:skeleton_wolf", SkeletonWolfEntity::new, 0xD4CFC5, 0x524F4A, null, null, SkeletonWolfEntity.createSkeletonWolfAttributes());
		this.registerEarthMobVariant("minecraft:zombie", "genoa:bouldering_zombie", BoulderingZombieEntity::new, 0x5A665E, 0x3A3D3B);
		this.registerEarthMobVariant("minecraft:zombie", "genoa:lobber_zombie", LobberZombieEntity::new, 0x4E6E47, 0x8C5835);
		this.registerEarthMobVariant("minecraft:witch", "genoa:viler_witch", VilerWitchEntity::new, 0x3B1D4A, 0x42A852, null, null, VilerWitchEntity.createVilerWitchAttributes());
		this.registerEarthMobVariant("minecraft:skeleton", "genoa:oobe_skeleton", 0xC4C4C4, 0x6E6E6E);

		// custom projectiles
		Registry.register(Registries.ENTITY_TYPE, new Identifier("genoa", "melon_seed_projectile"),
				EntityType.Builder.<MelonSeedProjectileEntity>create(MelonSeedProjectileEntity::new, SpawnGroup.MISC)
						.dimensions(0.25f, 0.25f).maxTrackingRange(4).trackingTickInterval(10).build("genoa:melon_seed_projectile"));
		Registry.register(Registries.ENTITY_TYPE, new Identifier("genoa", "bone_shard"),
				EntityType.Builder.<BoneShardProjectileEntity>create(BoneShardProjectileEntity::new, SpawnGroup.MISC)
						.dimensions(0.25f, 0.25f).maxTrackingRange(4).trackingTickInterval(10).build("genoa:bone_shard"));
		Registry.register(Registries.ENTITY_TYPE, new Identifier("genoa", "rotten_flesh_projectile"),
				EntityType.Builder.<RottenFleshProjectileEntity>create(RottenFleshProjectileEntity::new, SpawnGroup.MISC)
						.dimensions(0.25f, 0.25f).maxTrackingRange(4).trackingTickInterval(10).build("genoa:rotten_flesh_projectile"));

		// entities — Mob of Me (fountain:persona_mob)
		EntityType<PersonaMobEntity> personaMobType = Registry.register(
				Registries.ENTITY_TYPE,
				new Identifier("fountain", "persona_mob"),
				EntityType.Builder.create(PersonaMobEntity::new, SpawnGroup.CREATURE)
						.dimensions(0.6f, 1.8f)
						.maxTrackingRange(8)
						.build("fountain:persona_mob")
		);
		FabricDefaultAttributeRegistry.register(personaMobType, PersonaMobEntity.createPersonaMobAttributes());
		SpawnEggItem personaMobSpawnEgg = new SpawnEggItem(personaMobType, 0x3E7AB8, 0xD9A87E, new Item.Settings());
		Registry.register(Registries.ITEM, new Identifier("fountain", "persona_mob_spawn_egg"), personaMobSpawnEgg);
		this.earthTabSpawnEggs.add(personaMobSpawnEgg);
		PersonaMobSkinPacket.register();

		// dedicated Minecraft Earth creative tab
		Registry.register(Registries.ITEM_GROUP, EARTH_ITEM_GROUP_KEY, FabricItemGroup.builder()
				.icon(() -> new ItemStack(rainbowWoolBlockItem))
				.displayName(Text.translatable("itemGroup.fountain.earth"))
				.entries((displayContext, entries) -> {
					for (Item item : this.earthTabBlocksAndItems) {
						entries.add(item);
					}
					for (Item egg : this.earthTabSpawnEggs) {
						entries.add(egg);
					}
					entries.add(Items.GLOW_SQUID_SPAWN_EGG);
				})
				.build());
	}

	private <T extends MobEntity> EntityType<T> registerEarthMobVariant(@NotNull String baseType, @NotNull String variantType, int primaryColor, int secondaryColor) {
		return this.registerEarthMobVariant(baseType, variantType, null, primaryColor, secondaryColor, null, null, null);
	}

	private <T extends U, U extends MobEntity> EntityType<T> registerEarthMobVariant(@NotNull String baseType, @NotNull String variantType, @Nullable EntityType.EntityFactory<T> factory, int primaryColor, int secondaryColor) {
		return this.registerEarthMobVariant(baseType, variantType, factory, primaryColor, secondaryColor, null, null, null);
	}

	@SuppressWarnings("unchecked")
	private <T extends U, U extends MobEntity> EntityType<T> registerEarthMobVariant(
			@NotNull String baseType,
			@NotNull String variantType,
			@Nullable EntityType.EntityFactory<T> factory,
			int primaryColor,
			int secondaryColor,
			@Nullable Float customWidth,
			@Nullable Float customHeight,
			@Nullable DefaultAttributeContainer.Builder customAttributes) {
		Identifier baseId = Identifier.tryParse(baseType);
		Identifier variantId = Identifier.tryParse(variantType);

		if (baseId == null || variantId == null) {
			throw new IllegalArgumentException("Invalid identifier: " + baseType + " or " + variantType);
		}

		EntityType<U> entityType = (EntityType<U>) Registries.ENTITY_TYPE.get(baseId);
		EntityType.EntityFactory<T> entityFactory = (factory != null) ? factory : ((EntityTypeAccessor<T>) entityType).getFactory();

		float width = customWidth != null ? customWidth : entityType.getDimensions().width();
		float height = customHeight != null ? customHeight : entityType.getDimensions().height();

		EntityType.Builder<T> builder = EntityType.Builder.create(entityFactory, entityType.getSpawnGroup())
				.dimensions(width, height)
				.maxTrackingRange(entityType.getMaxTrackDistance())
				.trackingTickInterval(entityType.getTrackTickInterval());

		if (entityType.isFireImmune())
			builder.makeFireImmune();
		if (!entityType.isSaveable())
			builder.disableSaving();
		if (!entityType.isSummonable())
			builder.disableSummon();
		if (entityType.isSpawnableFarFromPlayer())
			builder.spawnableFarFromPlayer();

		EntityType<T> newEntityType = builder.build(variantType);

		((EntityTypeAccessor<?>) newEntityType).setLootTableId(entityType.getLootTableId());

		Registry.register(Registries.ENTITY_TYPE, variantId, newEntityType);

		if (customAttributes != null) {
			FabricDefaultAttributeRegistry.register(newEntityType, customAttributes);
		} else if (DefaultAttributeRegistry.hasDefinitionFor(entityType)) {
			FabricDefaultAttributeRegistry.register(newEntityType, DefaultAttributeRegistry.get(entityType));
		}

		Identifier variantEggId = Identifier.tryParse(variantType + "_spawn_egg");
		if (variantEggId == null) {
			throw new IllegalArgumentException("Invalid spawn egg identifier: " + variantType + "_spawn_egg");
		}

		SpawnEggItem newSpawnEggItem = new SpawnEggItem(newEntityType, primaryColor, secondaryColor, new Item.Settings());
		Registry.register(Registries.ITEM, variantEggId, newSpawnEggItem);
		this.earthTabSpawnEggs.add(newSpawnEggItem);

		return newEntityType;
	}
}
