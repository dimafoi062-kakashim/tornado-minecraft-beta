package ru.tornado.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

import ru.tornado.Content;

public class TornadoClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(PickupModel.LAYER, PickupModel::createLayer);
		EntityRendererRegistry.register(Content.PICKUP, PickupRenderer::new);
	}
}
