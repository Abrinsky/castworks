package com.abrinsky.castworks.item;

import com.abrinsky.castworks.foundry.MetalType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;

/**
 * Immutable DataComponent storing molten metal inside a Casting Ladle.
 */
public record LadleContents(String metalId, int amountMb) {
    public static final LadleContents EMPTY = new LadleContents("", 0);

    public static final Codec<LadleContents> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("metal").forGetter(LadleContents::metalId),
            Codec.INT.fieldOf("amount").forGetter(LadleContents::amountMb)
    ).apply(instance, LadleContents::new));

    public static final StreamCodec<ByteBuf, LadleContents> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, LadleContents::metalId,
            ByteBufCodecs.VAR_INT, LadleContents::amountMb,
            LadleContents::new
    );

    public boolean isEmpty() {
        return amountMb <= 0 || metal().isEmpty();
    }

    public Optional<MetalType> metal() {
        return MetalType.byId(metalId);
    }

    public static LadleContents of(MetalType metal, int amountMb) {
        if (metal == null || amountMb <= 0) {
            return EMPTY;
        }
        return new LadleContents(metal.id(), amountMb);
    }
}
