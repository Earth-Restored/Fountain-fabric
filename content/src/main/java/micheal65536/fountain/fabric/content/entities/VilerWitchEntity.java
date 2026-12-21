package micheal65536.fountain.fabric.content.entities;

import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class VilerWitchEntity extends WitchEntity {
	private boolean drankInvisibility = false;

	public VilerWitchEntity(EntityType<? extends WitchEntity> entityType, World world) {
		super(entityType, world);
	}

	public static DefaultAttributeContainer.Builder createVilerWitchAttributes() {
		// Per Earth:Viler Witch wiki: 30 HP
		return WitchEntity.createWitchAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0);
	}

	@Override
	public boolean canHaveStatusEffect(StatusEffectInstance effect) {
		// Immune to Poison (per Earth:Viler Witch wiki)
		if (effect.getEffectType() == StatusEffects.POISON) {
			return false;
		}
		return super.canHaveStatusEffect(effect);
	}

	@Override
	public boolean isInvulnerableTo(DamageSource damageSource) {
		// Immune to Harming potion (magic) damage (per Earth:Viler Witch wiki)
		if (damageSource.isOf(DamageTypes.MAGIC) || damageSource.isOf(DamageTypes.INDIRECT_MAGIC)) {
			return true;
		}
		return super.isInvulnerableTo(damageSource);
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		// Usually drinks an invisibility potion before attacking
		if (this.getTarget() != null && !this.drankInvisibility && !this.hasStatusEffect(StatusEffects.INVISIBILITY)) {
			this.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 200, 0));
			this.playSound(SoundEvents.ENTITY_WITCH_DRINK, 1.0f, 1.0f);
			this.drankInvisibility = true;
		} else if (this.getTarget() == null) {
			this.drankInvisibility = false;
		}
	}

	@Override
	public void shootAt(LivingEntity target, float pullProgress) {
		if (this.isDrinking()) {
			return;
		}
		Vec3d velocity = target.getVelocity();
		double dx = target.getX() + velocity.x - this.getX();
		double dy = target.getEyeY() - 1.1 - this.getY();
		double dz = target.getZ() + velocity.z - this.getZ();
		double horizDist = Math.sqrt(dx * dx + dz * dz);

		// Per Earth:Viler Witch wiki: throws Lingering Potions of Harming and Poison
		RegistryEntry<Potion> potion = (!target.hasStatusEffect(StatusEffects.POISON) && this.random.nextFloat() < 0.5f)
				? Potions.POISON
				: Potions.HARMING;

		PotionEntity potionEntity = new PotionEntity(this.getWorld(), this);
		potionEntity.setItem(PotionContentsComponent.createStack(Items.LINGERING_POTION, potion));
		potionEntity.setPitch(potionEntity.getPitch() + 20.0f);
		potionEntity.setVelocity(dx, dy + horizDist * 0.2, dz, 0.75f, 8.0f);
		if (!this.isSilent()) {
			this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_WITCH_THROW, this.getSoundCategory(), 1.0f, 0.8f + this.random.nextFloat() * 0.4f);
		}
		this.getWorld().spawnEntity(potionEntity);
	}

	@Override
	protected RegistryKey<LootTable> getLootTableId() {
		return RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.of("fountain", "entities/witch/viler_witch"));
	}
}
