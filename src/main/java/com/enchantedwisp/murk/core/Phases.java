package com.enchantedwisp.murk.core;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;
import java.util.function.IntFunction;

public enum Phases implements StringRepresentable {
    SAFE,
    LOW_LIGHT,
    WARNING,
    GRASPED,
    RECOVERY;

    public static final Codec<Phases> CODEC = StringRepresentable.fromEnum(Phases::values);

    private static final IntFunction<Phases> BY_ID =
            ByIdMap.continuous(Phases::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);

    public static final StreamCodec<ByteBuf, Phases> STREAM_CODEC =
            ByteBufCodecs.idMapper(BY_ID, Phases::ordinal);

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public boolean isGrasped() {
        return this == GRASPED || this == RECOVERY;
    }
}
