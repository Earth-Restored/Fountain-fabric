package micheal65536.fountain.fabric.content.blocks;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.util.DyeColor;

public class RainbowBedBlock extends BedBlock {
	public RainbowBedBlock(AbstractBlock.Settings settings) {
		super(DyeColor.RED, settings);
	}

	@Override
	public BlockRenderType getRenderType(BlockState state) {
		// Vanilla BedBlock returns ENTITYBLOCK_ANIMATED, which requires vanilla BlockEntityType.BED.
		// Return MODEL so Rainbow Bed renders via its blockstate/JSON models in Java and MeshGenerator.
		return BlockRenderType.MODEL;
	}
}
