package com.enchantedwisp.murk.core;

import com.enchantedwisp.murk.TheMurk;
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
