package spout.clientview.clientmod.protocol;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Function;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jspecify.annotations.Nullable;
import spout.gamecontent.datadriven.block.BlockCodecs;

public record FireAppearance(Identifier flame0, Identifier flame1) {
    private static final FireAppearance SOUL_FIRE = new FireAppearance(
        Identifier.withDefaultNamespace("block/soul_fire_0"),
        Identifier.withDefaultNamespace("block/soul_fire_1")
    );

    private static final Codec<FireAppearance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Identifier.CODEC.fieldOf("flame_0").forGetter(FireAppearance::flame0),
        Identifier.CODEC.fieldOf("flame_1").forGetter(FireAppearance::flame1)
    ).apply(instance, FireAppearance::new));

    // Registry reloads can discard custom blocks.
    private static final Map<BaseFireBlock, FireAppearance> APPEARANCES = Collections.synchronizedMap(new WeakHashMap<>());

    public static @Nullable FireAppearance of(BaseFireBlock block) {
        // Custom blocks can also use SoulFireBlock, but have their own textures.
        if (block == Blocks.SOUL_FIRE) return SOUL_FIRE;
        return APPEARANCES.get(block);
    }

    public static <B extends BaseFireBlock> MapCodec<B> blockCodec(Function<BlockBehaviour.Properties, B> factory) {
        return BlockCodecs.<B, Optional<FireAppearance>>simpleCodec(
            CODEC.optionalFieldOf("burning_entity").forGetter(block -> Optional.ofNullable(of(block))),
            (appearance, properties) -> {
                B block = factory.apply(properties);
                appearance.ifPresent(value -> APPEARANCES.put(block, value));
                return block;
            }
        );
    }
}
