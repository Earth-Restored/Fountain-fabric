package micheal65536.fountain.fabric.content.entities;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.MoveToTargetPosGoal;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class MuddyPigEntity extends PigEntity {
	public static final byte STATE_IDLE = 0;
	public static final byte STATE_SEEK_MUD = 1;
	public static final byte STATE_HOP_INTO_MUD = 2;
	public static final byte STATE_ROLLING = 3;
	public static final byte STATE_CELEBRATING = 4;

	private static final TrackedData<Boolean> DRIED = DataTracker.registerData(MuddyPigEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
	private static final TrackedData<Byte> MUD_STATE = DataTracker.registerData(MuddyPigEntity.class, TrackedDataHandlerRegistry.BYTE);

	private int rollTicks = 0;
	private int celebrateTicks = 0;

	public MuddyPigEntity(EntityType<? extends PigEntity> entityType, World world) {
		super(entityType, world);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(DRIED, false);
		builder.add(MUD_STATE, STATE_IDLE);
	}

	@Override
	protected void initGoals() {
		super.initGoals();
		this.goalSelector.add(3, new SeekMudGoal(this, 1.15, 16));
	}

	public boolean isDried() {
		return this.dataTracker.get(DRIED);
	}

	public void setDried(boolean dried) {
		this.dataTracker.set(DRIED, dried);
	}

	public byte getMudState() {
		return this.dataTracker.get(MUD_STATE);
	}

	public void setMudState(byte state) {
		this.dataTracker.set(MUD_STATE, state);
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putBoolean("Dried", this.isDried());
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		this.setDried(nbt.getBoolean("Dried"));
	}

	@Override
	protected void mobTick() {
		super.mobTick();

		// Water or rain washes mud off -> becomes Dried Muddy Pig
		if (!this.isDried() && this.isWet()) {
			this.setDried(true);
			this.setMudState(STATE_IDLE);
			this.rollTicks = 0;
		}

		// Celebration hop timer after becoming muddy
		if (this.celebrateTicks > 0) {
			this.celebrateTicks--;
			if (this.celebrateTicks == 0 && this.getMudState() == STATE_CELEBRATING) {
				this.setMudState(STATE_IDLE);
			}
			return;
		}

		// Rolling/wallowing in mud block when dried
		Block mudBlock = Registries.BLOCK.get(new Identifier("fountain", "mud"));
		boolean inMud = this.getWorld().getBlockState(this.getBlockPos()).isOf(mudBlock)
				|| this.getWorld().getBlockState(this.getBlockPos().down()).isOf(mudBlock);
		if (this.isDried() && inMud) {
			if (this.rollTicks == 0) {
				this.setMudState(STATE_ROLLING);
				this.playSound(SoundEvent.of(Identifier.of("fountain", "entity.mud_pig.wallow")), 1.0f, 1.0f);
			}
			this.rollTicks++;
			if (this.rollTicks >= 40) {
				this.rollTicks = 0;
				this.setDried(false);
				this.setMudState(STATE_CELEBRATING);
				this.celebrateTicks = 20;
				this.getJumpControl().setActive();
				this.playSound(SoundEvent.of(Identifier.of("fountain", "entity.mud_pig.bloom")), 1.0f, 1.0f);
			}
		} else if (this.rollTicks > 0) {
			this.rollTicks = 0;
			if (this.getMudState() == STATE_ROLLING) {
				this.setMudState(STATE_IDLE);
			}
		}
	}

	private static class SeekMudGoal extends MoveToTargetPosGoal {
		private final MuddyPigEntity pig;

		public SeekMudGoal(MuddyPigEntity pig, double speed, int range) {
			super(pig, speed, range);
			this.pig = pig;
		}

		private boolean isInMud() {
			Block mudBlock = Registries.BLOCK.get(new Identifier("fountain", "mud"));
			return this.pig.getWorld().getBlockState(this.pig.getBlockPos()).isOf(mudBlock)
					|| this.pig.getWorld().getBlockState(this.pig.getBlockPos().down()).isOf(mudBlock);
		}

		@Override
		public boolean canStart() {
			return !this.isInMud() && this.pig.getMudState() != STATE_ROLLING && super.canStart();
		}

		@Override
		public boolean shouldContinue() {
			return !this.isInMud() && this.pig.getMudState() != STATE_ROLLING && super.shouldContinue();
		}

		@Override
		public void start() {
			super.start();
			this.pig.setMudState(STATE_SEEK_MUD);
		}

		@Override
		public void stop() {
			super.stop();
			if (this.pig.getMudState() == STATE_SEEK_MUD || this.pig.getMudState() == STATE_HOP_INTO_MUD) {
				this.pig.setMudState(STATE_IDLE);
			}
		}

		@Override
		public double getDesiredDistanceToTarget() {
			return 2.0;
		}

		@Override
		public void tick() {
			super.tick();
			double targetX = this.targetPos.getX() + 0.5;
			double targetY = this.targetPos.getY();
			double targetZ = this.targetPos.getZ() + 0.5;
			double dx = targetX - this.pig.getX();
			double dz = targetZ - this.pig.getZ();
			double horizDistSq = dx * dx + dz * dz;
			if (this.hasReached() || horizDistSq <= 4.0) {
				this.pig.getMoveControl().moveTo(targetX, targetY, targetZ, this.speed);
				if (horizDistSq > 0.25 && this.pig.isOnGround()) {
					this.pig.setMudState(STATE_HOP_INTO_MUD);
					double dist = Math.sqrt(horizDistSq);
					this.pig.addVelocity((dx / dist) * 0.22, 0.36, (dz / dist) * 0.22);
				}
			}
		}

		@Override
		protected boolean isTargetPos(WorldView world, BlockPos pos) {
			Block mudBlock = Registries.BLOCK.get(new Identifier("fountain", "mud"));
			return world.getBlockState(pos).isOf(mudBlock);
		}
	}
}
