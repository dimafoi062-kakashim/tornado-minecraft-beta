package ru.tornado;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class Coins {
	public static void give(Player player, int amount) {
		while (amount > 0) {
			ItemStack stack = new ItemStack(Content.COIN, Math.min(amount, 64));
			amount -= stack.getCount();
			if (!player.getInventory().add(stack)) {
				player.drop(stack, false);
			}
		}
	}

	public static boolean take(Player player, int price) {
		if (player.isCreative()) {
			return true;
		}
		var inventory = player.getInventory();
		int total = 0;
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			if (inventory.getItem(i).is(Content.COIN)) {
				total += inventory.getItem(i).getCount();
			}
		}
		if (total < price) {
			return false;
		}
		for (int i = 0; i < inventory.getContainerSize() && price > 0; i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.is(Content.COIN)) {
				int used = Math.min(price, stack.getCount());
				stack.shrink(used);
				price -= used;
			}
		}
		return true;
	}
}
