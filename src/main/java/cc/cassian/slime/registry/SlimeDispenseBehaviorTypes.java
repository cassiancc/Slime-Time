package cc.cassian.slime.registry;

import cc.cassian.slime.SlimeTime;
import cc.cassian.slime.util.behaviours.PlaceSlimeDispenseBehaviour;
import cc.cassian.slime.util.behaviours.ThrowSlimeBallDispenseBehaviour;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

public class SlimeDispenseBehaviorTypes {
	public static ResourceKey<MapCodec<? extends DispenseBehavior>> PLACE_SLIME = register("place_slime", PlaceSlimeDispenseBehaviour.MAP_CODEC);
	public static ResourceKey<MapCodec<? extends DispenseBehavior>> THROW_SLIME = register("throw_slime_ball", ThrowSlimeBallDispenseBehaviour.MAP_CODEC);

	public static void init() {

	}

	private static ResourceKey<MapCodec<? extends DispenseBehavior>> register(String name, MapCodec<? extends DispenseBehavior> codec) {
		ResourceKey<MapCodec<? extends DispenseBehavior>> id = ResourceKey.create(Registries.DISPENSE_BEHAVIOR_TYPE, SlimeTime.of(name));
		Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, id, codec);
		return id;
	}
}
