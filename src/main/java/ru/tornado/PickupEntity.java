package ru.tornado;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class PickupEntity extends Mob {
	private boolean spikes;
	private boolean armor;

	public PickupEntity(EntityType<? extends PickupEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createPickupAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 40)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.STEP_HEIGHT, 1.0);
	}

	public boolean hasSpikes() {
		return spikes;
	}

	public boolean hasArmor() {
		return armor;
	}

	public void addSpikes() {
		spikes = true;
	}

	public void addArmor() {
		armor = true;
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (!level().isClientSide() && !isVehicle()) {
			player.startRiding(this);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public LivingEntity getControllingPassenger() {
		return getFirstPassenger() instanceof Player player ? player : null;
	}

	@Override
	protected void tickRidden(Player driver, Vec3 input) {
		super.tickRidden(driver, input);
		// A и D поворачивают, W и S едут вперёд и назад
		float yaw = getYRot() - driver.xxa * 5;
		setYRot(yaw);
		yRotO = yaw;
		yBodyRot = yaw;
		yHeadRot = yaw;
	}

	@Override
	protected Vec3 getRiddenInput(Player driver, Vec3 input) {
		float forward = driver.zza;
		return new Vec3(0, 0, forward > 0 ? 1 : forward < 0 ? -0.4 : 0);
	}

	@Override
	protected float getRiddenSpeed(Player driver) {
		return (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		// машину нельзя сломать, но /kill работает
		return source.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL) && super.hurtServer(level, source, amount);
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("Spikes", spikes);
		output.putBoolean("Armor", armor);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		spikes = input.getBooleanOr("Spikes", false);
		armor = input.getBooleanOr("Armor", false);
	}
}
