package com.skyfleet;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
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

    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("skyfleet",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.skyfleet"))
                    .icon(() -> new ItemStack(SKY_RIFLE.get()))
                    .displayItems((params, out) -> {
                        out.accept(SKY_RIFLE.get());
                        out.accept(AIRSHIP_ITEM.get());
                    })
                    .build());

    public SkyFleet() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        ENTITIES.register(bus);
        TABS.register(bus);
    }
}
