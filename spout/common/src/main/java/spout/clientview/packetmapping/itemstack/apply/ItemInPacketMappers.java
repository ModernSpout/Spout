package spout.clientview.packetmapping.itemstack.apply;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.trading.ItemCost;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import spout.clientview.model.ClientView;
import spout.clientview.model.ClientViewImpl;
import spout.clientview.model.awarenesslevel.AwarenessLevels;
import spout.clientview.packetmapping.FallbackContextValueInPacketMapper;
import spout.clientview.packetmapping.clientviewlookup.ThreadLocalClientViewLookup;
import spout.configuration.SpoutGlobalConfiguration;
import spout.util.mapping.handle.MappingStep;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Provides the functions to map items in packets.
 */
public final class ItemInPacketMappers {

    private ItemInPacketMappers() {
        throw new UnsupportedOperationException();
    }

    private static final Logger LOGGER = LogUtils.getLogger();

    private static abstract class AbstractItemInPacketMapper<T> implements FallbackContextValueInPacketMapper<T, T, ItemStackMappingsApplicationContext> {

        @Override
        public ItemStackMappingsApplicationContext getFallbackContext() {
            return new ItemStackMappingsApplicationContext(ThreadLocalClientViewLookup.getThreadLocalClientViewOrFallback());
        }

        @Override
        public @Nullable ItemStackMappingsApplicationContext getDefaultActiveContext() {
            @Nullable ClientView clientView = ThreadLocalClientViewLookup.getThreadLocalClientView();
            if (clientView == null) {
                return null;
            }
            return new ItemStackMappingsApplicationContext(clientView);
        }

    }

    public static final FallbackContextValueInPacketMapper<ItemStack, ItemStack, ItemStackMappingsApplicationContext> ITEM_STACK = new AbstractItemInPacketMapper<>() {

        @Override
        public ItemStack applyWithNonNullContext(ItemStack value, ItemStackMappingsApplicationContext context) {
            // Skip the mapping for empty item stacks
            if (value.isEmpty() || value.getItem() == null) {
                return value;
            }

            int awarenessLevelId = context.getClientView().getAwarenessLevel().getId();
            int valueIndexInRegistry = value.getItem().indexInItemRegistry;
            // If there is a mapping chain, apply it
            Consumer<ItemStackMappingHandle> @Nullable [] chain = OptimizedItemStackMappings.getChain(awarenessLevelId, valueIndexInRegistry);
            if (chain != null) {
                return MappingStep.applyChain(new ItemStackMappingHandle(value, context, false), chain);
            }
            // No mappings need to be applied
            return value;
        }

    };

    public static final FallbackContextValueInPacketMapper<Item, Item, ItemStackMappingsApplicationContext> ITEM = new AbstractItemInPacketMapper<>() {

        @Override
        public Item applyWithNonNullContext(Item value, ItemStackMappingsApplicationContext context) {
            return ITEM_STACK.applyWithNonNullContext(new ItemStack(value), context).getItem();
        }

    };

    public static final FallbackContextValueInPacketMapper<ItemStackTemplate, ItemStackTemplate, ItemStackMappingsApplicationContext> ITEM_STACK_TEMPLATE = new AbstractItemInPacketMapper<>() {

        @Override
        public ItemStackTemplate applyWithNonNullContext(ItemStackTemplate value, ItemStackMappingsApplicationContext context) {
            ItemStack original = value.create();
            ItemStack mapped = ITEM_STACK.applyWithNonNullContext(original, context);
            if (mapped == original) {
                return value;
            }
            return ItemStackTemplate.fromNonEmptyStack(mapped);
        }

    };

    public static final FallbackContextValueInPacketMapper<Holder<Item>, Holder<Item>, ItemStackMappingsApplicationContext> ITEM_HOLDER = new AbstractItemInPacketMapper<>() {

        @Override
        public Holder<Item> applyWithNonNullContext(Holder<Item> value, ItemStackMappingsApplicationContext context) {
            Item original = value.value();
            Item mapped = ITEM.apply(original, context);
            if (mapped == original) {
                return value;
            }
            return Holder.direct(mapped);
        }

    };

    public static final FallbackContextValueInPacketMapper<HolderSet<Item>, HolderSet<Item>, ItemStackMappingsApplicationContext> ITEM_HOLDER_SET = new AbstractItemInPacketMapper<>() {

        @Override
        public HolderSet<Item> applyWithNonNullContext(HolderSet<Item> value, ItemStackMappingsApplicationContext context) {
            Int2ObjectMap<Item> fromToMap = new Int2ObjectArrayMap<>();
            List<Holder<Item>> result = new ArrayList<>(value.size());
            boolean changed = false;
            for (int i = 0; i < value.size(); i++) {
                Holder<Item> originalHolder = value.get(i);
                Item original = originalHolder.value();
                int id = original.indexInItemRegistry;
                Item mapped = fromToMap.computeIfAbsent(id, $ -> ITEM.apply(original, context));
                if (mapped != original) {
                    changed = true;
                }
                result.add(changed ? Holder.direct(mapped) : originalHolder);
            }
            return changed ? HolderSet.direct(result) : value;
        }

    };

    public static final FallbackContextValueInPacketMapper<ItemCost, ItemCost, ItemStackMappingsApplicationContext> ITEM_COST = new AbstractItemInPacketMapper<>() {

        @Override
        public ItemCost applyWithNonNullContext(ItemCost value, ItemStackMappingsApplicationContext context) {
            ItemStack itemStack = value.itemStack();
            ItemStack mappedItemStack = ITEM_STACK.applyWithNonNullContext(itemStack, context);
            if (ItemStack.matches(mappedItemStack, itemStack)) {
                return value;
            }
            // Re-construct an ItemCost from the mapped ItemStack
            return new ItemCost(
                mappedItemStack.getItem().builtInRegistryHolder(),
                mappedItemStack.count(),
                DataComponentExactPredicate.allOf(
                    mappedItemStack.getComponents()
                ),
                mappedItemStack
            );
        }

    };

    public static boolean hasAnyMapping(int awarenessLevelId, int itemIndexInRegistry) {
        return OptimizedItemStackMappings.getChain(awarenessLevelId, itemIndexInRegistry) != null;
    }

    public static boolean hasAnyMapping(int awarenessLevelId, Item item) {
        return hasAnyMapping(awarenessLevelId, item.indexInItemRegistry);
    }

    /**
     * Checks whether all custom item stacks have a mapping for common vanilla client views.
     */
    public static void checkMappingsExistForAllNonVanilla() {
        var verifyConfiguration = SpoutGlobalConfiguration.get().packetMapping.itemStacks.verifyAllNonVanillaHaveMapping;
        if (!(verifyConfiguration.warnIfMissing || verifyConfiguration.stopServerIfMissing)) {
            return;
        }
        var nonVanillaItems = BuiltInRegistries.ITEM.stream().filter(item -> !item.isVanilla()).toList();
        for (var awarenessLevel : AwarenessLevels.getThatDoNotAlwaysUnderstandsAllServerSideBlocks()) {
            var clientView = ClientViewImpl.getSimulatedForAwarenessLevel(awarenessLevel);
            var context = new ItemStackMappingsApplicationContext(clientView);
            for (var item : nonVanillaItems) {
                var mapped = ITEM_STACK.applyWithNonNullContext(new ItemStack(item), context).getItem();
                if (!mapped.isVanilla()) {
                    LOGGER.warn("For client views of type {}, item {}{}, which will cause vanilla clients to crash", awarenessLevel, item.keyInItemRegistry, item.equals(mapped) ? " has no mapping" : (" maps to " + mapped.keyInItemRegistry + " (which is not vanilla)"));
                    LOGGER.warn("Please make sure to add item mappings for {}", item.keyInItemRegistry);
                    LOGGER.warn("(This warning can be disabled in spout-global.yml)");
                    if (verifyConfiguration.stopServerIfMissing) {
                        LOGGER.warn("Stopping server because of an invalid item mapping...");
                        throw new IllegalStateException("Stopping server because of an invalid item mapping for " + item.keyInItemRegistry + " for client views of type " + awarenessLevel);
                    }
                }
            }
        }
    }

}
