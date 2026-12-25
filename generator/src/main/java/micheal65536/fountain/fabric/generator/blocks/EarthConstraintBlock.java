package micheal65536.fountain.fabric.generator.blocks;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.EntityShapeContext;
import net.minecraft.block.OperatorBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

public class EarthConstraintBlock extends Block implements OperatorBlock {
	public static final ThreadLocal<Boolean> IGNORE_FOR_SIGHT = ThreadLocal.withInitial(() -> false);

	public EarthConstraintBlock() {
		super(AbstractBlock.Settings.create().nonOpaque().suffocates(((state, world, pos) -> false)).strength(-1.0f, 3600000.0f).pistonBehavior(PistonBehavior.BLOCK).allowsSpawning(Blocks::never));
	}

	protected EarthConstraintBlock(Settings settings) {
		super(settings);
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		if (IGNORE_FOR_SIGHT.get()) {
			return VoxelShapes.empty();
		}
		if (context instanceof EntityShapeContext entityContext && entityContext.getEntity() instanceof ProjectileEntity) {
			return VoxelShapes.empty();
		}
		return super.getCollisionShape(state, world, pos, context);
	}

	@Override
	public boolean isTransparent(BlockState state, BlockView world, BlockPos pos) {
		return true;
	}

	@Override
	public float getAmbientOcclusionLightLevel(BlockState state, BlockView world, BlockPos pos) {
		return 1.0f;
	}
}