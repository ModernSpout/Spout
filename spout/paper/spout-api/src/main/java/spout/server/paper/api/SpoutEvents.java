package spout.server.paper.api;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.PrioritizedLifecycleEventHandlerConfiguration;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventType;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.event.RegistryEvents;
import org.bukkit.block.BlockType;
import org.bukkit.inventory.ItemType;
import spout.api.gamecontent.datadriven.block.registry.BlockTypeRegistryEntry;
import spout.api.gamecontent.datadriven.blocktype.BlockTypeType;
import spout.api.gamecontent.datadriven.item.registry.ItemTypeRegistryEntry;
import spout.api.gamecontent.datadriven.blocktype.registry.BlockTypeTypeRegistryEntry;
import spout.api.gamecontent.datadriven.itemtype.ItemTypeType;
import spout.api.gamecontent.datadriven.itemtype.registry.ItemTypeTypeRegistryEntry;
import spout.server.paper.api.resourcepack.construct.ResourcePackConstructEvent;
import spout.server.paper.api.resourcepack.construct.ResourcePackConstructFinishEvent;
import spout.server.paper.api.resourcepack.construct.ResourcePackConstruction;
import spout.api.clientview.resourcepack.plugindiscovery.PluginResourcePackDiscoverEvent;
import spout.api.clientview.resourcepack.plugindiscovery.PluginResourcePackDiscovery;
import spout.api.util.composable.ComposableEventType;

/**
 * A convenience class providing links to the different Spout {@link LifecycleEventType}s.
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public final class SpoutEvents {

    private SpoutEvents() {
        throw new UnsupportedOperationException();
    }

    public static final LifecycleEventType.Prioritizable<BootstrapContext, RegistryComposeEvent<BlockTypeType, BlockTypeTypeRegistryEntry.Builder>> BLOCK_TYPE = RegistryEvents.compose(RegistryKey.BLOCK_TYPE_TYPE);
    public static final LifecycleEventType.Prioritizable<BootstrapContext, RegistryComposeEvent<ItemTypeType, ItemTypeTypeRegistryEntry.Builder>> ITEM_TYPE = RegistryEvents.compose(RegistryKey.ITEM_TYPE_TYPE);
    public static final LifecycleEventType.Prioritizable<BootstrapContext, RegistryComposeEvent<BlockType, BlockTypeRegistryEntry.Builder>> BLOCK = RegistryEvents.compose(RegistryKey.BLOCK);
    public static final LifecycleEventType.Prioritizable<BootstrapContext, RegistryComposeEvent<ItemType, ItemTypeRegistryEntry.Builder>> ITEM = RegistryEvents.compose(RegistryKey.ITEM);
    public static final ComposableEventType<PluginResourcePackDiscoverEvent> PLUGIN_RESOURCE_PACK_DISCOVERY = PluginResourcePackDiscovery.get().compose();
    public static final ComposableEventType<ResourcePackConstructEvent> RESOURCE_PACK_CONSTRUCT = ResourcePackConstruction.get().compose();
    public static final LifecycleEventType<BootstrapContext, ResourcePackConstructFinishEvent, PrioritizedLifecycleEventHandlerConfiguration<BootstrapContext>> RESOURCE_PACK_CONSTRUCT_FINISH = ResourcePackConstruction.get().finish();

}
