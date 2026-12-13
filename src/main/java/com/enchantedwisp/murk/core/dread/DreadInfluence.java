package com.enchantedwisp.murk.core.dread;

import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.phase.Phases;
import net.minecraft.server.level.ServerPlayer;

// One thing that pushes Dread up or down. Each tick every influence writes its part into the tally,
// then DreadTally.resolve turns the whole tally into the new Dread value. Influences only describe;
// they never change Dread themselves. Order matters only for the debug readout.
@FunctionalInterface
public interface DreadInfluence {
    void apply(ServerPlayer player, Phases phase, MurkState state, DreadContext ctx, DreadTally tally);
}
