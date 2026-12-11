package spout.clientview.packetmapping.command;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import org.jspecify.annotations.Nullable;

/**
 * Extends commands suggestions to include the server-side {@link SerializableArgument#listSuggestions}
 * for nodes with arguments that are registry keys.
 */
public final class AskServerCommandSuggestionsExtender {

    public static @Nullable SuggestionProvider<CommandSourceStack> getForType(ArgumentType<?> type) {
        if (type instanceof SerializableArgument.ContextfulBrigadierWrapper<?>(SerializableArgument<?> argument)) {
            if (argument instanceof ItemArgument || argument instanceof ResourceArgument || argument instanceof ResourceOrTagArgument) {
                return SuggestionProviders.serverOnly((_, context, builder) -> argument.listSuggestions(context, builder));
            }
        }
        return null;
    }

}
