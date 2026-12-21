package micheal65536.fountain.fabric.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class MelonGolemEntity extends SnowGolemEntity {
	private static final TrackedData<Boolean> ATTACKING = DataTracker.registerData(MelonGolemEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

	private int burstRemaining = 0;
	private int burstDelay = 0;
	private LivingEntity burstTarget = null;

	public MelonGolemEntity(EntityType<? extends SnowGolemEntity> entityType, World world) {
		super(entityType, world);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(ATTACKING, false);
	}

	public boolean isAttacking() {
		return this.dataTracker.get(ATTACKING);
	}

	public void setAttacking(boolean attacking) {
		this.dataTracker.set(ATTACKING, attacking);
	}

	@Override
	protected void initGoals() {
		super.initGoals();
		// Replace target selector so Melon Golem is NOT hostile toward Tropical Slimes (per Earth:Melon Golem wiki)
		this.targetSelector.clear(goal -> goal instanceof ActiveTargetGoal<?>);
		this.targetSelector.add(1, new ActiveTargetGoal<>(this, MobEntity.class, 10, true, false,
				entity -> entity instanceof Monster && !(entity instanceof TropicalSlimeEntity)));
	}

	@Override
	public boolean isShearable() {
		// Per Earth:Melon Golem wiki: melon head cannot be snipped off with shears
		return false;
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		// Hop around when moving (per Earth:Melon Golem wiki)
		if (this.isOnGround() && this.getVelocity().horizontalLengthSquared() > 1.0E-4 && this.random.nextInt(8) == 0) {
			this.getJumpControl().setActive();
		}

		// Fire remaining seeds in 4-shot burst
		if (this.burstRemaining > 0) {
			if (this.burstDelay > 0) {
				this.burstDelay--;
			} else {
				if (this.burstTarget != null && this.burstTarget.isAlive()) {
					this.fireSingleSeed(this.burstTarget);
					this.burstRemaining--;
					this.burstDelay = 3;
				} else {
					this.burstRemaining = 0;
				}
				if (this.burstRemaining == 0) {
					this.setAttacking(false);
					this.burstTarget = null;
				}
			}
		}
	}

	@Override
	public void shootAt(LivingEntity target, float pullProgress) {
		// Burst of 4 melon seed projectiles (per Earth:Melon Golem wiki)
		this.setAttacking(true);
		this.burstTarget = target;
		this.fireSingleSeed(target);
		this.burstRemaining = 3;
		this.burstDelay = 3;
	}

	@SuppressWarnings("unchecked")
	private void fireSingleSeed(LivingEntity target) {
		EntityType<MelonSeedProjectileEntity> seedType = (EntityType<MelonSeedProjectileEntity>) Registries.ENTITY_TYPE.get(new Identifier("genoa", "melon_seed_projectile"));
		MelonSeedProjectileEntity seed = new MelonSeedProjectileEntity(seedType, this.getWorld(), this);
		double dx = target.getX() - this.getX();
		double dy = target.getEyeY() - 1.1 - seed.getY();
		double dz = target.getZ() - this.getZ();
		double horizDist = Math.sqrt(dx * dx + dz * dz) * 0.2;
		seed.setVelocity(dx, dy + horizDist, dz, 1.6f, 8.0f);
		this.playSound(SoundEvent.of(Identifier.of("fountain", "entity.melon_golem.spit")), 1.0f, 0.4f / (this.getRandom().nextFloat() * 0.4f + 0.8f));
		this.getWorld().spawnEntity(seed);
	}

	@Override
	protected RegistryKey<LootTable> getLootTableId() {
		return RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.of("fountain", "entities/golem/melon_golem"));
	}
}
