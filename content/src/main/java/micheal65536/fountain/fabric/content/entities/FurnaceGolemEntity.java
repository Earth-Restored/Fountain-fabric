package micheal65536.fountain.fabric.content.entities;

import net.minecraft.block.AbstractFireBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class FurnaceGolemEntity extends IronGolemEntity {
	private static final TrackedData<Boolean> AGGRAVATED = DataTracker.registerData(FurnaceGolemEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

	public FurnaceGolemEntity(EntityType<? extends IronGolemEntity> entityType, World world) {
		super(entityType, world);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(AGGRAVATED, false);
	}

	public boolean isAggravated() {
		return this.dataTracker.get(AGGRAVATED);
	}

	public void setAggravated(boolean aggravated) {
		this.dataTracker.set(AGGRAVATED, aggravated);
	}

	@Override
	public boolean isFireImmune() {
		return true;
	}

	@Override
	public boolean hurtByWater() {
		// Per Earth:Furnace Golem wiki: damaged by water
		return true;
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		boolean hasTarget = this.getTarget() != null && this.getTarget().isAlive();
		if (hasTarget != this.isAggravated()) {
			this.setAggravated(hasTarget);
			if (hasTarget) {
				this.playSound(SoundEvent.of(Identifier.of("fountain", "entity.furnace_golem.flame")), 1.0f, 1.0f);
			}
		}
	}

	@Override
	public boolean tryAttack(Entity target) {
		boolean hit = super.tryAttack(target);
		if (hit) {
			this.playSound(SoundEvent.of(Identifier.of("fountain", "entity.furnace_golem.attack")), 1.0f, 1.0f);
			// Chance to set target on fire
			if (this.random.nextFloat() < 0.7f) {
				target.setOnFireFor(5);
			}
			// Ignite surrounding blocks during combat
			if (!this.getWorld().isClient && this.random.nextFloat() < 0.5f) {
				BlockPos targetPos = target.getBlockPos();
				for (int i = 0; i < 3; i++) {
					BlockPos firePos = targetPos.add(this.random.nextInt(3) - 1, 0, this.random.nextInt(3) - 1);
					if (this.getWorld().getBlockState(firePos).isAir() && AbstractFireBlock.canPlaceAt(this.getWorld(), firePos, this.getHorizontalFacing())) {
						this.getWorld().setBlockState(firePos, AbstractFireBlock.getState(this.getWorld(), firePos));
						break;
					}
				}
			}
		}
		return hit;
	}

	@Override
	protected RegistryKey<LootTable> getLootTableId() {
		return RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.of("fountain", "entities/golem/furnace_golem"));
	}
}
