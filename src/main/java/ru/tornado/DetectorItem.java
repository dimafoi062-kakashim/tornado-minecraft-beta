package ru.tornado;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class DetectorItem extends Item {
	private static final String[] SIDES = {"юг", "юго-запад", "запад", "северо-запад", "север", "северо-восток", "восток", "юго-восток"};

	public DetectorItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			Tornadoes.Tornado t = Tornadoes.nearest(level, player.position());
			String text = "Торнадо не обнаружено";
			if (t != null) {
				double dx = t.x - player.getX();
				double dz = t.z - player.getZ();
				double degrees = Math.toDegrees(Math.atan2(-dx, dz));
				int side = Math.floorMod((int) Math.round(degrees / 45), 8);
				text = "Торнадо силы " + t.power + ": " + (int) Math.hypot(dx, dz) + " блоков, " + SIDES[side];
			}
			serverPlayer.sendOverlayMessage(Component.literal(text));
		}
		return InteractionResult.SUCCESS;
	}
}
