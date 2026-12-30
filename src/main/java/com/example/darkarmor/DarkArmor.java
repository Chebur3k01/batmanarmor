package com.example.darkarmor;

import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(DarkArmor.ID)
public class DarkArmor {
    public static final String ID = "darkarmor";

    private static final DeferredRegister<ArmorMaterial> MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);

    private static final DeferredHolder<ArmorMaterial, ArmorMaterial> DARK = MATERIALS.register("dark",
            () -> new ArmorMaterial(
                    Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 8,
                            ArmorItem.Type.LEGGINGS, 6, ArmorItem.Type.BOOTS, 3),
                    15,
                    SoundEvents.ARMOR_EQUIP_NETHERITE,
                    () -> Ingredient.of(Items.IRON_INGOT),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(ID, "dark"))),
                    2.0F,
                    0.0F));

    private static final List<DeferredItem<ArmorItem>> ARMOR = List.of(
            piece("dark_helmet", ArmorItem.Type.HELMET),
            piece("dark_chestplate", ArmorItem.Type.CHESTPLATE),
            piece("dark_leggings", ArmorItem.Type.LEGGINGS),
            piece("dark_boots", ArmorItem.Type.BOOTS));

    private static DeferredItem<ArmorItem> piece(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new ArmorItem(DARK, type,
                new Item.Properties().durability(type.getDurability(33))));
    }

    public DarkArmor(IEventBus bus) {
        MATERIALS.register(bus);
        ITEMS.register(bus);
        bus.addListener(this::addToTab);
    }

    private void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            ARMOR.forEach(item -> event.accept(item.get()));
        }
    }
}
