package micheal65536.fountain.fabric.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class LobberZombieEntity extends ZombieEntity implements RangedAttackMob {
	public LobberZombieEntity(EntityType<? extends ZombieEntity> entityType, World world) {
		super(entityType, world);
	}

	@Override
	protected void initCustomGoals() {
		super.initCustomGoals();
		this.goalSelector.add(2, new ProjectileAttackGoal(this, 1.0, 40, 12.0f));
		this.targetSelector.add(3, new ActiveTargetGoal<>(this, PersonaMobEntity.class, true));
		this.targetSelector.add(3, new ActiveTargetGoal<>(this, SnowGolemEntity.class, true));
	}

	@Override
	@SuppressWarnings("unchecked")
	public void shootAt(LivingEntity target, float pullProgress) {
		EntityType<RottenFleshProjectileEntity> projType = (EntityType<RottenFleshProjectileEntity>) Registries.ENTITY_TYPE.get(new Identifier("genoa", "rotten_flesh_projectile"));
		RottenFleshProjectileEntity proj = new RottenFleshProjectileEntity(projType, this.getWorld(), this);
		double dx = target.getX() - this.getX();
		double dy = target.getBodyY(0.3333333333333333) - proj.getY();
		double dz = target.getZ() - this.getZ();
		double horizDist = Math.sqrt(dx * dx + dz * dz);
		proj.setVelocity(dx, dy + horizDist * 0.2, dz, 1.3f, 8.0f);
		this.playSound(SoundEvent.of(Identifier.of("fountain", "entity.lobber_zombie.throw")), 1.0f, 1.0f);
		this.getWorld().spawnEntity(proj);
	}
}
