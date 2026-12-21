package micheal65536.fountain.fabric.content.entities;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.AvoidSunlightGoal;
import net.minecraft.entity.ai.goal.EscapeSunlightGoal;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CluckshroomEntity extends ChickenVariantEntity {
	private int mushroomCooldown = 200;

	public CluckshroomEntity(EntityType<? extends ChickenEntity> entityType, World world) {
		super(entityType, world);
	}

	@Override
	protected void initGoals() {
		super.initGoals();
		// Cluckshrooms seek out shaded/dark areas (per Earth:Cluckshroom wiki)
		this.goalSelector.add(2, new AvoidSunlightGoal(this));
		this.goalSelector.add(3, new EscapeSunlightGoal(this, 1.1));
	}

	@Override
	protected int getNextAirUnderwater(int air) {
		// Per 0.8.0 changelog: Cluckshrooms no longer drown when entering water
		return air;
	}

	@Override
	public void tickMovement() {
		super.tickMovement();
		if (!this.getWorld().isClient && this.isAlive() && !this.isBaby() && this.isOnGround()) {
			if (this.mushroomCooldown > 0) {
				this.mushroomCooldown--;
			} else {
				BlockPos pos = this.getBlockPos();
				BlockState mushroomState = Blocks.RED_MUSHROOM.getDefaultState();
				if (this.getWorld().getBlockState(pos).isAir()
						&& this.getWorld().getBaseLightLevel(pos, 0) < 13
						&& mushroomState.canPlaceAt(this.getWorld(), pos)) {
					this.getWorld().setBlockState(pos, mushroomState);
					this.playSound(SoundEvent.of(Identifier.of("fountain", "entity.cluck_shroom.lay_mushroom")), 1.0f, 1.0f);
					this.mushroomCooldown = 200 + this.random.nextInt(200);
				} else {
					this.mushroomCooldown = 40;
				}
			}
		}
	}

	@Override
	protected RegistryKey<LootTable> getLootTableId() {
		return RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.of("fountain", "entities/chicken/cluck_shroom"));
	}
}
