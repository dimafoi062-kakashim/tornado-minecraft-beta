package ru.tornado;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** Обычное окно сундука, в котором предметы нельзя забрать: клик означает покупку. */
public class ShopMenu extends ChestMenu {
	private final BlockPos pos;
	private final boolean garage;

	public ShopMenu(int id, Inventory inventory, Container goods, BlockPos pos, boolean garage) {
		super(MenuType.GENERIC_9x1, id, inventory, goods, 1);
		this.pos = pos;
		this.garage = garage;
	}

	@Override
	public void clicked(int slot, int button, ContainerInput input, Player player) {
		if (player instanceof ServerPlayer buyer && input == ContainerInput.PICKUP) {
			if (!garage && slot == 4) {
				buyCar(buyer);
			} else if (garage && (slot == 3 || slot == 5)) {
				buyUpgrade(buyer, slot == 3);
			}
		}
		sendAllDataToRemote();
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slot) {
		return ItemStack.EMPTY;
	}

	private void buyCar(ServerPlayer player) {
		if (!Coins.take(player, 20)) {
			player.sendSystemMessage(Component.literal("Не хватает монет"));
			return;
		}
		ItemStack key = new ItemStack(Content.PICKUP_KEY);
		if (!player.getInventory().add(key)) {
			player.drop(key, false);
		}
		player.sendSystemMessage(Component.literal("Пикап куплен! Нажми ПКМ ключом по земле"));
	}

	private void buyUpgrade(ServerPlayer player, boolean spikes) {
		List<PickupEntity> cars = player.level().getEntitiesOfClass(PickupEntity.class, new AABB(pos).inflate(6),
				car -> spikes ? !car.hasSpikes() : !car.hasArmor());
		if (cars.isEmpty()) {
			player.sendSystemMessage(Component.literal("Поставь рядом пикап без этого улучшения"));
			return;
		}
		if (!Coins.take(player, spikes ? 30 : 50)) {
			player.sendSystemMessage(Component.literal("Не хватает монет"));
			return;
		}
		if (spikes) {
			cars.get(0).addSpikes();
		} else {
			cars.get(0).addArmor();
		}
		player.sendSystemMessage(Component.literal("Улучшение установлено!"));
	}
}
