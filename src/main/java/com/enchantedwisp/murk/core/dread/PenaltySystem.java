package com.enchantedwisp.murk.core.dread;

//? if >=1.21 {
import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.MurkState;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class PenaltySystem {
    private static final int UPDATE_INTERVAL = 20;

    private static final Identifier MOVE_ID = id("dread_move_penalty");
    private static final Identifier MINE_ID = id("dread_mine_penalty");
    private static final Identifier ATTACK_ID = id("dread_attack_penalty");
    private static final Identifier JUMP_ID = id("dread_jump_penalty");

    private PenaltySystem() {}

    public static void tick(ServerPlayer player, MurkState state, DreadContext ctx) {
        if (ctx.ticks % UPDATE_INTERVAL != 0) {
            return;
        }
        float level = intensity(state);
        apply(player, Attributes.MOVEMENT_SPEED, MOVE_ID, level * ((float) (TheMurk.getConfig().penalty_maxMove / 100.0)));
        apply(player, Attributes.BLOCK_BREAK_SPEED, MINE_ID, level * ((float) (TheMurk.getConfig().penalty_maxMining / 100.0)));
        apply(player, Attributes.ATTACK_SPEED, ATTACK_ID, level * ((float) (TheMurk.getConfig().penalty_maxAttack / 100.0)));
        apply(player, Attributes.JUMP_STRENGTH, JUMP_ID, level * ((float) (TheMurk.getConfig().penalty_maxJump / 100.0)));
    }

    // 0 below the start Dread, 1 at full Dread.
    private static float intensity(MurkState state) {
        if (!TheMurk.getConfig().penalty_enabled || !state.validEnv()) {
            return 0.0f;
        }
        float start = ((float) TheMurk.getConfig().penalty_startDread);
        if (state.dread() <= start) {
            return 0.0f;
        }
        return Math.clamp((state.dread() - start) / (MurkState.MAX_DREAD - start), 0.0f, 1.0f);
    }

    // fraction is the slowdown, 0-1 (0.2 = 20% slower).
    private static void apply(ServerPlayer player, Holder<Attribute> attribute, Identifier id, float fraction) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        double amount = -Math.round(fraction * 100.0f) / 100.0;
        if (amount == 0.0) {
            if (instance.hasModifier(id)) {
                instance.removeModifier(id);
            }
            return;
        }
        AttributeModifier current = instance.getModifier(id);
        if (current == null || current.amount() != amount) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, path);
    }
}
//?} else {
/*import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.MurkState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

// Movement and attack speed use attribute modifiers. 1.20.1 has no player mining or jump attributes, so
// those two are applied by PlayerMixin / LivingEntityMixin from the values kept here (synced to the client).
public final class PenaltySystem {
    private static final int UPDATE_INTERVAL = 20;

    private static final UUID MOVE_ID = UUID.fromString("0f6b8c3e-2a51-4d7e-9b3a-6c1d2e4f5a01");
    private static final UUID ATTACK_ID = UUID.fromString("0f6b8c3e-2a51-4d7e-9b3a-6c1d2e4f5a03");
    private static final String MOVE_NAME = TheMurk.MOD_ID + ":dread_move_penalty";
    private static final String ATTACK_NAME = TheMurk.MOD_ID + ":dread_attack_penalty";

    // Client side copy of this player's mining / jump slowdown, set from SyncPayload.
    private static volatile float clientMinePenalty;
    private static volatile float clientJumpPenalty;

    private PenaltySystem() {}

    public static void tick(ServerPlayer player, MurkState state, DreadContext ctx) {
        if (ctx.ticks % UPDATE_INTERVAL != 0) {
            return;
        }
        float level = intensity(state);
        apply(player, Attributes.MOVEMENT_SPEED, MOVE_ID, MOVE_NAME, level * ((float) (TheMurk.getConfig().penalty_maxMove / 100.0)));
        apply(player, Attributes.ATTACK_SPEED, ATTACK_ID, ATTACK_NAME, level * ((float) (TheMurk.getConfig().penalty_maxAttack / 100.0)));
        ctx.minePenalty = round(level * ((float) (TheMurk.getConfig().penalty_maxMining / 100.0)));
        ctx.jumpPenalty = round(level * ((float) (TheMurk.getConfig().penalty_maxJump / 100.0)));
    }

    public static void setClientPenalties(float mine, float jump) {
        clientMinePenalty = mine;
        clientJumpPenalty = jump;
    }

    // Multiplier for mining speed: 1 = no penalty.
    public static float mineFactor(Player player) {
        float penalty = player.level().isClientSide() ? clientMinePenalty : DreadContext.minePenalty(player);
        return 1.0f - Math.clamp(penalty, 0.0f, 1.0f);
    }

    // Multiplier for jump power: 1 = no penalty.
    public static float jumpFactor(Player player) {
        float penalty = player.level().isClientSide() ? clientJumpPenalty : DreadContext.jumpPenalty(player);
        return 1.0f - Math.clamp(penalty, 0.0f, 1.0f);
    }

    // 0 below the start Dread, 1 at full Dread.
    private static float intensity(MurkState state) {
        if (!TheMurk.getConfig().penalty_enabled || !state.validEnv()) {
            return 0.0f;
        }
        float start = ((float) TheMurk.getConfig().penalty_startDread);
        if (state.dread() <= start) {
            return 0.0f;
        }
        return Math.clamp((state.dread() - start) / (MurkState.MAX_DREAD - start), 0.0f, 1.0f);
    }

    private static float round(float fraction) {
        return Math.round(fraction * 100.0f) / 100.0f;
    }

    // fraction is the slowdown, 0-1 (0.2 = 20% slower).
    private static void apply(ServerPlayer player, Attribute attribute, UUID id, String name, float fraction) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        double amount = -round(fraction);
        AttributeModifier current = instance.getModifier(id);
        if (amount == 0.0) {
            if (current != null) {
                instance.removeModifier(id);
            }
            return;
        }
        if (current == null || current.getAmount() != amount) {
            if (current != null) {
                instance.removeModifier(id);
            }
            instance.addTransientModifier(new AttributeModifier(id, name, amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }
}
*///?}
