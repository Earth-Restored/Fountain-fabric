package micheal65536.fountain.fabric.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

// Extends ChickenEntity directly (not ChickenVariantEntity) because Fancy Chickens lay eggs every 5-10 minutes (per Earth:Fancy Chicken wiki)
public class FancyChickenEntity extends ChickenEntity {
	public FancyChickenEntity(EntityType<? extends ChickenEntity> entityType, World world) {
		super(entityType, world);
	}

	@Override
	protected void initGoals() {
		super.initGoals();
		// Fancy chickens are scared of all variants of pigs (per Earth:Fancy Chicken wiki)
		this.goalSelector.add(2, new FleeEntityGoal<>(this, PigEntity.class, 6.0f, 1.0, 1.2));
	}

	@Override
	protected RegistryKey<LootTable> getLootTableId() {
		return RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.of("fountain", "entities/chicken/fancy_chicken"));
	}
}
