package spout.api.clientview.packetmapping.blockstate.macro;

import io.papermc.paper.registry.RegistryElement;
import org.bukkit.Keyed;
import spout.api.clientview.packetmapping.blockstate.macro.registry.BlockStateMappingMacroRegistryEntry;

public interface BlockStateMappingMacro extends RegistryElement.Modifiable<BlockStateMappingMacro, BlockStateMappingMacroRegistryEntry, BlockStateMappingMacroRegistryEntry.Builder>, Keyed {
}
