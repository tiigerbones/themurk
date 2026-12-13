package com.enchantedwisp.murk.entity;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.MurkAttachments;
import com.enchantedwisp.murk.core.grasp.SwipeSystem;
import com.enchantedwisp.murk.registry.Sounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
//? if >=1.21 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class MurkStalker extends Entity {
    public static final byte RUN = 0;
    public static final byte STRIKE = 1;
    public static final byte VANISH = 2;

    public static final int STRIKE_TICKS = 10;
    public static final int VANISH_TICKS = 10;
    private static final int HIT_TICK = 5;
    private static final int MAX_RUN_TICKS = 120;
    private static final int STEP_SOUND_INTERVAL = 6;
    private static final double STRIKE_RANGE = 1.8;
    private static final double HIT_RANGE = 3.5;

    private static final EntityDataAccessor<Byte> DATA_ANIM =
            SynchedEntityData.defineId(MurkStalker.class, EntityDataSerializers.BYTE);

    private UUID targetId;
    private float damage;
    private int stateTicks;

    // Client only: tickCount when the current animation started.
    public int clientAnimStart;

    public MurkStalker(EntityType<? extends MurkStalker> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public void setup(ServerPlayer target, float damage) {
        this.targetId = target.getUUID();
        this.damage = damage;
        faceTowards(target.position());
    }

    public byte getAnim() {
        return getEntityData().get(DATA_ANIM);
    }

    public boolean isHunting() {
        return !isRemoved() && getAnim() != VANISH;
    }

    @Override
    //? if >=1.21 {
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_ANIM, RUN);
    }
    //?} else {
    /*protected void defineSynchedData() {
        this.entityData.define(DATA_ANIM, RUN);
    }
    *///?}

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (DATA_ANIM.equals(accessor)) {
            clientAnimStart = tickCount;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || !(level() instanceof ServerLevel level)) {
            return;
        }
        stateTicks++;

        if (getAnim() == VANISH) {
            if (stateTicks >= VANISH_TICKS) {
                discard();
            }
            return;
        }

        ServerPlayer target = findTarget(level);
        if (target == null || !MurkAttachments.getPhase(target).isGrasped()) {
            startVanish(level);
            return;
        }

        if (getAnim() == RUN) {
            runTowards(level, target);
        } else if (getAnim() == STRIKE) {
            faceTowards(target.position());
            if (stateTicks == HIT_TICK && distanceTo(target) <= HIT_RANGE) {
                SwipeSystem.swipe(target, level, MurkAttachments.getState(target), damage, yawFrom(target));
            }
            if (stateTicks >= STRIKE_TICKS) {
                startVanish(level);
            }
        }
    }

    private void runTowards(ServerLevel level, ServerPlayer target) {
        Vec3 to = target.position().subtract(position());
        double horizontal = Math.sqrt(to.x * to.x + to.z * to.z);
        if (horizontal <= STRIKE_RANGE) {
            setAnim(STRIKE);
            return;
        }
        if (stateTicks > MAX_RUN_TICKS) {
            startVanish(level); // couldn't reach them; try again next swipe
            return;
        }

        double speed = TheMurk.getConfig().entity_runSpeed / 20.0;
        double step = Math.min(speed, horizontal - STRIKE_RANGE * 0.8);
        double dy = Math.clamp(to.y, -speed, speed);
        setPos(getX() + to.x / horizontal * step, getY() + dy, getZ() + to.z / horizontal * step);
        faceTowards(target.position());

        if (stateTicks % STEP_SOUND_INTERVAL == 0) {
            level.playSound(null, getX(), getY(), getZ(), Sounds.PRESENCE_STEP, SoundSource.HOSTILE,
                    //? if >=1.21 {
                    0.9f, 0.55f + getRandom().nextFloat() * 0.1f);
                    //?} else {
                    /*0.9f, 0.55f + random.nextFloat() * 0.1f);
                    *///?}
        }
    }

    private void startVanish(ServerLevel level) {
        if (getAnim() == VANISH) {
            return;
        }
        setAnim(VANISH);
        level.playSound(null, getX(), getY() + 1.5, getZ(), Sounds.MURK_VANISH, SoundSource.HOSTILE, 0.5f, 1.2f);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.5, getZ(), 20, 0.3, 0.8, 0.3, 0.02);
    }

    private void setAnim(byte anim) {
        getEntityData().set(DATA_ANIM, anim);
        stateTicks = 0;
    }

    private ServerPlayer findTarget(ServerLevel level) {
        if (targetId == null) {
            return null;
        }
        Player player = level.getPlayerByUUID(targetId);
        return player instanceof ServerPlayer serverPlayer && serverPlayer.isAlive() ? serverPlayer : null;
    }

    private void faceTowards(Vec3 pos) {
        double dx = pos.x - getX();
        double dz = pos.z - getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0f;
        setYRot(yaw);
        yRotO = yaw;
    }

    // Yaw of the direction from the player toward this entity, for the swipe's screen effect.
    private float yawFrom(ServerPlayer player) {
        double dx = getX() - player.getX();
        double dz = getZ() - player.getZ();
        return (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0f;
    }

    @Override
    //? if >=1.21 {
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }
    //?} else {
    /*public boolean hurt(DamageSource source, float amount) {
        return false;
    }
    *///?}

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    //? if >=1.21 {
    protected void readAdditionalSaveData(ValueInput input) {
    }
    //?} else {
    /*protected void readAdditionalSaveData(CompoundTag tag) {
    }
    *///?}

    @Override
    //? if >=1.21 {
    protected void addAdditionalSaveData(ValueOutput output) {
    }
    //?} else {
    /*protected void addAdditionalSaveData(CompoundTag tag) {
    }
    *///?}
}
