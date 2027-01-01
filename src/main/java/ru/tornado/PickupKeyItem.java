package ru.tornado;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public class PickupKeyItem extends Item {
	public PickupKeyItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getLevel() instanceof ServerLevel level) {
			var pos = context.getClickedPos().relative(context.getClickedFace());
			if (Content.PICKUP.spawn(level, pos, EntitySpawnReason.SPAWN_ITEM_USE) == null) {
				return InteractionResult.FAIL;
			}
			context.getItemInHand().shrink(1);
		}
		return InteractionResult.SUCCESS;
	}
}
