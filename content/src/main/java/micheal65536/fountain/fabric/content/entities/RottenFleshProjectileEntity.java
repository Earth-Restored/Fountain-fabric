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

public class RottenFleshProjectileEntity extends ThrownItemEntity {
	public RottenFleshProjectileEntity(EntityType<? extends ThrownItemEntity> entityType, World world) {
		super(entityType, world);
	}

	public RottenFleshProjectileEntity(EntityType<? extends ThrownItemEntity> entityType, World world, LivingEntity owner) {
		super(entityType, owner, world);
	}

	@Override
	protected Item getDefaultItem() {
		return Items.ROTTEN_FLESH;
	}

	@Override
	protected void onEntityHit(EntityHitResult entityHitResult) {
		super.onEntityHit(entityHitResult);
		Entity target = entityHitResult.getEntity();
		// Per Earth:Lobber Zombie wiki: 1 HP projectile damage
		target.damage(this.getDamageSources().thrown(this, this.getOwner()), 1.0f);
		this.playSound(SoundEvent.of(Identifier.of("fountain", "entity.lobber_zombie.projectile")), 1.0f, 1.0f);
	}

	@Override
	protected void onCollision(HitResult hitResult) {
		super.onCollision(hitResult);
		if (!this.getWorld().isClient) {
			this.discard();
		}
	}
}
