package micheal65536.fountain.fabric.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.AbstractSkeletonEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

public class SkeletonWolfEntity extends WolfEntity implements Monster {
	private static final TrackedData<Boolean> HOWLING = DataTracker.registerData(SkeletonWolfEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

	private int howlCooldown = 100;
	private int howlDuration = 0;

	public SkeletonWolfEntity(EntityType<? extends WolfEntity> entityType, World world) {
		super(entityType, world);
	}

	public static DefaultAttributeContainer.Builder createSkeletonWolfAttributes() {
		// Per Earth:Skeleton Wolf wiki: 10 HP, 4 HP melee
		return WolfEntity.createWolfAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 10.0)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(HOWLING, false);
	}

	public boolean isHowling() {
		return this.dataTracker.get(HOWLING);
	}

	public void setHowling(boolean howling) {
		this.dataTracker.set(HOWLING, howling);
	}

	@Override
	protected void initGoals() {
		super.initGoals();
		// Undead: sinks in water (remove SwimGoal)
		this.goalSelector.clear(goal -> goal instanceof SwimGoal);
		// Hostile to players, Mob of Me, and Jumbo Rabbits; does n attack skeletons (per Earth:Skeleton Wolf wiki)
		this.targetSelector.clear(goal -> goal instanceof ActiveTargetGoal<?>);
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
		this.targetSelector.add(3, new ActiveTargetGoal<>(this, PersonaMobEntity.class, true));
		this.targetSelector.add(4, new ActiveTargetGoal<>(this, RabbitEntity.class, 10, true, false,
				rabbit -> Registries.ENTITY_TYPE.getId(rabbit.getType()).equals(new Identifier("genoa", "jumbo_rabbit"))));
	}

	@Override
	public ActionResult interactMob(PlayerEntity player, Hand hand) {
		// Untameable (per Earth:Skeleton Wolf wiki)
		return ActionResult.PASS;
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		if (this.howlDuration > 0) {
			this.howlDuration--;
			if (this.howlDuration == 0) {
				this.setHowling(false);
			}
		}

		if (this.getTarget() != null && this.getTarget().isAlive()) {
			if (this.howlCooldown > 0) {
				this.howlCooldown--;
			} else {
				this.performHowl();
				this.howlCooldown = 200;
			}
		}
	}

	private void performHowl() {
		// Per Earth:Skeleton Wolf wiki: howl empowers nearby skeleton-themed mobs with a damage boost (excluding itself)
		this.setHowling(true);
		this.howlDuration = 30;
		this.playSound(SoundEvent.of(Identifier.of("fountain", "entity.skeleton_wolf.howl")), 1.0f, 1.0f);

		Box area = this.getBoundingBox().expand(12.0);
		List<LivingEntity> nearby = this.getWorld().getEntitiesByClass(LivingEntity.class, area,
				e -> e != this && e.isAlive() && (e instanceof AbstractSkeletonEntity || e instanceof BoneSpiderEntity || e instanceof SkeletonWolfEntity));
		for (LivingEntity ally : nearby) {
			ally.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 160, 0));
		}
	}

	@Override
	protected RegistryKey<LootTable> getLootTableId() {
		return RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.of("fountain", "entities/wolf/skeleton_wolf"));
	}
}
