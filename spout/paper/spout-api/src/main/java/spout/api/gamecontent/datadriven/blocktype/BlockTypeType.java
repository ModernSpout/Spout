package spout.api.gamecontent.datadriven.blocktype;

import io.papermc.paper.registry.RegistryElement;
import org.bukkit.Keyed;
import spout.api.gamecontent.datadriven.blocktype.registry.BlockTypeTypeRegistryEntry;

/**
 * A block type, implementing {@link Keyed}.
 */
public interface BlockTypeType extends RegistryElement.Modifiable<BlockTypeType, BlockTypeTypeRegistryEntry, BlockTypeTypeRegistryEntry.Builder>, Keyed {
}
