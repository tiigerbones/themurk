package com.enchantedwisp.murk.core.dread;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// What every influence said this tick, and the one place that decides what it adds up to.
// Rates are per second unless the name says per tick.
public final class DreadTally {
    public enum Place { OPEN, CAVE, DARK }

    private boolean reset;

    private boolean dark;
    private float darkFillPerTick;

    private boolean cave;
    private float caveFloor;
    private float caveFillPerSecond;
    private float caveClimbMinutes;

    private float stareBonus;
    private float stareFillPerSecond;
    private boolean warmed;

    private boolean easing;
    private float easeTarget;
    private float easePerSecond;

    private boolean combat;
    private float combatHold;

    private boolean caveBlocked;
    private boolean combatBlocked;
    private float gainMultiplier = 1.0f;

    private float drainPerSecond;

    private final List<String> notes = new ArrayList<>();

    // Filled in by resolve.
    private Place place = Place.OPEN;
    private boolean restingAtFloor;
    private float before;
    private float after;

    // ---- What influences can say ----

    // Dread goes straight to zero (sleep). Nothing else counts this tick.
    public void reset(String why) {
        reset = true;
        note(why);
    }

    // Standing in darkness: Dread climbs by this much each tick (gain multipliers apply).
    public void dark(float fillPerTick) {
        dark = true;
        darkFillPerTick = fillPerTick;
    }

    // Lit, but underground: Dread settles at the floor, climbing toward it at the given rate.
    public void cave(float floor, float fillPerSecond) {
        cave = true;
        caveFloor = floor;
        caveFillPerSecond = fillPerSecond;
    }

    // Stretches the climb to the cave floor so it takes at least this many minutes.
    public void slowCaveClimb(float minutes) {
        caveClimbMinutes = Math.max(caveClimbMinutes, minutes);
    }

    // Staring into the dark: the cave target rises by this bonus, at this rate.
    public void stare(float bonus, float fillPerSecond) {
        stareBonus = bonus;
        stareFillPerSecond = fillPerSecond;
    }

    // Recently warmed by a campfire: cave Dread doesn't rise.
    public void warm() {
        warmed = true;
    }

    // Eases Dread down toward this target (never below the cave floor's own limit).
    public void easeTo(float target, float perSecond) {
        easing = true;
        easeTarget = target;
        easePerSecond = perSecond;
    }

    // Fighting: in a lit cave Dread is held at this level instead of draining to the floor.
    public void combat(float hold) {
        combat = true;
        combatHold = hold;
    }

    // No cave floor or stare bonus at all.
    public void blockCave(String why) {
        caveBlocked = true;
        note(why + ": no cave Dread");
    }

    // Fighting doesn't hold Dread up.
    public void blockCombat(String why) {
        combatBlocked = true;
        note(why + ": no combat Dread");
    }

    // Scales Dread gains (darkness, stare). Multipliers stack.
    public void scaleGains(float multiplier, String why) {
        gainMultiplier *= multiplier;
        note(String.format(Locale.ROOT, "%s: gains x%.2f", why, multiplier));
    }

    // How fast Dread falls when nothing holds it up.
    public void drain(float perSecond) {
        drainPerSecond = perSecond;
    }

    public void note(String text) {
        notes.add(text);
    }

    public boolean isReset() {
        return reset;
    }

    // ---- The rules ----

    // Applies everything above to the current Dread. Darkness beats caves, caves beat open ground.
    public float resolve(float dread) {
        before = dread;
        restingAtFloor = false;
        if (reset) {
            place = Place.OPEN;
            return after = 0.0f;
        }
        if (dark) {
            place = Place.DARK;
            return after = dread + darkFillPerTick * gainMultiplier;
        }
        if (!cave) {
            place = Place.OPEN;
            return after = dread - drainPerSecond / 20.0f;
        }

        place = Place.CAVE;
        float floor = caveBlocked ? 0.0f : caveFloor;
        float target = caveBlocked ? floor : floor + stareBonus;
        if (easing) {
            float easeLimit = Math.min(floor, easeTarget);
            if (dread > easeLimit) {
                dread = Math.max(easeLimit, dread - easePerSecond / 20.0f);
            }
        } else if (dread < target) {
            if (!warmed) {
                float rate = dread < floor ? climbRate(floor) : stareFillPerSecond * gainMultiplier;
                dread = Math.min(target, dread + rate / 20.0f);
            }
        } else {
            restingAtFloor = floor > 0.0f && !combat;
            float hold = combat && !combatBlocked ? Math.max(target, combatHold) : target;
            if (dread > hold) {
                dread = Math.max(hold, dread - drainPerSecond / 20.0f);
            }
        }
        return after = dread;
    }

    private float climbRate(float floor) {
        if (caveClimbMinutes <= 0.0f) {
            return caveFillPerSecond;
        }
        return Math.min(caveFillPerSecond, floor / (caveClimbMinutes * 60.0f));
    }

    // At (or above) the cave floor with nothing else going on. Valid after resolve.
    public boolean restingAtFloor() {
        return restingAtFloor;
    }

    // One line for the debug readout. Valid after resolve.
    public String describe() {
        StringBuilder line = new StringBuilder(String.format(Locale.ROOT, "Dread %.1f (%+.2f/s) %s",
                after, (after - before) * 20.0f, place.name().toLowerCase(Locale.ROOT)));
        if (place == Place.DARK) {
            line.append(String.format(Locale.ROOT, " | +%.2f/s dark", darkFillPerTick * 20.0f));
        } else if (place == Place.CAVE) {
            line.append(String.format(Locale.ROOT, " | floor %.0f", caveBlocked ? 0.0f : caveFloor));
            if (!caveBlocked && stareBonus > 0.0f) {
                line.append(String.format(Locale.ROOT, " | stare +%.1f", stareBonus));
            }
            if (easing) {
                line.append(String.format(Locale.ROOT, " | campfire -> %.0f", easeTarget));
            } else if (warmed) {
                line.append(" | warmed");
            }
            if (combat && !combatBlocked) {
                line.append(String.format(Locale.ROOT, " | combat hold %.0f", combatHold));
            }
        }
        for (String note : notes) {
            line.append(" | ").append(note);
        }
        return line.toString();
    }
}
