package spout.api.clientview.packetmapping.blockstate;

import io.papermc.paper.registry.RegistryElement;
import org.bukkit.Keyed;
import org.bukkit.block.data.BlockData;
import spout.api.clientview.packetmapping.blockstate.macro.registry.BlockStateMappingMacroRegistryEntry;
import spout.api.clientview.packetmapping.common.registry.AwarenessLevelsMapping;
import spout.api.util.mapping.FromMapping;

/**
 * Always an instance of either {@link DirectBlockStateMapping} or {@link FunctionBlockStateMapping}.
 */
public interface BlockStateMapping extends AwarenessLevelsMapping, FromMapping<BlockData>, RegistryElement.Modifiable<BlockStateMapping, BlockStateMappingMacroRegistryEntry, BlockStateMappingMacroRegistryEntry.Builder>, Keyed {
}
