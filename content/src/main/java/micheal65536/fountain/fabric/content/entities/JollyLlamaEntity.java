package micheal65536.fountain.fabric.content.entities;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.MoveToTargetPosGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class JollyLlamaEntity extends LlamaEntity {
	public static final byte STATE_IDLE = 0;
	public static final byte STATE_FERN_DETECTED = 1;
	public static final byte STATE_GRAZING = 2;
	public static final byte STATE_PRANCING = 3;

	private static final TrackedData<Byte> JOLLY_STATE = DataTracker.registerData(JollyLlamaEntity.class, TrackedDataHandlerRegistry.BYTE);

	private int pranceTicks = 0;

	public JollyLlamaEntity(EntityType<? extends LlamaEntity> entityType, World world) {
		super(entityType, world);
	}

	public static DefaultAttributeContainer.Builder createJollyLlamaAttributes() {
		return LlamaEntity.createLlamaAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 15.0);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(JOLLY_STATE, STATE_IDLE);
	}

	public byte getJollyState() {
		return this.dataTracker.get(JOLLY_STATE);
	}

	public void setJollyState(byte state) {
		this.dataTracker.set(JOLLY_STATE, state);
	}

	@Override
	protected void initGoals() {
		super.initGoals();
		this.goalSelector.add(3, new SeekAndEatFernGoal(this, 1.1, 10));
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		if (this.pranceTicks > 0) {
			this.pranceTicks--;
			if (this.isOnGround() && this.pranceTicks % 12 == 0) {
				this.getJumpControl().setActive();
				this.playSound(SoundEvent.of(Identifier.of("fountain", "entity.jolly_llama.bell")), 1.0f, 1.0f);
			}
			if (this.pranceTicks == 0 && this.getJollyState() == STATE_PRANCING) {
				this.setJollyState(STATE_IDLE);
			}
		}
	}

	private void startPrancing() {
		this.pranceTicks = 60;
		this.setJollyState(STATE_PRANCING);
		this.playSound(SoundEvent.of(Identifier.of("fountain", "entity.jolly_llama.prance")), 1.0f, 1.0f);
	}

	private static class SeekAndEatFernGoal extends MoveToTargetPosGoal {
		private final JollyLlamaEntity llama;
		private int eatTicks = 0;

		public SeekAndEatFernGoal(JollyLlamaEntity llama, double speed, int range) {
			super(llama, speed, range);
			this.llama = llama;
		}

		@Override
		public boolean canStart() {
			return this.llama.pranceTicks == 0 && super.canStart();
		}

		@Override
		public boolean shouldContinue() {
			return this.llama.pranceTicks == 0 && super.shouldContinue();
		}

		@Override
		public void start() {
			super.start();
			this.eatTicks = 0;
			this.llama.setJollyState(STATE_FERN_DETECTED);
			this.llama.playSound(SoundEvent.of(Identifier.of("fountain", "entity.jolly_llama.detect_fern")), 1.0f, 1.0f);
		}

		@Override
		public void stop() {
			super.stop();
			if (this.llama.getJollyState() != STATE_PRANCING) {
				this.llama.setJollyState(STATE_IDLE);
			}
		}

		@Override
		public void tick() {
			super.tick();
			if (this.hasReached()) {
				if (this.eatTicks == 0) {
					this.llama.setJollyState(STATE_GRAZING);
					this.llama.playSound(SoundEvent.of(Identifier.of("fountain", "entity.jolly_llama.eat")), 1.0f, 1.0f);
				}
				this.eatTicks++;
				if (this.eatTicks >= 20) {
					BlockPos pos = this.targetPos;
					if (this.isTargetPos(this.llama.getWorld(), pos)) {
						this.llama.getWorld().breakBlock(pos, false);
						this.llama.startPrancing();
					}
					this.eatTicks = 0;
				}
			}
		}

		@Override
		protected boolean isTargetPos(WorldView world, BlockPos pos) {
			BlockState state = world.getBlockState(pos);
			return state.isOf(Blocks.FERN) || state.isOf(Blocks.LARGE_FERN);
		}
	}
}
