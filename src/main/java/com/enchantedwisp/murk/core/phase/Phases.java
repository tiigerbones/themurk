package com.enchantedwisp.murk.core.phase;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

public enum Phases implements StringRepresentable {
    SAFE,
    LOW_LIGHT,
    WARNING,
    GRASPED,
    RECOVERY;

    public static final Codec<Phases> CODEC = StringRepresentable.fromEnum(Phases::values);

    private static final Phases[] VALUES = values();

    public static Phases byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : SAFE;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public boolean isGrasped() {
        return this == GRASPED || this == RECOVERY;
    }
}
