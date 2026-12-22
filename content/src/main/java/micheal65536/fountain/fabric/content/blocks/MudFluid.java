package micheal65536.fountain.fabric.content.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.fluid.FlowableFluid;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.state.StateManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public abstract class MudFluid extends FlowableFluid {
	@Override
	public Fluid getFlowing() {
		return Registries.FLUID.get(new Identifier("fountain", "flowing_mud"));
	}

	@Override
	public Fluid getStill() {
		return Registries.FLUID.get(new Identifier("fountain", "mud"));
	}

	@Override
	public boolean matchesType(Fluid fluid) {
		return fluid == this.getStill() || fluid == this.getFlowing();
	}

	@Override
	protected boolean isInfinite(World world) {
		return false;
	}

	@Override
	protected void beforeBreakingBlock(WorldAccess world, BlockPos pos, BlockState state) {
		BlockEntity blockEntity = state.hasBlockEntity() ? world.getBlockEntity(pos) : null;
		Block.dropStacks(state, world, pos, blockEntity);
	}

	@Override
	protected int getFlowSpeed(WorldView world) {
		return 1;
	}

	@Override
	protected int getLevelDecreasePerBlock(WorldView world) {
		// Source (level 8) flows 1 block outward to level 1 and stops (per Earth:Mud wiki)
		return 7;
	}

	@Override
	public Item getBucketItem() {
		return Registries.ITEM.get(new Identifier("fountain", "mud_bucket"));
	}

	@Override
	protected boolean canBeReplacedWith(FluidState state, BlockView world, BlockPos pos, Fluid fluid, Direction direction) {
		// Water flows over mud and destroys the mud source block
		return fluid.isIn(FluidTags.WATER);
	}

	@Override
	protected void flow(WorldAccess world, BlockPos pos, BlockState state, Direction direction, FluidState fluidState) {
		// Water always wins over mud; never flow mud into existing water or skim horizontally on top of water
		if (world.getFluidState(pos).isIn(FluidTags.WATER)) {
			return;
		}
		if (direction.getAxis().isHorizontal() && world.getFluidState(pos.down()).isIn(FluidTags.WATER)) {
			return;
		}
		super.flow(world, pos, state, direction, fluidState);
	}

	@Override
	public int getTickRate(WorldView world) {
		// Slow flow speed, similar to lava
		return 30;
	}

	@Override
	protected float getBlastResistance() {
		return 100.0f;
	}

	@Override
	protected BlockState toBlockState(FluidState state) {
		return Registries.BLOCK.get(new Identifier("fountain", "mud")).getDefaultState().with(FluidBlock.LEVEL, getBlockStateLevel(state));
	}

	public static class Flowing extends MudFluid {
		@Override
		protected void appendProperties(StateManager.Builder<Fluid, FluidState> builder) {
			super.appendProperties(builder);
			builder.add(LEVEL);
		}

		@Override
		public int getLevel(FluidState state) {
			return state.get(LEVEL);
		}

		@Override
		public boolean isStill(FluidState state) {
			return false;
		}
	}

	public static class Still extends MudFluid {
		@Override
		public int getLevel(FluidState state) {
			return 8;
		}

		@Override
		public boolean isStill(FluidState state) {
			return true;
		}
	}
}
