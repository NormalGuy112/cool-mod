package com.skyfleet;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

public class SkyRifleItem extends net.minecraft.world.item.Item {
    public SkyRifleItem(Properties p) { super(p); }

    private static boolean isAmmo(ItemStack s) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(s.getItem());
        if (id == null) return false;
        if (id.toString().equals("superbwarfare:rifle_ammo")) return true;
        if (id.toString().equals("tacz:ammo")) {
            return s.getTag() != null && s.getTag().getString("AmmoId").equals("tacz:556x45");
        }
        // Iron nuggets only count when neither gun mod is installed
        return s.is(Items.IRON_NUGGET) && !ModList.get().isLoaded("tacz") && !ModList.get().isLoaded("superbwarfare");
    }

    private static boolean takeAmmo(Player player) {
        if (player.getAbilities().instabuild) return true;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (!s.isEmpty() && isAmmo(s)) { s.shrink(1); return true; }
        }
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel server)) return InteractionResultHolder.consume(gun);
        player.getCooldowns().addCooldown(this, 4);
        if (!takeAmmo(player)) {
            level.playSound(null, player.blockPosition(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 1, 1.4F);
            return InteractionResultHolder.fail(gun);
        }
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = start.add(look.scale(96));
        HitResult block = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (block.getType() != HitResult.Type.MISS) end = block.getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, start, end,
                player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1),
                e -> !e.isSpectator() && e.isPickable(), start.distanceToSqr(end));
        if (hit != null) {
            end = hit.getLocation();
            hit.getEntity().hurt(level.damageSources().playerAttack(player), 7);
        }
        for (double d = 2; d < start.distanceTo(end); d += 2) {
            Vec3 p = start.add(look.scale(d));
            server.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 1.5F, 1.2F);
        return InteractionResultHolder.consume(gun);
    }
}
