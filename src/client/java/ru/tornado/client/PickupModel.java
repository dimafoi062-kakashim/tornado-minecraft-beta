package ru.tornado.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

import ru.tornado.TornadoMod;

public class PickupModel extends EntityModel<LivingEntityRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(TornadoMod.id("pickup"), "main");

	public PickupModel(ModelPart root) {
		super(root);
	}

	// В моделях сущностей ось Y направлена вниз, земля находится на y = 24
	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		// корпус, кабина, колёса
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-10, 14, -18, 20, 6, 36), PartPose.ZERO);
		root.addOrReplaceChild("cab", CubeListBuilder.create().texOffs(0, 48).addBox(-10, 3, -8, 20, 11, 14), PartPose.ZERO);
		int i = 0;
		for (int x : new int[] {-13, 9}) {
			for (int z : new int[] {-15, 8}) {
				root.addOrReplaceChild("wheel" + i++, CubeListBuilder.create().texOffs(0, 80).addBox(x, 17, z, 4, 7, 7), PartPose.ZERO);
			}
		}
		return LayerDefinition.create(mesh, 128, 128);
	}
}
