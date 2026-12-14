package com.enchantedwisp.murk.client.presence;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.client.ClientMurkState;
import com.enchantedwisp.murk.client.MurkClientSettings;
import net.minecraft.resources.Identifier;

// Dread hearts: while the Murk has hold of the player, and through the persistence time after
// (RECOVERY), the health bar swaps to these sprites, the way powder snow swaps in frozen hearts. Drawn through client/mixin/HeartMixin.
public final class DreadHearts {
    // Indexed by (hardcore ? 4 : 0) | (half ? 2 : 0) | (blinking ? 1 : 0)
    private static final Identifier[] SPRITES = new Identifier[8];

    static {
        for (int i = 0; i < SPRITES.length; i++) {
            boolean hardcore = (i & 4) != 0;
            boolean half = (i & 2) != 0;
            boolean blinking = (i & 1) != 0;
            String name = "dread_" + (hardcore ? "hardcore_" : "") + (half ? "half" : "full") + (blinking ? "_blinking" : "");
            //? if >=1.21 {
            SPRITES[i] = Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "hud/heart/" + name);
            //?} else {
            /*SPRITES[i] = Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "textures/gui/sprites/hud/heart/" + name + ".png");
            *///?}
        }
    }

    private DreadHearts() {}

    public static boolean active() {
        return ClientMurkState.phase().isGrasped() && MurkClientSettings.get().dreadHeartsEnabled;
    }

    // 1.21+: a GUI sprite id (murk:hud/heart/...). 1.20.1: the full texture path of the same 9x9 file.
    public static Identifier sprite(boolean hardcore, boolean half, boolean blinking) {
        return SPRITES[(hardcore ? 4 : 0) | (half ? 2 : 0) | (blinking ? 1 : 0)];
    }
}
