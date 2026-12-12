package nadiendev.certusquartzreforged.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockState;

public class ChargedOreBlock extends DropExperienceBlock {
    public ChargedOreBlock(Properties properties, IntProvider xpRange) {
        super(properties, xpRange);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        Direction direction = Direction.getRandom(random);
        BlockPos neighbor = pos.relative(direction);
        if (level.getBlockState(neighbor).isSolidRender(level, neighbor)) {
            return;
        }
        Direction.Axis axis = direction.getAxis();
        double x = axis == Direction.Axis.X ? 0.5 + 0.55 * direction.getStepX() : random.nextDouble();
        double y = axis == Direction.Axis.Y ? 0.5 + 0.55 * direction.getStepY() : random.nextDouble();
        double z = axis == Direction.Axis.Z ? 0.5 + 0.55 * direction.getStepZ() : random.nextDouble();
        level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + x, pos.getY() + y, pos.getZ() + z, 0.0, 0.0, 0.0);
    }
}
