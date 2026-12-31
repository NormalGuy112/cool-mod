package com.skyfleet;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public class AirshipItem extends Item {
    public AirshipItem(Properties p) { super(p); }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        var level = ctx.getLevel();
        if (!level.isClientSide) {
            var ship = SkyFleet.AIRSHIP.get().create(level);
            var pos = ctx.getClickedPos();
            ship.moveTo(pos.getX() + 0.5, pos.getY() + 2, pos.getZ() + 0.5, ctx.getRotation(), 0);
            if (!level.noCollision(ship)) return InteractionResult.FAIL;
            level.addFreshEntity(ship);
            ctx.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
