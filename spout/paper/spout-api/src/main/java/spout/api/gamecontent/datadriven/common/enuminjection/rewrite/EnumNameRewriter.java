package spout.api.gamecontent.datadriven.common.enuminjection.rewrite;

import io.papermc.paper.registry.RegistryElement;
import org.bukkit.Keyed;
import spout.api.gamecontent.datadriven.common.enuminjection.rewrite.handle.EnumNameRewriterHandle;
import spout.api.gamecontent.datadriven.common.enuminjection.rewrite.registry.EnumNameRewriterRegistryEntry;
import spout.api.util.mapping.FunctionMapping;

public interface EnumNameRewriter<S> extends FunctionMapping<EnumNameRewriterHandle<S>>, RegistryElement.Modifiable<EnumNameRewriter<S>, EnumNameRewriterRegistryEntry<S>, EnumNameRewriterRegistryEntry.Builder<S>>, Keyed {
}
