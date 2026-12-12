package spout.api.clientview.packetmapping.component;

import io.papermc.paper.registry.RegistryElement;
import org.bukkit.Keyed;
import spout.api.clientview.packetmapping.common.registry.AwarenessLevelsMapping;
import spout.api.clientview.packetmapping.component.handle.ComponentMappingHandle;
import spout.api.clientview.packetmapping.component.registry.ComponentMappingRegistryEntry;
import spout.api.util.mapping.FromMapping;
import spout.api.util.mapping.FunctionMapping;

public interface ComponentMapping extends AwarenessLevelsMapping, FromMapping<ComponentTarget>, FunctionMapping<ComponentMappingHandle>, RegistryElement.Modifiable<ComponentMapping, ComponentMappingRegistryEntry, ComponentMappingRegistryEntry.Builder>, Keyed {
}
