package com.example.darkarmor;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = DarkArmor.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class DarkArmorClient {
    private static HumanoidModel<LivingEntity> model;

    @SubscribeEvent
    public static void register(RegisterClientExtensionsEvent event) {
        IClientItemExtensions extension = new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack,
                    EquipmentSlot slot, HumanoidModel<?> original) {
                if (model == null) model = createModel();
                return model;
            }
        };
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override
            public boolean isVisibleInInventory(MobEffectInstance effect) {
                return !NightVision.isOurs(effect);
            }
        }, MobEffects.NIGHT_VISION.value());
        event.registerItem(extension, DarkArmor.ARMOR.stream().map(i -> i.get()).toArray(Item[]::new));
    }

    private static CubeListBuilder box(int u, int v, float x, float y, float z,
            int w, int h, int d, float grow) {
        return CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d, new CubeDeformation(grow));
    }

    // Every part has its own size, so no two surfaces share a plane (no flickering).
    private static HumanoidModel<LivingEntity> createModel() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("head", box(0, 0, -4, -8, -4, 8, 8, 8, 0.65F), PartPose.ZERO);
        PartDefinition hat = root.addOrReplaceChild("hat",
                box(32, 0, -4, -8, -4, 8, 8, 8, 1.0F), PartPose.ZERO);
        // bat ears: a wide base and a narrow tip on each side
        hat.addOrReplaceChild("right_ear", box(0, 16, -5, -11, -2, 2, 2, 1, 0.0F), PartPose.ZERO);
        hat.addOrReplaceChild("right_ear_tip", box(0, 16, -5, -12.5F, -2, 1, 2, 1, -0.01F), PartPose.ZERO);
        hat.addOrReplaceChild("left_ear", box(0, 16, 3, -11, -2, 2, 2, 1, 0.0F), PartPose.ZERO);
        hat.addOrReplaceChild("left_ear_tip", box(0, 16, 4, -12.5F, -2, 1, 2, 1, -0.01F), PartPose.ZERO);

        root.addOrReplaceChild("body", box(16, 16, -4, 0, -2, 8, 12, 4, 0.55F), PartPose.ZERO)
                .addOrReplaceChild("jacket", box(16, 32, -4, 0, -2, 8, 12, 4, 0.80F), PartPose.ZERO);

        root.addOrReplaceChild("right_arm", box(40, 16, -3, -2, -2, 4, 12, 4, 0.61F), PartPose.offset(-5, 2, 0))
                .addOrReplaceChild("sleeve", box(40, 32, -3, -2, -2, 4, 12, 4, 0.86F), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", box(32, 48, -1, -2, -2, 4, 12, 4, 0.61F), PartPose.offset(5, 2, 0))
                .addOrReplaceChild("sleeve", box(48, 48, -1, -2, -2, 4, 12, 4, 0.86F), PartPose.ZERO);

        root.addOrReplaceChild("right_leg", box(0, 16, -2, 0, -2, 4, 12, 4, 0.40F), PartPose.offset(-1.9F, 12, 0))
                .addOrReplaceChild("pants", box(0, 32, -2, 0, -2, 4, 12, 4, 0.65F), PartPose.ZERO);
        root.addOrReplaceChild("left_leg", box(16, 48, -2, 0, -2, 4, 12, 4, 0.45F), PartPose.offset(1.9F, 12, 0))
                .addOrReplaceChild("pants", box(0, 48, -2, 0, -2, 4, 12, 4, 0.70F), PartPose.ZERO);

        return new HumanoidModel<>(LayerDefinition.create(mesh, 64, 64).bakeRoot());
    }
}
