package spout.gamecontent.datadriven.block.subtypes.tint;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import spout.branding.SpoutNamespace;

public final class BlockTintTypes {

    public static final BlockTintType<?> CONSTANT = register("constant", new CodecBlockTintType<>(
        ConstantBlockTint.CODEC
    ));
    public static final BlockTintType<?> DOUBLE_TALL_GRASS = register("double_tall_grass", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().doubleTallGrass()
    ));
    public static final BlockTintType<?> DRY_FOLIAGE = register("dry_foliage", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().dryFoliage()
    ));
    public static final BlockTintType<?> FOLIAGE = register("foliage", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().foliage()
    ));
    public static final BlockTintType<?> GRASS = register("grass", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().grass()
    ));
    public static final BlockTintType<?> GRASS_BLOCK = register("grass_block", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().grassBlock()
    ));
    public static final BlockTintType<?> LILY_PAD = register("lily_pad", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().spout$lilyPad()
    ));
    public static final BlockTintType<?> REDSTONE = register("redstone", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().redstone()
    ));
    public static final BlockTintType<?> STEM = register("stem", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().stem()
    ));
    public static final BlockTintType<?> SUGAR_CANE = register("sugar_cane", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().sugarCane()
    ));
    public static final BlockTintType<?> WATER = register("water", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().water()
    ));
    public static final BlockTintType<?> WATER_PARTICLES = register("water_particles", new UnitBlockTintType(
        () -> BlockTintSourcesService.Provider.get().waterParticles()
    ));

    private BlockTintTypes() {
        throw new UnsupportedOperationException();
    }

    private static BlockTintType<?> register(String path, BlockTintType<?> value) {
        return register(Identifier.fromNamespaceAndPath(SpoutNamespace.SPOUT, path), value);
    }

    private static BlockTintType<?> register(Identifier id, BlockTintType<?> value) {
        return Registry.register(BuiltInBlockTintTypeRegistry.BLOCK_TINT_TYPE, id, value);
    }

    public static BlockTintType<?> bootstrap(Registry<BlockTintType<?>> registry) {
        return WATER_PARTICLES;
    }

}
