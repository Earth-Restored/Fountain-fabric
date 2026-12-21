package micheal65536.fountain.fabric.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class BoneSpiderEntity extends SpiderEntity implements RangedAttackMob {
	public BoneSpiderEntity(EntityType<? extends SpiderEntity> entityType, World world) {
		super(entityType, world);
	}

	public static DefaultAttributeContainer.Builder createBoneSpiderAttributes() {
		// Per Earth:Bone Spider wiki: 32 HP, 3 HP melee
		return SpiderEntity.createSpiderAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 32.0)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3.0);
	}

	@Override
	protected void initGoals() {
		super.initGoals();
		this.goalSelector.add(3, new ProjectileAttackGoal(this, 1.0, 40, 14.0f));
		// Always hostile to players, golems, and Mob of Me (per Earth:Bone Spider wiki)
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
		this.targetSelector.add(3, new ActiveTargetGoal<>(this, IronGolemEntity.class, true));
		this.targetSelector.add(3, new ActiveTargetGoal<>(this, SnowGolemEntity.class, true));
		this.targetSelector.add(3, new ActiveTargetGoal<>(this, PersonaMobEntity.class, true));
	}

	@Override
	@SuppressWarnings("unchecked")
	public void shootAt(LivingEntity target, float pullProgress) {
		EntityType<BoneShardProjectileEntity> shardType = (EntityType<BoneShardProjectileEntity>) Registries.ENTITY_TYPE.get(new Identifier("genoa", "bone_shard"));
		BoneShardProjectileEntity shard = new BoneShardProjectileEntity(shardType, this.getWorld(), this);
		double dx = target.getX() - this.getX();
		double dy = target.getBodyY(0.3333333333333333) - shard.getY();
		double dz = target.getZ() - this.getZ();
		double horizDist = Math.sqrt(dx * dx + dz * dz);
		shard.setVelocity(dx, dy + horizDist * 0.2, dz, 1.5f, 6.0f);
		this.playSound(SoundEvent.of(Identifier.of("fountain", "entity.bone_spider.spit")), 1.0f, 1.0f);
		this.getWorld().spawnEntity(shard);
	}

	@Override
	protected RegistryKey<LootTable> getLootTableId() {
		return RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.of("fountain", "entities/spider/bone_spider"));
	}
}
