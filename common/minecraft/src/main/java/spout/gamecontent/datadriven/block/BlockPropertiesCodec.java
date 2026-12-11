package spout.gamecontent.datadriven.block;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import spout.gamecontent.datadriven.block.subtypes.KnownStateAABBPredicate;
import spout.gamecontent.datadriven.block.subtypes.SubtypeCodecs;
import spout.gamecontent.datadriven.block.subtypes.BlockStateFunction;
import spout.gamecontent.datadriven.block.subtypes.KnownStatePredicate;
import spout.util.mojang.codec.CodecUtil;
import java.util.Objects;
import java.util.Optional;

/**
 * Implements a codec for {@link BlockBehaviour.Properties}.
 */
public class BlockPropertiesCodec {

    private BlockPropertiesCodec() {
        throw new UnsupportedOperationException();
    }

    public static final Codec<BlockBehaviour.Properties> CODEC = new Codec<>() {

        @Override
        public <T> DataResult<T> encode(BlockBehaviour.Properties input, DynamicOps<T> ops, T prefix) {
            Block block = Objects.requireNonNull(ContextAwareBlockPropertiesEncoding.getBlock());
            RecordBuilder<T> builder = ops.mapBuilder();
            builder.add("map_color", BlockStateFunction.wrap(block, input.mapColor), SubtypeCodecs.MAP_COLOR_FUNCTION_CODEC);
            builder.add("has_collision", ops.createBoolean(input.hasCollision));
            if (input.blockSoundSet.isPresent()) {
                builder.add("block_sound_set", input.blockSoundSet.get(), SubtypeCodecs.BLOCK_SOUND_SET_CODEC);
            }
            builder.add("light_emission", BlockStateFunction.wrap(block, input.lightEmission), SubtypeCodecs.LIGHT_EMISSION_CODEC);
            builder.add("explosion_resistance", ops.createFloat(input.explosionResistance));
            builder.add("destroy_time", ops.createFloat(input.destroyTime));
            builder.add("requires_correct_tool_for_drops", ops.createBoolean(input.requiresCorrectToolForDrops));
            builder.add("is_randomly_ticking", ops.createBoolean(input.isRandomlyTicking));
            builder.add("friction", ops.createFloat(input.friction));
            builder.add("speed_factor", ops.createFloat(input.speedFactor));
            builder.add("jump_factor", ops.createFloat(input.jumpFactor));
            builder.add("bounce_restitution", ops.createFloat(input.bounceRestitution));
            if (input.id != null) {
                builder.add("id", input.id.identifier(), Identifier.CODEC);
            }
            builder.add("can_occlude", ops.createBoolean(input.canOcclude));
            builder.add("is_air", ops.createBoolean(input.isAir));
            builder.add("ignited_by_lava", ops.createBoolean(input.ignitedByLava));
            builder.add("liquid", ops.createBoolean(input.liquid));
            builder.add("force_solid_off", ops.createBoolean(input.forceSolidOff));
            builder.add("force_solid_on", ops.createBoolean(input.forceSolidOn));
            builder.add("push_reaction", input.pushReaction, SubtypeCodecs.PUSH_REACTION_CODEC);
            builder.add("spawn_terrain_particles", ops.createBoolean(input.spawnTerrainParticles));
            builder.add("instrument", input.instrument, SubtypeCodecs.NOTE_BLOCK_INSTRUMENT_CODEC);
            builder.add("replaceable", ops.createBoolean(input.replaceable));
            builder.add("is_redstone_conductor", input.isRedstoneConductor, KnownStatePredicate.CODEC);
            builder.add("is_suffocating", input.isSuffocating, KnownStatePredicate.CODEC);
            builder.add("is_view_blocking", input.isViewBlocking, KnownStateAABBPredicate.CODEC);
            builder.add("post_process", input.postProcess, SubtypeCodecs.POST_PROCESS_CODEC);
            builder.add("emissive_rendering", BlockStateFunction.wrap(block, input.emissiveRendering), SubtypeCodecs.EMISSIVE_RENDERING_CODEC);
            builder.add("dynamic_shape", ops.createBoolean(input.dynamicShape));
            builder.add("required_features", input.requiredFeatures, SubtypeCodecs.FEATURE_FLAG_SET_CODEC);
            if (input.offsetFunction != null) {
                builder.add("offset_function", input.offsetFunction, SubtypeCodecs.OFFSET_FUNCTION_CODEC);
            }
            builder.add("fall_distance_reduction", ops.createFloat(input.fallDistanceReduction));
            return builder.build(prefix);
        }

        @Override
        public <T> DataResult<Pair<BlockBehaviour.Properties, T>> decode(DynamicOps<T> ops, T input) {
            return ops.getMap(input).flatMap(mapLike -> {
                BlockBehaviour.Properties properties = NewContextAwareBlockProperties.create();
                T mapColorInput = mapLike.get("map_color");
                if (mapColorInput != null) {
                    DataResult<BlockStateFunction<MapColor>> mapColor = SubtypeCodecs.MAP_COLOR_FUNCTION_CODEC.decode(ops, mapColorInput).map(Pair::getFirst);
                    if (mapColor.isError()) {
                        return mapColor.map($ -> null);
                    }
                    properties.mapColor = mapColor.getOrThrow();
                }
                T hasCollisionInput = mapLike.get("has_collision");
                if (hasCollisionInput != null) {
                    DataResult<Boolean> hasCollision = ops.getBooleanValue(hasCollisionInput);
                    if (hasCollision.isError()) {
                        return hasCollision.map($ -> null);
                    }
                    properties.hasCollision = hasCollision.getOrThrow();
                }
                T blockSoundSetInput = mapLike.get("block_sound_set");
                if (blockSoundSetInput != null) {
                    DataResult<ResourceKey<BlockSoundSet>> blockSoundSet = SubtypeCodecs.BLOCK_SOUND_SET_CODEC.decode(ops, blockSoundSetInput).map(Pair::getFirst);
                    if (blockSoundSet.isError()) {
                        return blockSoundSet.map($ -> null);
                    }
                    properties.blockSoundSet = Optional.of(blockSoundSet.getOrThrow());
                }
                T lightEmissionInput = mapLike.get("light_emission");
                if (lightEmissionInput != null) {
                    DataResult<BlockStateFunction<Integer>> lightEmission = SubtypeCodecs.LIGHT_EMISSION_CODEC.decode(ops, lightEmissionInput).map(Pair::getFirst);
                    if (lightEmission.isError()) {
                        return lightEmission.map($ -> null);
                    }
                    properties.lightEmission = BlockStateFunction.asToIntFunction(lightEmission.getOrThrow());
                }
                T explosionResistanceInput = mapLike.get("explosion_resistance");
                if (explosionResistanceInput != null) {
                    DataResult<Number> explosionResistance = ops.getNumberValue(explosionResistanceInput);
                    if (explosionResistance.isError()) {
                        return explosionResistance.map($ -> null);
                    }
                    properties.explosionResistance = explosionResistance.getOrThrow().floatValue();
                }
                T destroyTimeInput = mapLike.get("destroy_time");
                if (destroyTimeInput != null) {
                    DataResult<Number> destroyTime = ops.getNumberValue(destroyTimeInput);
                    if (destroyTime.isError()) {
                        return destroyTime.map($ -> null);
                    }
                    properties.destroyTime = destroyTime.getOrThrow().floatValue();
                }
                T requiresCorrectToolForDropsInput = mapLike.get("requires_correct_tool_for_drops");
                if (requiresCorrectToolForDropsInput != null) {
                    DataResult<Boolean> requiresCorrectToolForDrops = ops.getBooleanValue(requiresCorrectToolForDropsInput);
                    if (requiresCorrectToolForDrops.isError()) {
                        return requiresCorrectToolForDrops.map($ -> null);
                    }
                    properties.requiresCorrectToolForDrops = requiresCorrectToolForDrops.getOrThrow();
                }
                T isRandomlyTickingInput = mapLike.get("is_randomly_ticking");
                if (isRandomlyTickingInput != null) {
                    DataResult<Boolean> isRandomlyTicking = ops.getBooleanValue(isRandomlyTickingInput);
                    if (isRandomlyTicking.isError()) {
                        return isRandomlyTicking.map($ -> null);
                    }
                    properties.isRandomlyTicking = isRandomlyTicking.getOrThrow();
                }
                T frictionInput = mapLike.get("friction");
                if (frictionInput != null) {
                    DataResult<Number> friction = ops.getNumberValue(frictionInput);
                    if (friction.isError()) {
                        return friction.map($ -> null);
                    }
                    properties.friction = friction.getOrThrow().floatValue();
                }
                T speedFactorInput = mapLike.get("speed_factor");
                if (speedFactorInput != null) {
                    DataResult<Number> speedFactor = ops.getNumberValue(speedFactorInput);
                    if (speedFactor.isError()) {
                        return speedFactor.map($ -> null);
                    }
                    properties.speedFactor = speedFactor.getOrThrow().floatValue();
                }
                T jumpFactorInput = mapLike.get("jump_factor");
                if (jumpFactorInput != null) {
                    DataResult<Number> jumpFactor = ops.getNumberValue(jumpFactorInput);
                    if (jumpFactor.isError()) {
                        return jumpFactor.map($ -> null);
                    }
                    properties.jumpFactor = jumpFactor.getOrThrow().floatValue();
                }
                T bounceRestitutionInput = mapLike.get("bounce_restitution");
                if (bounceRestitutionInput != null) {
                    DataResult<Number> bounceRestitution = ops.getNumberValue(bounceRestitutionInput);
                    if (bounceRestitution.isError()) {
                        return bounceRestitution.map($ -> null);
                    }
                    properties.bounceRestitution = bounceRestitution.getOrThrow().floatValue();
                }
                T idInput = mapLike.get("id");
                if (idInput != null) {
                    DataResult<Identifier> id = Identifier.CODEC.decode(ops, idInput).map(Pair::getFirst);
                    if (id.isError()) {
                        return id.map($ -> null);
                    }
                    properties.id = ResourceKey.create(BuiltInRegistries.BLOCK.key(), id.getOrThrow());
                }
                T canOccludeInput = mapLike.get("can_occlude");
                if (canOccludeInput != null) {
                    DataResult<Boolean> canOcclude = ops.getBooleanValue(canOccludeInput);
                    if (canOcclude.isError()) {
                        return canOcclude.map($ -> null);
                    }
                    properties.canOcclude = canOcclude.getOrThrow();
                }
                T isAirInput = mapLike.get("is_air");
                if (isAirInput != null) {
                    DataResult<Boolean> isAir = ops.getBooleanValue(isAirInput);
                    if (isAir.isError()) {
                        return isAir.map($ -> null);
                    }
                    properties.isAir = isAir.getOrThrow();
                }
                T ignitedByLavaInput = mapLike.get("ignited_by_lava");
                if (ignitedByLavaInput != null) {
                    DataResult<Boolean> ignitedByLava = ops.getBooleanValue(ignitedByLavaInput);
                    if (ignitedByLava.isError()) {
                        return ignitedByLava.map($ -> null);
                    }
                    properties.ignitedByLava = ignitedByLava.getOrThrow();
                }
                T liquidInput = mapLike.get("liquid");
                if (liquidInput != null) {
                    DataResult<Boolean> liquid = ops.getBooleanValue(liquidInput);
                    if (liquid.isError()) {
                        return liquid.map($ -> null);
                    }
                    properties.liquid = liquid.getOrThrow();
                }
                T forceSolidOffInput = mapLike.get("force_solid_off");
                if (forceSolidOffInput != null) {
                    DataResult<Boolean> forceSolidOff = ops.getBooleanValue(forceSolidOffInput);
                    if (forceSolidOff.isError()) {
                        return forceSolidOff.map($ -> null);
                    }
                    properties.forceSolidOff = forceSolidOff.getOrThrow();
                }
                T forceSolidOnInput = mapLike.get("force_solid_on");
                if (forceSolidOnInput != null) {
                    DataResult<Boolean> forceSolidOn = ops.getBooleanValue(forceSolidOnInput);
                    if (forceSolidOn.isError()) {
                        return forceSolidOn.map($ -> null);
                    }
                    properties.forceSolidOn = forceSolidOn.getOrThrow();
                }
                T pushReactionInput = mapLike.get("push_reaction");
                if (pushReactionInput != null) {
                    DataResult<PushReaction> pushReaction = SubtypeCodecs.PUSH_REACTION_CODEC.decode(ops, pushReactionInput).map(Pair::getFirst);
                    if (pushReaction.isError()) {
                        return pushReaction.map($ -> null);
                    }
                    properties.pushReaction = pushReaction.getOrThrow();
                }
                T spawnTerrainParticlesInput = mapLike.get("spawn_terrain_particles");
                if (spawnTerrainParticlesInput != null) {
                    DataResult<Boolean> spawnTerrainParticles = ops.getBooleanValue(spawnTerrainParticlesInput);
                    if (spawnTerrainParticles.isError()) {
                        return spawnTerrainParticles.map($ -> null);
                    }
                    properties.spawnTerrainParticles = spawnTerrainParticles.getOrThrow();
                }
                T instrumentInput = mapLike.get("instrument");
                if (instrumentInput != null) {
                    DataResult<NoteBlockInstrument> instrument = SubtypeCodecs.NOTE_BLOCK_INSTRUMENT_CODEC.decode(ops, instrumentInput).map(Pair::getFirst);
                    if (instrument.isError()) {
                        return instrument.map($ -> null);
                    }
                    properties.instrument = instrument.getOrThrow();
                }
                T replaceableInput = mapLike.get("replaceable");
                if (replaceableInput != null) {
                    DataResult<Boolean> replaceable = ops.getBooleanValue(replaceableInput);
                    if (replaceable.isError()) {
                        return replaceable.map($ -> null);
                    }
                    properties.replaceable = replaceable.getOrThrow();
                }
                T isRedstoneConductorInput = mapLike.get("is_redstone_conductor");
                if (isRedstoneConductorInput != null) {
                    DataResult<BlockBehaviour.StatePredicate> isRedstoneConductor = KnownStatePredicate.CODEC.decode(ops, isRedstoneConductorInput).map(Pair::getFirst);
                    if (isRedstoneConductor.isError()) {
                        return isRedstoneConductor.map($ -> null);
                    }
                    properties.isRedstoneConductor = isRedstoneConductor.getOrThrow();
                }
                T isSuffocatingInput = mapLike.get("is_suffocating");
                if (isSuffocatingInput != null) {
                    DataResult<BlockBehaviour.StatePredicate> isSuffocating = KnownStatePredicate.CODEC.decode(ops, isSuffocatingInput).map(Pair::getFirst);
                    if (isSuffocating.isError()) {
                        return isSuffocating.map($ -> null);
                    }
                    properties.isSuffocating = isSuffocating.getOrThrow();
                }
                T isViewBlockingInput = mapLike.get("is_view_blocking");
                if (isViewBlockingInput != null) {
                    DataResult<BlockBehaviour.StateArgumentPredicate<AABB>> isViewBlocking = KnownStateAABBPredicate.CODEC.decode(ops, isViewBlockingInput).map(Pair::getFirst);
                    if (isViewBlocking.isError()) {
                        return isViewBlocking.map($ -> null);
                    }
                    properties.isViewBlocking = isViewBlocking.getOrThrow();
                }
                T postProcessInput = mapLike.get("post_process");
                if (postProcessInput != null) {
                    DataResult<BlockBehaviour.PostProcess> postProcess = SubtypeCodecs.POST_PROCESS_CODEC.decode(ops, postProcessInput).map(Pair::getFirst);
                    if (postProcess.isError()) {
                        return postProcess.map($ -> null);
                    }
                    properties.postProcess = postProcess.getOrThrow();
                }
                T emissiveRenderingInput = mapLike.get("emissive_rendering");
                if (emissiveRenderingInput != null) {
                    DataResult<BlockStateFunction<Boolean>> emissiveRendering = SubtypeCodecs.EMISSIVE_RENDERING_CODEC.decode(ops, emissiveRenderingInput).map(Pair::getFirst);
                    if (emissiveRendering.isError()) {
                        return emissiveRendering.map($ -> null);
                    }
                    properties.emissiveRendering = BlockStateFunction.asPredicate(emissiveRendering.getOrThrow());
                }
                T dynamicShapeInput = mapLike.get("dynamic_shape");
                if (dynamicShapeInput != null) {
                    DataResult<Boolean> dynamicShape = ops.getBooleanValue(dynamicShapeInput);
                    if (dynamicShape.isError()) {
                        return dynamicShape.map($ -> null);
                    }
                    properties.dynamicShape = dynamicShape.getOrThrow();
                }
                T requiredFeaturesInput = mapLike.get("required_features");
                if (requiredFeaturesInput != null) {
                    DataResult<FeatureFlagSet> requiredFeatures = SubtypeCodecs.FEATURE_FLAG_SET_CODEC.decode(ops, requiredFeaturesInput).map(Pair::getFirst);
                    if (requiredFeatures.isError()) {
                        return requiredFeatures.map($ -> null);
                    }
                    properties.requiredFeatures = requiredFeatures.getOrThrow();
                }
                T offsetFunctionInput = mapLike.get("offset_function");
                if (offsetFunctionInput != null) {
                    DataResult<BlockBehaviour.OffsetFunction> offsetFunction = SubtypeCodecs.OFFSET_FUNCTION_CODEC.decode(ops, offsetFunctionInput).map(Pair::getFirst);
                    if (offsetFunction.isError()) {
                        return offsetFunction.map($ -> null);
                    }
                    properties.offsetFunction = offsetFunction.getOrThrow();
                }
                T fallDistanceReductionInput = mapLike.get("fall_distance_reduction");
                if (fallDistanceReductionInput != null) {
                    DataResult<Number> fallDistanceReduction = ops.getNumberValue(fallDistanceReductionInput);
                    if (fallDistanceReduction.isError()) {
                        return fallDistanceReduction.map($ -> null);
                    }
                    properties.fallDistanceReduction = fallDistanceReduction.getOrThrow().floatValue();
                }
                return DataResult.success(Pair.of(properties, input));
            });
        }

    };

    public static <B extends Block> RecordCodecBuilder<B, BlockBehaviour.Properties> getBuilder() {
        return CodecUtil.optionalFieldOf(CODEC,"properties", NewContextAwareBlockProperties::create).forGetter(BlockBehaviour::properties); // Spout - More data-driven - Minecraft registries - Types - Adapt existing block type registry - Make properties optional in block codec
    }

}
