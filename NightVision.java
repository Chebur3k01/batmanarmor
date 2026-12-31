package com.example.darkarmor;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Hidden night vision while the full set is worn. */
@EventBusSubscriber(modid = DarkArmor.ID)
public class NightVision {
    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;

        MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
        boolean ours = current != null && isOurs(current);

        if (fullSet(player)) {
            if (!ours) {
                // endless, not ambient, no particles, no icon
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,
                        MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
            }
        } else if (ours) {
            player.removeEffect(MobEffects.NIGHT_VISION);
        }
    }

    static boolean isOurs(MobEffectInstance effect) {
        return effect.isInfiniteDuration() && !effect.isVisible() && !effect.showIcon();
    }

    private static boolean fullSet(Player player) {
        return wears(player, EquipmentSlot.HEAD, 0) && wears(player, EquipmentSlot.CHEST, 1)
                && wears(player, EquipmentSlot.LEGS, 2) && wears(player, EquipmentSlot.FEET, 3);
    }

    private static boolean wears(Player player, EquipmentSlot slot, int index) {
        return player.getItemBySlot(slot).is(DarkArmor.ARMOR.get(index).get());
    }
}
