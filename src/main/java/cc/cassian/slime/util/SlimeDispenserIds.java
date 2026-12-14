package cc.cassian.slime.util;

import cc.cassian.slime.SlimeTime;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

import java.util.List;

public class SlimeDispenserIds {
	public static final ResourceKey<List<DispenseBehavior>> SLIME_BUCKET_BEHAVIOR = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, SlimeTime.of("slime_bucket_behavior"));
	public static final ResourceKey<List<DispenseBehavior>> SLIME_BALL_BEHAVIOR = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, SlimeTime.of("slime_ball_behavior"));

}
