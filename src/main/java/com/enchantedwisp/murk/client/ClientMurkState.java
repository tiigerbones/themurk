package com.enchantedwisp.murk.client;

import com.enchantedwisp.murk.core.Phases;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// The local player's phase and shown Dread, as last sent by the server in SyncPayload.
@Environment(EnvType.CLIENT)
public final class ClientMurkState {
    private static Phases phase = Phases.SAFE;
    private static int dread;

    private ClientMurkState() {}

    public static void set(Phases newPhase, int newDread) {
        phase = newPhase;
        dread = newDread;
    }

    public static void clear() {
        phase = Phases.SAFE;
        dread = 0;
    }

    public static Phases phase() {
        return phase;
    }

    public static int dread() {
        return dread;
    }
}
