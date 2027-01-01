package ru.tornado;

import java.util.function.Function;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class Content {
	public static Item COIN;
	public static Item DETECTOR;
	public static Item PICKUP_KEY;
	public static Block TERMINAL;
	public static Block GARAGE;
	public static EntityType<PickupEntity> PICKUP;

	static void register() {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, TornadoMod.id("pickup"));
		PICKUP = FabricEntityType.Builder.createMob(PickupEntity::new, MobCategory.MISC,
						builder -> builder.defaultAttributes(PickupEntity::createPickupAttributes))
				.sized(1.8f, 1.4f)
				.clientTrackingRange(10)
				.build(key);
		Registry.register(BuiltInRegistries.ENTITY_TYPE, key, PICKUP);

		COIN = item("coin", Item::new, new Item.Properties());
		DETECTOR = item("detector", DetectorItem::new, new Item.Properties().stacksTo(1));
		PICKUP_KEY = item("pickup_key", PickupKeyItem::new, new Item.Properties().stacksTo(1));
		TERMINAL = block("terminal", false);
		GARAGE = block("garage", true);

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(out -> {
			out.accept(COIN);
			out.accept(DETECTOR);
			out.accept(PICKUP_KEY);
			out.accept(TERMINAL);
			out.accept(GARAGE);
		});
	}

	private static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, TornadoMod.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	private static Block block(String name, boolean garage) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, TornadoMod.id(name));
		Block block = new ShopBlock(BlockBehaviour.Properties.of().strength(2.5f).setId(key), garage);
		Registry.register(BuiltInRegistries.BLOCK, key, block);
		item(name, p -> new BlockItem(block, p), new Item.Properties().useBlockDescriptionPrefix());
		return block;
	}
}
