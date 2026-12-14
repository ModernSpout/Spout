package spout.gamecontent.datadriven.block.subtypes.tint;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import spout.branding.SpoutNamespace;

public final class BlockTintTypes {

    public static final CodecBlockTintType<ConstantBlockTint> CONSTANT = register("constant", new CodecBlockTintType<>(
        ConstantBlockTint.CODEC
    ));
    public static final UnitBlockTintType DOUBLE_TALL_GRASS = register("double_tall_grass", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().doubleTallGrass()
    ));
    public static final UnitBlockTintType DRY_FOLIAGE = register("dry_foliage", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().dryFoliage()
    ));
    public static final UnitBlockTintType FOLIAGE = register("foliage", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().foliage()
    ));
    public static final UnitBlockTintType GRASS = register("grass", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().grass()
    ));
    public static final UnitBlockTintType GRASS_BLOCK = register("grass_block", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().grassBlock()
    ));
    public static final UnitBlockTintType LILY_PAD = register("lily_pad", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().spout$lilyPad()
    ));
    public static final UnitBlockTintType REDSTONE = register("redstone", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().redstone()
    ));
    public static final UnitBlockTintType STEM = register("stem", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().stem()
    ));
    public static final UnitBlockTintType SUGAR_CANE = register("sugar_cane", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().sugarCane()
    ));
    public static final UnitBlockTintType WATER = register("water", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().water()
    ));
    public static final UnitBlockTintType WATER_PARTICLES = register("water_particles", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().waterParticles()
    ));

    private BlockTintTypes() {
        throw new UnsupportedOperationException();
    }

    private static <T extends BlockTintType<?>> T register(String path, T value) {
        return register(Identifier.fromNamespaceAndPath(SpoutNamespace.SPOUT, path), value);
    }

    private static <T extends BlockTintType<?>> T register(Identifier id, T value) {
        return Registry.register(BuiltInBlockTintTypeRegistry.BLOCK_TINT_TYPE, id, value);
    }

    public static BlockTintType<?> bootstrap(Registry<BlockTintType<?>> registry) {
        return WATER_PARTICLES;
    }

}
