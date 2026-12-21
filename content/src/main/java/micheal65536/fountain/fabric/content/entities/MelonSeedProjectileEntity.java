package micheal65536.fountain.fabric.content.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class MelonSeedProjectileEntity extends ThrownItemEntity {
	public MelonSeedProjectileEntity(EntityType<? extends ThrownItemEntity> entityType, World world) {
		super(entityType, world);
	}

	public MelonSeedProjectileEntity(EntityType<? extends ThrownItemEntity> entityType, World world, LivingEntity owner) {
		super(entityType, owner, world);
	}

	@Override
	protected Item getDefaultItem() {
		return Items.MELON_SEEDS;
	}

	@Override
	protected void onEntityHit(EntityHitResult entityHitResult) {
		super.onEntityHit(entityHitResult);
		Entity target = entityHitResult.getEntity();
		// Per Earth:Melon Golem wiki: 1 HP projectile damage with reduced knockback
		target.damage(this.getDamageSources().thrown(this, this.getOwner()), 1.0f);
		target.setVelocity(target.getVelocity().multiply(0.3, 1.0, 0.3));
		this.playSound(SoundEvent.of(Identifier.of("fountain", "entity.melon_golem.seed")), 1.0f, 1.0f);
	}

	@Override
	protected void onCollision(HitResult hitResult) {
		super.onCollision(hitResult);
		if (!this.getWorld().isClient) {
			this.discard();
		}
	}
}
