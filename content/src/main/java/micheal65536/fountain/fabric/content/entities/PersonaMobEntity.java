package micheal65536.fountain.fabric.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LongDoorInteractGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.loot.LootTable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

public class PersonaMobEntity extends PathAwareEntity {
	public static final String DEFAULT_SKIN_ID = "c18e65aa-7b21-4637-9b63-8ad63622ef01_Steve";
	public static final String DEFAULT_SKIN_DATA = "[{\"arm\":\"\",\"skcol\":\"#0\",\"skin\":true},{\"id\":\"c18e65aa-7b21-4637-9b63-8ad63622ef01_Steve\"}]";

	// Indices 16, 17, 18 on PathAwareEntity
	private static final TrackedData<String> SKIN_ID = DataTracker.registerData(PersonaMobEntity.class, TrackedDataHandlerRegistry.STRING);
	private static final TrackedData<String> SKIN_DATA = DataTracker.registerData(PersonaMobEntity.class, TrackedDataHandlerRegistry.STRING);
	private static final TrackedData<String> OWNER_PLAYFAB_ID = DataTracker.registerData(PersonaMobEntity.class, TrackedDataHandlerRegistry.STRING);

	public PersonaMobEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
		if (this.getNavigation() instanceof MobNavigation mobNav) {
			mobNav.setCanPathThroughDoors(true);
		}
	}

	public static DefaultAttributeContainer.Builder createPersonaMobAttributes() {
		return MobEntity.createMobAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(SKIN_ID, DEFAULT_SKIN_ID);
		builder.add(SKIN_DATA, DEFAULT_SKIN_DATA);
		builder.add(OWNER_PLAYFAB_ID, "");
	}

	@NotNull
	public String getSkinId() {
		return this.dataTracker.get(SKIN_ID);
	}

	public void setSkinId(@NotNull String skinId) {
		this.dataTracker.set(SKIN_ID, skinId);
	}

	@NotNull
	public String getSkinData() {
		return this.dataTracker.get(SKIN_DATA);
	}

	public void setSkinData(@NotNull String skinData) {
		this.dataTracker.set(SKIN_DATA, skinData);
	}

	@NotNull
	public String getOwnerPlayfabId() {
		return this.dataTracker.get(OWNER_PLAYFAB_ID);
	}

	public void setOwnerPlayfabId(@NotNull String ownerPlayfabId) {
		this.dataTracker.set(OWNER_PLAYFAB_ID, ownerPlayfabId);
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putString("PersonaSkinId", this.getSkinId());
		nbt.putString("PersonaAppearance", this.getSkinData());
		String ownerId = this.getOwnerPlayfabId();
		if (!ownerId.isEmpty()) {
			nbt.putString("OwnerPlayfabId", ownerId);
		}
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		if (nbt.contains("PersonaSkinId")) {
			this.setSkinId(nbt.getString("PersonaSkinId"));
		}
		if (nbt.contains("PersonaAppearance")) {
			this.setSkinData(nbt.getString("PersonaAppearance"));
		}
		if (nbt.contains("OwnerPlayfabId")) {
			this.setOwnerPlayfabId(nbt.getString("OwnerPlayfabId"));
		}
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		// Per Earth:Mob of Me wiki: roams around and interacts with doors
		this.goalSelector.add(1, new LongDoorInteractGoal(this, true));
		this.goalSelector.add(2, new WanderAroundFarGoal(this, 1.0));
		this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
		this.goalSelector.add(4, new LookAroundGoal(this));
	}

	@Override
	protected RegistryKey<LootTable> getLootTableId() {
		// Drops itself (Mob of Me spawn egg) on death
		return RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.of("fountain", "entities/persona_mob"));
	}
}
