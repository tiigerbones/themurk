package com.enchantedwisp.murk.client;

import com.enchantedwisp.murk.core.phase.Phases;
import com.enchantedwisp.murk.network.SyncPayload;
//? if <1.21 {
/*import com.enchantedwisp.murk.core.dread.PenaltySystem;
*///?}

// The local player's phase and shown Dread, as last sent by the server in SyncPayload.
public final class ClientMurkState {
    private static Phases phase = Phases.SAFE;
    private static int dread;

    private ClientMurkState() {}

    public static void apply(SyncPayload payload) {
        phase = Phases.byId(payload.phase());
        dread = payload.dread();
        //? if <1.21 {
        /*PenaltySystem.setClientPenalties(payload.minePenalty(), payload.jumpPenalty());
        *///?}
    }

    public static Phases phase() {
        return phase;
    }

    public static int dread() {
        return dread;
    }

    public static void clear() {
        phase = Phases.SAFE;
        dread = 0;
        //? if <1.21 {
        /*PenaltySystem.setClientPenalties(0.0f, 0.0f);
        *///?}
    }
}
