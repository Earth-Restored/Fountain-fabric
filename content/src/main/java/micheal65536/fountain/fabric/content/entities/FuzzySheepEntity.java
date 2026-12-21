package micheal65536.fountain.fabric.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.DyeColor;
import net.minecraft.world.World;

public class FuzzySheepEntity extends SheepVariantEntity {
	public FuzzySheepEntity(EntityType<? extends SheepEntity> entityType, World world) {
		super(entityType, world, true, DyeColor.WHITE);
	}

	@Override
	public void sheared(SoundCategory shearedSoundCategory) {
		this.getWorld().playSoundFromEntity(null, this, SoundEvents.ENTITY_SHEEP_SHEAR, shearedSoundCategory, 1.0f, 1.0f);
		this.setSheared(true);

		// Per Earth:Fuzzy Sheep wiki: drops 1-6 White Wool when sheared
		int count = 1 + this.random.nextInt(6);
		for (int i = 0; i < count; i++) {
			ItemEntity itemEntity = this.dropItem(Items.WHITE_WOOL, 1);
			if (itemEntity != null) {
				itemEntity.setVelocity(itemEntity.getVelocity().add(
						(this.random.nextFloat() - this.random.nextFloat()) * 0.1f,
						this.random.nextFloat() * 0.05f,
						(this.random.nextFloat() - this.random.nextFloat()) * 0.1f));
			}
		}
	}
}
