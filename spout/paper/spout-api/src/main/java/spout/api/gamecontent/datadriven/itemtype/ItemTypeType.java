package spout.api.gamecontent.datadriven.itemtype;

import io.papermc.paper.registry.RegistryElement;
import org.bukkit.Keyed;
import spout.api.gamecontent.datadriven.itemtype.registry.ItemTypeTypeRegistryEntry;

/**
 * An item type, implementing {@link Keyed}.
 */
public interface ItemTypeType extends RegistryElement.Modifiable<ItemTypeType, ItemTypeTypeRegistryEntry, ItemTypeTypeRegistryEntry.Builder>, Keyed {
}
