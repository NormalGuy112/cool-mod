package com.skyfleet;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(SkyFleet.ID)
public class SkyFleet {
    public static final String ID = "skyfleet";
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);

    public static final RegistryObject<EntityType<AirshipEntity>> AIRSHIP = ENTITIES.register("airship",
            () -> EntityType.Builder.<AirshipEntity>of(AirshipEntity::new, MobCategory.MISC)
                    .sized(3.5F, 1.5F).clientTrackingRange(10).updateInterval(2).build("airship"));
    public static final RegistryObject<Item> AIRSHIP_ITEM = ITEMS.register("airship",
            () -> new AirshipItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SKY_RIFLE = ITEMS.register("sky_rifle",
            () -> new SkyRifleItem(new Item.Properties().stacksTo(1)));

    public SkyFleet() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        ENTITIES.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.COMBAT) {
                e.accept(SKY_RIFLE);
                e.accept(AIRSHIP_ITEM);
            }
        });
    }
}
