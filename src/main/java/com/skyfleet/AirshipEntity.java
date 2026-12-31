package com.skyfleet;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class AirshipEntity extends Entity {
    private static final double[][] SEATS = {{0, 1.4}, {-1.1, 0}, {1.1, 0}, {0, -1.4}};
    private float damageTaken;
    private int lerpSteps;
    private double lerpX, lerpY, lerpZ, lerpYaw;

    public AirshipEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    @Override protected void defineSynchedData() {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) { damageTaken = tag.getFloat("Damage"); }
    @Override protected void addAdditionalSaveData(CompoundTag tag) { tag.putFloat("Damage", damageTaken); }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return new ClientboundAddEntityPacket(this); }
    @Override public boolean isPickable() { return !isRemoved(); }

    @Override
    public void tick() {
        super.tick();
        if (isControlledByLocalInstance()) {
            lerpSteps = 0;
            syncPacketPositionCodec(getX(), getY(), getZ());
            Vec3 motion = getDeltaMovement().scale(0.9);
            if (getControllingPassenger() instanceof Player pilot) {
                // W/S = thrust along where you look, A/D = turn
                setYRot(getYRot() - pilot.xxa * 3.0F);
                motion = motion.add(Vec3.directionFromRotation(pilot.getXRot(), getYRot()).scale(pilot.zza * 0.05));
            }
            setDeltaMovement(motion);
            move(MoverType.SELF, motion);
        } else {
            setDeltaMovement(Vec3.ZERO);
            if (lerpSteps > 0) {
                setPos(getX() + (lerpX - getX()) / lerpSteps, getY() + (lerpY - getY()) / lerpSteps,
                        getZ() + (lerpZ - getZ()) / lerpSteps);
                setYRot(getYRot() + (float) net.minecraft.util.Mth.wrapDegrees(lerpYaw - getYRot()) / lerpSteps);
                lerpSteps--;
            }
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        lerpX = x; lerpY = y; lerpZ = z; lerpYaw = yaw; lerpSteps = 5;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive()) return InteractionResult.PASS;
        if (!level().isClientSide) player.startRiding(this);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override protected boolean canAddPassenger(Entity e) { return getPassengers().size() < SEATS.length; }

    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof LivingEntity l ? l : null;
    }

    @Override
    protected void positionRider(Entity rider, MoveFunction move) {
        int i = getPassengers().indexOf(rider);
        if (i < 0) return;
        Vec3 off = new Vec3(SEATS[i][0], 0, SEATS[i][1]).yRot((float) -Math.toRadians(getYRot()));
        move.accept(rider, getX() + off.x, getY() + 0.5 + rider.getMyRidingOffset(), getZ() + off.z);
    }

    @Override
    protected void removePassenger(Entity rider) {
        super.removePassenger(rider);
        if (!level().isClientSide && rider instanceof LivingEntity l) {
            l.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200));
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source) || level().isClientSide || isRemoved()) return false;
        Entity attacker = source.getEntity();
        if (attacker != null && hasPassenger(attacker)) return false; // no shooting your own ship
        damageTaken += amount;
        boolean creative = attacker instanceof Player p && p.getAbilities().instabuild;
        if (creative || damageTaken >= 100) {
            ejectPassengers();
            if (!creative) spawnAtLocation(SkyFleet.AIRSHIP_ITEM.get());
            discard();
        }
        return true;
    }
}
