package micheal65536.fountain.fabric.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class TropicalSlimeEntity extends SlimeEntity {
	public TropicalSlimeEntity(EntityType<? extends TropicalSlimeEntity> entityType, World world) {
		super(entityType, world);
	}

	public static DefaultAttributeContainer.Builder createTropicalSlimeAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 16.0)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 2.0);
	}

	@Override
	protected void initGoals() {
		super.initGoals();
		// Passive until attacked: remove vanilla slime ActiveTargetGoals
		this.targetSelector.clear(goal -> goal instanceof ActiveTargetGoal<?>);
	}

	@Override
	public void setSize(int size, boolean heal) {
		super.setSize(2, heal);
		if (this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH) != null) {
			this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(16.0);
		}
		if (this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE) != null) {
			this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(2.0);
		}
		if (heal) {
			this.setHealth(this.getMaxHealth());
		}
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		boolean damaged = super.damage(source, amount);
		if (damaged && !this.getWorld().isClient && source.getAttacker() instanceof LivingEntity attacker) {
			if (!(attacker instanceof PlayerEntity player) || (!player.isCreative() && !player.isSpectator())) {
				this.setTarget(attacker);
			}
		}
		return damaged;
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		LivingEntity target = this.getTarget();
		if (target != null && (!target.isAlive() || (target instanceof PlayerEntity player && (player.isCreative() || player.isSpectator())) || this.squaredDistanceTo(target) > 256.0)) {
			this.setTarget(null);
		}
	}

	@Override
	protected boolean canAttack() {
		return this.getTarget() != null && super.canAttack();
	}

	@Override
	public void onPlayerCollision(PlayerEntity player) {
		if (this.getTarget() == player) {
			super.onPlayerCollision(player);
		}
	}

	@Override
	protected RegistryKey<LootTable> getLootTableId() {
		return RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.of("fountain", "entities/slime/tropical_slime"));
	}
}
