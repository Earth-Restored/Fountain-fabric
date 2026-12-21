package micheal65536.fountain.fabric.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.SpiderNavigation;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.world.World;

public class BoulderingZombieEntity extends ZombieEntity {
	private static final TrackedData<Byte> CLIMBING_FLAGS = DataTracker.registerData(BoulderingZombieEntity.class, TrackedDataHandlerRegistry.BYTE);

	public BoulderingZombieEntity(EntityType<? extends ZombieEntity> entityType, World world) {
		super(entityType, world);
	}

	@Override
	protected EntityNavigation createNavigation(World world) {
		// Spider-like wall climbing navigation (per Earth:Bouldering Zombie wiki)
		return new SpiderNavigation(this, world);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(CLIMBING_FLAGS, (byte) 0);
	}

	@Override
	protected void initCustomGoals() {
		super.initCustomGoals();
		this.targetSelector.add(3, new ActiveTargetGoal<>(this, PersonaMobEntity.class, true));
		this.targetSelector.add(3, new ActiveTargetGoal<>(this, SnowGolemEntity.class, true));
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.getWorld().isClient) {
			boolean shouldClimb = this.horizontalCollision && (this.getTarget() == null || this.getTarget().getY() >= this.getY() - 0.5);
			this.setClimbingWall(shouldClimb);
		}
	}

	@Override
	public boolean isClimbing() {
		return this.isClimbingWall();
	}

	public boolean isClimbingWall() {
		return (this.dataTracker.get(CLIMBING_FLAGS) & 1) != 0;
	}

	public void setClimbingWall(boolean climbing) {
		byte flags = this.dataTracker.get(CLIMBING_FLAGS);
		flags = climbing ? (byte) (flags | 1) : (byte) (flags & ~1);
		this.dataTracker.set(CLIMBING_FLAGS, flags);
	}
}
