package spout.clientview.clientmod.registryidmapping.mixin;

import net.minecraft.core.IdMap;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.IdMapProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import spout.clientview.clientmod.registryidmapping.RegistryIdMappings;

@Mixin(ByteBufCodecs.RegistryEntryStreamCodec.class)
public abstract class RegistryEntryStreamCodecMixin<T> implements StreamCodec<RegistryFriendlyByteBuf, T> {

    @Unique
    private RegistryIdMappings.@Nullable Instance cachedInstance;

    @Unique
    private RegistryIdMappings.@Nullable Instance getInstance(IdMap<T> registry) {
        if (this.cachedInstance == null) {
            if (registry instanceof Registry<?> coreRegistry) {
                this.cachedInstance = RegistryIdMappings.BY_REGISTRY.computeIfAbsent(
                    coreRegistry.key().identifier(),
                    _ -> new RegistryIdMappings.Instance()
                );
            } else {
                return null;
            }
        }
        return this.cachedInstance;
    }

    @Shadow
    protected abstract IdMap<T> getRegistryOrThrow(IdMapProvider provider);

    @Overwrite
    public T decode(RegistryFriendlyByteBuf input) {
        int id = VarInt.read(input);
        IdMap<T> registry = this.getRegistryOrThrow(input.ids());
        RegistryIdMappings.@Nullable Instance instance = this.getInstance(registry);
        if (instance != null) {
            id = this.getInstance(registry).applyServerToClient(id);
        }
        return registry.byIdOrThrow(id);
    }

    @Overwrite
    public void encode(RegistryFriendlyByteBuf output, T value) {
        IdMap<T> registry = this.getRegistryOrThrow(output.ids());
        int id = registry.getIdOrThrow(value);
        RegistryIdMappings.@Nullable Instance instance = this.getInstance(registry);
        if (instance != null) {
            id = instance.applyClientToServer(id);
        }
        VarInt.write(output, id);
    }

}
