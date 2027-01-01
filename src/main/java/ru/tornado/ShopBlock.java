package ru.tornado;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class ShopBlock extends Block {
	private final boolean garage;

	public ShopBlock(Properties properties, boolean garage) {
		super(properties);
		this.garage = garage;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide()) {
			SimpleContainer goods = new SimpleContainer(9);
			if (garage) {
				goods.setItem(3, icon(Items.IRON_SWORD, "Шипы-якоря: 30 монет"));
				goods.setItem(5, icon(Items.IRON_CHESTPLATE, "Броня: 50 монет"));
			} else {
				goods.setItem(4, icon(Content.PICKUP_KEY, "Старый пикап: 20 монет"));
			}
			String title = garage ? "Гараж" : "Торговый терминал";
			player.openMenu(new SimpleMenuProvider(
					(id, inventory, p) -> new ShopMenu(id, inventory, goods, pos, garage), Component.literal(title)));
		}
		return InteractionResult.SUCCESS;
	}

	private static ItemStack icon(Item item, String name) {
		ItemStack stack = new ItemStack(item);
		stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
		return stack;
	}
}
