package micheal65536.fountain.fabric.content.entities;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.Shearable;
import net.minecraft.entity.ai.goal.EatGrassGoal;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public class FlowerCowEntity extends CowEntity implements Shearable {
	public enum Variant {
		MOOBLOOM,
		MOOLIP
	}

	private static final TrackedData<Boolean> SHEARED = DataTracker.registerData(FlowerCowEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

	private final Variant variant;
	private int plantCooldown = 120;

	public FlowerCowEntity(EntityType<? extends FlowerCowEntity> entityType, World world, Variant variant) {
		super(entityType, world);
		this.variant = variant;
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(SHEARED, false);
	}

	@Override
	protected void initGoals() {
		super.initGoals();
		PrioritizedGoal[] goals = this.goalSelector.getGoals().toArray(PrioritizedGoal[]::new);
		this.goalSelector.clear(goal -> true);
		for (PrioritizedGoal goal : goals) {
			if (goal.getPriority() < 5) {
				this.goalSelector.add(goal.getPriority(), goal.getGoal());
			} else {
				this.goalSelector.add(goal.getPriority() + 1, goal.getGoal());
			}
		}
		this.goalSelector.add(5, new EatGrassGoal(this));
	}

	public boolean isSheared() {
		return this.dataTracker.get(SHEARED);
	}

	public void setSheared(boolean sheared) {
		this.dataTracker.set(SHEARED, sheared);
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putBoolean("Sheared", this.isSheared());
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		this.setSheared(nbt.getBoolean("Sheared"));
	}

	@Override
	public ActionResult interactMob(PlayerEntity playerEntity, Hand hand) {
		ItemStack itemStack = playerEntity.getStackInHand(hand);
		if (itemStack.isOf(Items.SHEARS) && this.isShearable()) {
			if (!this.getWorld().isClient) {
				this.sheared(SoundCategory.PLAYERS);
				this.emitGameEvent(GameEvent.SHEAR, playerEntity);
				EquipmentSlot slot = hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
				itemStack.damage(1, playerEntity, slot);
				return ActionResult.SUCCESS;
			} else {
				return ActionResult.CONSUME;
			}
		}
		return super.interactMob(playerEntity, hand);
	}

	@Override
	public void sheared(SoundCategory shearedSoundCategory) {
		this.getWorld().playSoundFromEntity(null, this, SoundEvents.ENTITY_MOOSHROOM_SHEAR, shearedSoundCategory, 1.0f, 1.0f);
		this.setSheared(true);

		Identifier dropId = this.variant == Variant.MOOBLOOM ? Identifier.of("fountain", "buttercup") : Identifier.of("fountain", "pink_daisy");
		Item flowerItem = Registries.ITEM.get(dropId);
		ItemEntity itemEntity = this.dropItem(flowerItem, 1);
		if (itemEntity != null) {
			itemEntity.setVelocity(itemEntity.getVelocity().add(
					(this.random.nextFloat() - this.random.nextFloat()) * 0.1f,
					this.random.nextFloat() * 0.05f,
					(this.random.nextFloat() - this.random.nextFloat()) * 0.1f));
		}
	}

	@Override
	public boolean isShearable() {
		return this.isAlive() && !this.isBaby() && !this.isSheared();
	}

	@Override
	public void onEatingGrass() {
		super.onEatingGrass();
		this.setSheared(false);
	}

	@Override
	public void tickMovement() {
		super.tickMovement();
		if (!this.getWorld().isClient && this.isAlive() && !this.isBaby() && !this.isSheared() && this.isOnGround()) {
			if (this.plantCooldown > 0) {
				this.plantCooldown--;
			} else if (this.getVelocity().horizontalLengthSquared() > 1.0E-4) {
				BlockPos pos = this.getBlockPos();
				if (this.getWorld().getBlockState(pos).isAir()) {
					if (this.tryPlantFlower(pos)) {
						this.playSound(SoundEvent.of(Identifier.of("fountain", "entity.moo_bloom.plant")), 1.0f, 1.0f);
						this.plantCooldown = 160 + this.random.nextInt(160);
					} else {
						this.plantCooldown = 40;
					}
				}
			}
		}
	}

	private boolean tryPlantFlower(BlockPos pos) {
		World world = this.getWorld();
		float roll = this.random.nextFloat();
		if (this.variant == Variant.MOOBLOOM) {
			// Per Earth:Moobloom wiki: 80% Dandelion (or Buttercup), 20% Sunflower
			if (roll < 0.20f) {
				if (world.getBlockState(pos.up()).isAir() && Blocks.SUNFLOWER.getDefaultState().canPlaceAt(world, pos)) {
					TallPlantBlock.placeAt(world, Blocks.SUNFLOWER.getDefaultState(), pos, Block.NOTIFY_ALL);
					return true;
				}
			}
			Block flower = roll < 0.50f ? Registries.BLOCK.get(Identifier.of("fountain", "buttercup")) : Blocks.DANDELION;
			BlockState state = flower.getDefaultState();
			if (state.canPlaceAt(world, pos)) {
				world.setBlockState(pos, state);
				return true;
			}
		} else {
			// Per Earth:Moolip wiki: 40% Allium (or Pink Daisy), 40% Lilac, 20% Peony
			if (roll < 0.40f) {
				if (world.getBlockState(pos.up()).isAir() && Blocks.LILAC.getDefaultState().canPlaceAt(world, pos)) {
					TallPlantBlock.placeAt(world, Blocks.LILAC.getDefaultState(), pos, Block.NOTIFY_ALL);
					return true;
				}
			} else if (roll < 0.60f) {
				if (world.getBlockState(pos.up()).isAir() && Blocks.PEONY.getDefaultState().canPlaceAt(world, pos)) {
					TallPlantBlock.placeAt(world, Blocks.PEONY.getDefaultState(), pos, Block.NOTIFY_ALL);
					return true;
				}
			}
			Block flower = roll < 0.80f ? Blocks.ALLIUM : Registries.BLOCK.get(Identifier.of("fountain", "pink_daisy"));
			BlockState state = flower.getDefaultState();
			if (state.canPlaceAt(world, pos)) {
				world.setBlockState(pos, state);
				return true;
			}
		}
		return false;
	}
}
