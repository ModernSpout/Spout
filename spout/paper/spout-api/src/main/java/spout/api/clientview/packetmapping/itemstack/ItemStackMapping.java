package spout.api.clientview.packetmapping.itemstack;

import io.papermc.paper.registry.RegistryElement;
import org.bukkit.Keyed;
import org.bukkit.inventory.ItemType;
import spout.api.clientview.packetmapping.common.registry.AwarenessLevelsMapping;
import spout.api.clientview.packetmapping.itemstack.handle.ItemStackMappingHandle;
import spout.api.clientview.packetmapping.itemstack.registry.ItemStackMappingRegistryEntry;
import spout.api.util.mapping.FromMapping;
import spout.api.util.mapping.FunctionMapping;

public interface ItemStackMapping extends AwarenessLevelsMapping, FromMapping<ItemType>, FunctionMapping<ItemStackMappingHandle>, RegistryElement.Modifiable<ItemStackMapping, ItemStackMappingRegistryEntry, ItemStackMappingRegistryEntry.Builder>, Keyed {
}
