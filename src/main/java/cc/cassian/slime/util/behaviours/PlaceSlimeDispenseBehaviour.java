package cc.cassian.slime.util.behaviours;

import cc.cassian.slime.item.SlimeBucketItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

public class PlaceSlimeDispenseBehaviour implements DispenseBehavior {
	public static final PlaceSlimeDispenseBehaviour INSTANCE = new PlaceSlimeDispenseBehaviour();
	public static final MapCodec<PlaceSlimeDispenseBehaviour> MAP_CODEC = MapCodec.unit(INSTANCE);

	@Override
	public DispenseResult execute(BlockSource source, ItemStack dispensed) {
		SlimeBucketItem bucket = (SlimeBucketItem)dispensed.getItem();
		BlockPos target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
		Level level = source.level();
		bucket.checkExtraContent(null, level, dispensed, target);
		return DispenseBehavior.consumeWithRemainder(source, dispensed, new ItemStack(Items.BUCKET));
	}

	@Override
	public MapCodec<? extends DispenseBehavior> codec() {
		return MAP_CODEC;
	}
}
