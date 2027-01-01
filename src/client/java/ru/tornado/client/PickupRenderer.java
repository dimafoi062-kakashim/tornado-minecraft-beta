package ru.tornado.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

import ru.tornado.PickupEntity;
import ru.tornado.TornadoMod;

public class PickupRenderer extends MobRenderer<PickupEntity, LivingEntityRenderState, PickupModel> {
	private static final Identifier TEXTURE = TornadoMod.id("textures/entity/pickup.png");

	public PickupRenderer(EntityRendererProvider.Context context) {
		super(context, new PickupModel(context.bakeLayer(PickupModel.LAYER)), 0.9f);
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return TEXTURE;
	}
}
