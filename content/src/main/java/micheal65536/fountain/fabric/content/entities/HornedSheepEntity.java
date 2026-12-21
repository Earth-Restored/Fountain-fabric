package micheal65536.fountain.fabric.content.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.EnumSet;

public class HornedSheepEntity extends SheepVariantEntity {
	public static final byte RAM_IDLE = 0;
	public static final byte RAM_PREPARE = 1;
	public static final byte RAM_CHARGING = 2;

	private static final TrackedData<Byte> RAM_STATE = DataTracker.registerData(HornedSheepEntity.class, TrackedDataHandlerRegistry.BYTE);

	public HornedSheepEntity(EntityType<? extends SheepEntity> entityType, World world) {
		// Dyeable & shearable (per Earth:Horned Sheep wiki)
		super(entityType, world, true, null);
	}

	public static DefaultAttributeContainer.Builder createHornedSheepAttributes() {
		return SheepEntity.createSheepAttributes()
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3.0)
				.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 1.0);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(RAM_STATE, RAM_IDLE);
	}

	public byte getRamState() {
		return this.dataTracker.get(RAM_STATE);
	}

	public void setRamState(byte state) {
		this.dataTracker.set(RAM_STATE, state);
	}

	@Override
	protected void initGoals() {
		super.initGoals();
		// Remove EscapeDangerGoal so Horned Sheep retaliates instead of fleeing when hit
		this.goalSelector.clear(goal -> goal instanceof EscapeDangerGoal);
		this.goalSelector.add(2, new RamAttackGoal(this));

		this.targetSelector.add(1, new RevengeGoal(this));
		// Per Earth:Horned Sheep wiki: adult horned sheep may target Mob of Me or another horned sheep unprovoked
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PersonaMobEntity.class, 40, true, false, target -> !this.isBaby()));
		this.targetSelector.add(3, new ActiveTargetGoal<>(this, HornedSheepEntity.class, 120, true, false, target -> !this.isBaby() && target != this && !target.isBaby()));
	}

	@Override
	public boolean tryAttack(Entity target) {
		boolean hit = super.tryAttack(target);
		if (hit) {
			this.playSound(SoundEvent.of(Identifier.of("fountain", "entity.horned_sheep.ram")), 1.0f, 1.0f);
			if (target instanceof LivingEntity living) {
				Vec3d push = target.getPos().subtract(this.getPos()).normalize().multiply(0.8);
				living.addVelocity(push.x, 0.35, push.z);
			}
		}
		return hit;
	}

	@Override
	public RegistryKey<LootTable> getLootTableId() {
		// Drops Horn only when wearing full coat of wool (unshorn)
		if (!this.isSheared()) {
			return RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.of("fountain", "entities/sheep/horned_sheep"));
		}
		return super.getLootTableId();
	}

	private static class RamAttackGoal extends Goal {
		private final HornedSheepEntity sheep;
		private int prepTicks = 0;
		private int attackCooldown = 0;

		public RamAttackGoal(HornedSheepEntity sheep) {
			this.sheep = sheep;
			this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
		}

		@Override
		public boolean canStart() {
			LivingEntity target = this.sheep.getTarget();
			return target != null && target.isAlive() && !this.sheep.isBaby();
		}

		@Override
		public boolean shouldContinue() {
			LivingEntity target = this.sheep.getTarget();
			return target != null && target.isAlive() && this.sheep.squaredDistanceTo(target) < 256.0;
		}

		@Override
		public void start() {
			this.prepTicks = 20;
			this.attackCooldown = 0;
			this.sheep.setRamState(RAM_PREPARE);
			this.sheep.playSound(SoundEvent.of(Identifier.of("fountain", "entity.horned_sheep.prep")), 1.0f, 1.0f);
		}

		@Override
		public void stop() {
			this.sheep.setRamState(RAM_IDLE);
			this.sheep.getNavigation().stop();
		}

		@Override
		public void tick() {
			LivingEntity target = this.sheep.getTarget();
			if (target == null) {
				return;
			}
			this.sheep.getLookControl().lookAt(target, 30.0f, 30.0f);

			if (this.prepTicks > 0) {
				this.sheep.getNavigation().stop();
				this.prepTicks--;
				if (this.prepTicks == 0) {
					this.sheep.setRamState(RAM_CHARGING);
					this.sheep.playSound(SoundEvent.of(Identifier.of("fountain", "entity.horned_sheep.charge")), 1.0f, 1.0f);
				}
				return;
			}

			if (this.attackCooldown > 0) {
				this.attackCooldown--;
			}

			this.sheep.getNavigation().startMovingTo(target, 1.45);
			double reachSq = this.sheep.getWidth() * 2.0f * this.sheep.getWidth() * 2.0f + target.getWidth();
			if (this.sheep.squaredDistanceTo(target) <= reachSq && this.attackCooldown == 0) {
				this.sheep.tryAttack(target);
				this.attackCooldown = 25;
				this.prepTicks = 15;
				this.sheep.setRamState(RAM_PREPARE);
			}
		}
	}
}
