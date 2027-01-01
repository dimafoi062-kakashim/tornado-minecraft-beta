package ru.tornado;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public final class Tornadoes {
	private static final int LIFETIME = 20 * 60;
	private static final int NEEDED_TICKS = 20 * 8;
	private static final List<Tornado> ACTIVE = new ArrayList<>();
	private static int timer = 20 * 60 * 5;

	public static final class Tornado {
		final ServerLevel level;
		final int power;
		double x, y, z, dx, dz;
		int age;
		final Map<UUID, Integer> inside = new HashMap<>();

		private Tornado(ServerLevel level, double x, double z, int power) {
			this.level = level;
			this.x = x;
			this.z = z;
			this.power = power;
			double angle = level.getRandom().nextDouble() * Math.PI * 2;
			dx = Math.cos(angle) * 0.05;
			dz = Math.sin(angle) * 0.05;
			y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
		}

		double radius() {
			return 3 + power * 2;
		}
	}

	public static void spawn(ServerLevel level, double x, double z, int power) {
		ACTIVE.add(new Tornado(level, x, z, power));
	}

	public static void clear() {
		ACTIVE.clear();
		timer = 20 * 60 * 5;
	}

	public static Tornado nearest(Level level, Vec3 pos) {
		Tornado best = null;
		double bestDistance = Double.MAX_VALUE;
		for (Tornado t : ACTIVE) {
			double d = Math.hypot(t.x - pos.x, t.z - pos.z);
			if (t.level == level && d < bestDistance) {
				best = t;
				bestDistance = d;
			}
		}
		return best;
	}

	static void tick(MinecraftServer server) {
		if (--timer <= 0) {
			timer = 20 * 60 * 5;
			spawnNatural(server);
		}
		var iterator = ACTIVE.iterator();
		while (iterator.hasNext()) {
			Tornado t = iterator.next();
			update(t);
			if (++t.age >= LIFETIME) {
				for (ServerPlayer player : t.level.players()) {
					reward(t, player);
				}
				iterator.remove();
			}
		}
	}

	private static void spawnNatural(MinecraftServer server) {
		List<ServerPlayer> players = server.overworld().players();
		if (players.isEmpty()) {
			return;
		}
		var random = server.overworld().getRandom();
		ServerPlayer player = players.get(random.nextInt(players.size()));
		double angle = random.nextDouble() * Math.PI * 2;
		spawn(server.overworld(), player.getX() + Math.cos(angle) * 60, player.getZ() + Math.sin(angle) * 60, 1 + random.nextInt(3));
		player.sendSystemMessage(Component.literal("Внимание! Рядом формируется торнадо!"));
	}

	private static void update(Tornado t) {
		t.x += t.dx;
		t.z += t.dz;
		if (t.age % 20 == 0) {
			t.y = t.level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(t.x), (int) Math.floor(t.z));
		}
		if (t.age % 2 == 0) {
			draw(t);
		}
		for (ServerPlayer player : t.level.players()) {
			if (!player.isAlive() || player.isSpectator() || player.isCreative()) {
				t.inside.remove(player.getUUID());
				continue;
			}
			double distance = Math.hypot(player.getX() - t.x, player.getZ() - t.z);
			boolean near = distance <= t.radius() && Math.abs(player.getY() - t.y) < 25;
			if (!near) {
				reward(t, player);
				continue;
			}
			// -1 означает, что награда за это торнадо уже выдана
			if (t.inside.getOrDefault(player.getUUID(), 0) >= 0) {
				t.inside.merge(player.getUUID(), 1, Integer::sum);
			}
			affect(t, player, distance);
		}
	}

	private static void affect(Tornado t, ServerPlayer player, double distance) {
		PickupEntity car = player.getVehicle() instanceof PickupEntity p ? p : null;
		if (car != null && car.hasSpikes()) {
			return; // шипы держат машину на месте
		}
		if (t.age % 5 == 0) {
			Entity target = player;
			if (car != null && t.power >= 2) {
				player.stopRiding();
			} else if (car != null) {
				target = car;
			}
			double nx = (t.x - target.getX()) / Math.max(distance, 1);
			double nz = (t.z - target.getZ()) / Math.max(distance, 1);
			double pull = 0.12 * t.power;
			double lift = target.getY() - t.y < 5 + t.power * 3 ? 0.18 + 0.08 * t.power : 0;
			target.setDeltaMovement(nx * pull - nz * pull * 2, lift, nz * pull + nx * pull * 2);
			player.connection.send(new ClientboundSetEntityMotionPacket(target));
			player.resetFallDistance();
		}
		if (t.age % 40 == 0) {
			float damage = t.power;
			if (car != null && car.hasArmor()) {
				damage *= 0.25f;
			}
			player.hurtServer(t.level, t.level.damageSources().flyIntoWall(), damage);
		}
	}

	private static void draw(Tornado t) {
		int height = 12 + t.power * 6;
		for (int h = 0; h < height; h++) {
			double r = 0.8 + (t.radius() - 0.8) * h / height;
			for (int arm = 0; arm < 3; arm++) {
				double angle = t.age * 0.3 + h * 0.5 + arm * Math.PI * 2 / 3;
				t.level.sendParticles(ParticleTypes.CLOUD, true, true,
						t.x + Math.cos(angle) * r, t.y + h, t.z + Math.sin(angle) * r,
						1, 0.2, 0.2, 0.2, 0.01);
			}
		}
	}

	private static void reward(Tornado t, ServerPlayer player) {
		int ticks = t.inside.getOrDefault(player.getUUID(), 0);
		if (ticks < NEEDED_TICKS || !player.isAlive()) {
			if (ticks > 0) {
				t.inside.remove(player.getUUID());
			}
			return;
		}
		t.inside.put(player.getUUID(), -1);
		int coins = t.power * 10;
		Coins.give(player, coins);
		player.sendSystemMessage(Component.literal("Ты пережил торнадо! Награда: " + coins + " монет"));
	}
}
