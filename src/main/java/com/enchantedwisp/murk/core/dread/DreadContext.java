package com.enchantedwisp.murk.core.dread;

import com.enchantedwisp.murk.entity.MurkStalker;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class DreadContext {
    private static final Map<UUID, DreadContext> CONTEXTS = new ConcurrentHashMap<>();

    // Per-player scratch state, not saved. The fields are public because the systems that own them
    // live in the other core subpackages (cave, charm, grasp, phase).
    public int ticks;

    public boolean underground;
    public boolean caveChecked;
    public int caveSwitchTicks;

    public int combatTicks;
    public int lastCombatGainTick = -1000;

    public int calmTicks;

    public int warningTicks;
    public int surgeCooldown;

    public int nextCaveStepsRoll;

    public MurkStalker stalker;

    public boolean warningTextShown;
    public boolean warningTextRearmed;
    public int warningTextShownAt;

    public float stareBonus;
    public int darkStareTicks;
    public int stareLingerTicks;
    public int campfireStareTicks;
    public int warmTicks;
    public boolean campfireCalming;

    public boolean safeRoom;
    public int roomCheckedAt = -1000;
    public LongOpenHashSet roomCells;

    public boolean sunflowerCharm;
    public boolean flowerCharm;
    public int charmsCheckedAt = -1000;
    public float flowerWilt;
    public float sunflowerWilt;

    public int heldLightSuppressedTicks;
    public boolean lightDirty;

    public int disruptionCooldown;
    public int nextDisruptionRoll;
    public final Map<Long, Integer> disruptedBlocks = new HashMap<>();

    // Rounded Dread the advancements last saw, and what the client was last sent (SyncPayload).
    public int shownDread = -1;
    public int sentPhase = -1;
    public int sentDread = -1;
    //? if <1.21 {
    /*// 1.20.1 applies the mining / jump penalties in mixins, from these values (0-1).
    public float minePenalty;
    public float jumpPenalty;
    public float sentMinePenalty = -1.0f;
    public float sentJumpPenalty = -1.0f;
    *///?}

    private DreadContext() {}

    public static DreadContext get(Player player) {
        return CONTEXTS.computeIfAbsent(player.getUUID(), id -> new DreadContext());
    }

    public static void remove(UUID id) {
        CONTEXTS.remove(id);
    }

    //? if <1.21 {
    /*public static float minePenalty(Player player) {
        DreadContext ctx = CONTEXTS.get(player.getUUID());
        return ctx == null ? 0.0f : ctx.minePenalty;
    }

    public static float jumpPenalty(Player player) {
        DreadContext ctx = CONTEXTS.get(player.getUUID());
        return ctx == null ? 0.0f : ctx.jumpPenalty;
    }

    public float minePenalty() {
        return minePenalty;
    }

    public float jumpPenalty() {
        return jumpPenalty;
    }

    *///?}
    public static boolean isHeldLightSuppressed(Player player) {
        DreadContext ctx = CONTEXTS.get(player.getUUID());
        return ctx != null && ctx.heldLightSuppressedTicks > 0;
    }

    public void tick() {
        ticks++;
        if (combatTicks > 0) combatTicks--;
        if (calmTicks > 0) calmTicks--;
        if (disruptionCooldown > 0) disruptionCooldown--;
        if (heldLightSuppressedTicks > 0 && --heldLightSuppressedTicks == 0) {
            lightDirty = true;
        }
        if (ticks % 1200 == 0) {
            disruptedBlocks.values().removeIf(until -> until <= ticks);
        }
    }

    public boolean isUnderground() {
        return underground;
    }

    public boolean inCombat() {
        return combatTicks > 0;
    }

    // Continuous ticks spent in WARNING; resets as soon as the phase changes (light, or grasped).
    public void trackWarning(boolean inWarning) {
        if (inWarning) {
            warningTicks++;
        } else {
            warningTicks = 0;
            surgeCooldown = 0;
        }
    }

    public int warningTicks() {
        return warningTicks;
    }

    // The warning text shows the first time, then again only once Dread has dropped below the
    // warning threshold since it last showed and the cooldown has passed.
    public boolean tryShowWarningText(int cooldownTicks) {
        if (warningTextShown && (!warningTextRearmed || ticks - warningTextShownAt < cooldownTicks)) {
            return false;
        }
        warningTextShown = true;
        warningTextRearmed = false;
        warningTextShownAt = ticks;
        return true;
    }

    public void rearmWarningText() {
        warningTextRearmed = true;
    }

    // Staring into a campfire right now (past the stare time): Dread eases down.
    public boolean isCampfireCalming() {
        return campfireCalming;
    }

    // Grace after looking away from a campfire: cave Dread doesn't rise yet.
    public boolean isWarmed() {
        return warmTicks > 0;
    }

    public boolean isCalm() {
        return calmTicks > 0;
    }

    public void calm(int durationTicks) {
        calmTicks = Math.max(calmTicks, durationTicks);
    }

    public int calmTicks() {
        return calmTicks;
    }

    public void suppressHeldLight(int durationTicks) {
        heldLightSuppressedTicks = Math.max(heldLightSuppressedTicks, durationTicks);
        lightDirty = true;
    }

    // True once after the held light went out or came back, so the light level is re-evaluated right away.
    public boolean consumeLightDirty() {
        boolean dirty = lightDirty;
        lightDirty = false;
        return dirty;
    }
}
