package cc.cassian.slime.util.behaviours;

import cc.cassian.slime.SlimeTime;
import cc.cassian.slime.util.SlimeHelpers;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

public class ThrowSlimeBallDispenseBehaviour implements DispenseBehavior {
	public static final ThrowSlimeBallDispenseBehaviour INSTANCE = new ThrowSlimeBallDispenseBehaviour();
	public static final MapCodec<ThrowSlimeBallDispenseBehaviour> MAP_CODEC = MapCodec.unit(INSTANCE);

	@Override
	public DispenseResult execute(BlockSource source, ItemStack dispensed) {
		if (SlimeTime.CONFIG.slimeTime.throwableSlimeballs) {
			Direction direction = source.state().getValue(DispenserBlock.FACING);
			Position position = DispenserBlock.getDispensePosition(source);
			SlimeHelpers.throwSlimeBall(source.level(), dispensed, position, null, direction.getUnitVec3());
			return DispenseResult.success(dispensed);
		}
		return DispenseResult.failure();
	}

	@Override
	public MapCodec<? extends DispenseBehavior> codec() {
		return MAP_CODEC;
	}
}
