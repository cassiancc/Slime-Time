package cc.cassian.slime.item;

import cc.cassian.slime.SlimeTime;
import cc.cassian.slime.api.BucketableCubeMob;
import cc.cassian.slime.api.SlimeColor;
import cc.cassian.slime.api.VariatedSlimeAccess;
import cc.cassian.slime.registry.SlimeItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
//? if >26.1 {
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.advancements.triggers.CriteriaTriggers;
//?} else {
/*import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.advancements.CriteriaTriggers;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.apache.commons.lang3.text.WordUtils;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

//~ if >26.1 'Slime ' -> 'AbstractCubeMob ' {
@NullMarked
public class SlimeBucketItem extends BucketItem {

	private final EntityType<? extends Mob> type;
	private final SoundEvent emptySound;

	public SlimeBucketItem(final EntityType<? extends Mob> type, final SoundEvent emptySound, final Item.Properties properties) {
		super(Fluids.EMPTY, properties);
		this.type = type;
		this.emptySound = emptySound;
	}

	@Override
	public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
		ItemStack itemStack = player.getItemInHand(hand);
		BlockHitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
		if (hitResult.getType() == HitResult.Type.MISS) {
			return InteractionResult.PASS;
		} else if (hitResult.getType() != HitResult.Type.BLOCK) {
			return InteractionResult.PASS;
		} else {
			BlockPos pos = hitResult.getBlockPos();
			Direction direction = hitResult.getDirection();
			BlockPos placePos = pos.relative(direction);
			if (!level.mayInteract(player, pos) || !player.mayUseItemAt(placePos, direction, itemStack)) {
				return InteractionResult.FAIL;
			} else {
				this.checkExtraContent(player, level, itemStack, placePos);
				if (player instanceof ServerPlayer) {
					CriteriaTriggers.PLACED_BLOCK.trigger((ServerPlayer)player, placePos, itemStack);
				}

				player.awardStat(Stats.ITEM_USED.get(this));
				ItemStack emptyResult = ItemUtils.createFilledResult(itemStack, player, getEmptySuccessItem(itemStack, player));
				return InteractionResult.SUCCESS.heldItemTransformedTo(emptyResult);
			}
		}
	}

	@Override
	public void checkExtraContent(final @Nullable LivingEntity user, final Level level, final ItemStack itemStack, final BlockPos pos) {
		if (level instanceof ServerLevel serverLevel) {
			this.spawn(serverLevel, itemStack, pos);
			level.gameEvent(user, GameEvent.ENTITY_PLACE, pos);
		}

	}

	@Override
	protected void playEmptySound(final @Nullable LivingEntity user, final LevelAccessor level, final BlockPos pos) {
		level.playSound(user, pos, this.emptySound, SoundSource.NEUTRAL, 1.0F, 1.0F);
	}

	private void spawn(final ServerLevel level, final ItemStack itemStack, final BlockPos spawnPos) {
		Mob mob = this.type.create(level, EntityType.createDefaultStackConfig(level, itemStack, null), spawnPos, EntitySpawnReason.BUCKET, true, false);
		if (mob instanceof AbstractCubeMob slime) {
			CustomData entityData = itemStack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY);
			loadFromBucketTag(slime, entityData.copyTag());
			slime.setPersistenceRequired();
		}

		if (mob != null) {
			level.addFreshEntityWithPassengers(mob);
			mob.playAmbientSound();
		}

	}

	public static void saveToBucketTag(Mob entity, ItemStack bucket) {
		bucket.copyFrom(DataComponents.CUSTOM_NAME, entity);
		CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket, (tag) -> {
			if (entity.isNoAi()) {
				tag.putBoolean("NoAI", true);
			}

			if (entity.isSilent()) {
				tag.putBoolean("Silent", true);
			}

			if (entity.isNoGravity()) {
				tag.putBoolean("NoGravity", true);
			}

			if (entity.hasGlowingTag()) {
				tag.putBoolean("Glowing", true);
			}

			if (entity.isInvulnerable()) {
				tag.putBoolean("Invulnerable", true);
			}

			if (entity instanceof AbstractCubeMob slime) {
				tag.putInt("Size", slime.getSize());
				if (slime instanceof VariatedSlimeAccess variatedSlimeAccess
						//? if <26.2
						//&& !(slime instanceof MagmaCube)
				) {
					variatedSlimeAccess.slimeTime$getVariant().encode(tag);
				}
			}

			tag.putFloat("Health", entity.getHealth());
		});
	}

	public static void loadFromBucketTag(final AbstractCubeMob entity, final CompoundTag tag) {
		tag.getBoolean("NoAI").ifPresent(entity::setNoAi);
		tag.getBoolean("Silent").ifPresent(entity::setSilent);
		tag.getBoolean("NoGravity").ifPresent(entity::setNoGravity);
		tag.getBoolean("Glowing").ifPresent(entity::setGlowingTag);
		tag.getBoolean("Invulnerable").ifPresent(entity::setPermanentlyInvulnerable);
		tag.getFloat("Health").ifPresent(entity::setHealth);
		entity.setSize(tag.getIntOr("Size", 1), true);
		SlimeColor slimeTimeColor = tag.read("SlimeTimeColor", SlimeColor.CODEC).orElse(null);
		//? fabric
		entity.setAttached(cc.cassian.slime.platform.FabricEntrypoint.SLIME_STATE, slimeTimeColor);
		//? neoforge
		//entity.setData(cc.cassian.slime.platform.NeoForgeEntrypoint.SLIME_STATE, slimeTimeColor);
	}

	@Override
	public Component getName(ItemStack itemStack) {
		if (SlimeTime.CONFIG.colorfulSlimes.colourfulSlimes) {
			var entityData = itemStack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY).copyTag();
			if (entityData.contains("SlimeTimeColor")) {
				var color = SlimeColor.decode(entityData).getName();
				var key = "item.slime_time.slime_bucket.%s".formatted(color);
				return Component.translatable(key);
			}
		}
		return super.getName(itemStack);
	}

}
//~}