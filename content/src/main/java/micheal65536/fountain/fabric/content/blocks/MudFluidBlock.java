package micheal65536.fountain.fabric.content.blocks;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidBlock;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.FlowableFluid;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldEvents;

public class MudFluidBlock extends FluidBlock {
	public MudFluidBlock(FlowableFluid fluid, AbstractBlock.Settings settings) {
		super(fluid, settings);
	}

	@Override
	public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
		// Mud slows down mobs and players that enter it (per Earth:Mud wiki)
		entity.slowMovement(state, new Vec3d(0.45, 0.5, 0.45));
		super.onEntityCollision(state, world, pos, entity);
	}

	@Override
	public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
		if (this.checkMudFluidInteractions(world, pos, state)) {
			super.onBlockAdded(state, world, pos, oldState, notify);
		}
	}

	@Override
	public void neighborUpdate(BlockState state, World world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
		if (this.checkMudFluidInteractions(world, pos, state)) {
			super.neighborUpdate(state, world, pos, sourceBlock, sourcePos, notify);
		}
	}

	private boolean checkMudFluidInteractions(World world, BlockPos pos, BlockState state) {
		for (Direction direction : Direction.values()) {
			BlockPos neighborPos = pos.offset(direction);
			if (world.getFluidState(neighborPos).isIn(FluidTags.LAVA)) {
				// Flowing lava + mud creates dirt (per Earth:Mud wiki)
				world.setBlockState(pos, Blocks.DIRT.getDefaultState());
				world.syncWorldEvent(WorldEvents.LAVA_EXTINGUISHED, pos, 0);
				return false;
			}
			if (world.getFluidState(neighborPos).isIn(FluidTags.WATER)) {
				// Water destroys mud source block
				world.setBlockState(pos, Blocks.WATER.getDefaultState());
				return false;
			}
		}
		return true;
	}
}
