package spout.clientview.clientmod.registryidmapping;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import java.util.HashMap;
import java.util.Map;

/**
 * Keeps track of any registry id mappings that must be applied.
 */
public final class RegistryIdMappings {

    private RegistryIdMappings() {
        throw new UnsupportedOperationException();
    }

    public static final Map<Identifier, Instance> BY_REGISTRY = new HashMap<>();

    public static void add(Registry<?> registry, int client, int server) {
        Instance instance = BY_REGISTRY.computeIfAbsent(registry.key().identifier(), _ -> new Instance());
        instance.add(client, server);
    }

    public static void clear() {
        BY_REGISTRY.forEach((_, instance) -> instance.clear());
    }

    public static class Instance {

        private @Nullable Int2IntMap clientToServer;
        private @Nullable Int2IntMap serverToClient;

        public int applyClientToServer(int id) {
            return this.clientToServer == null ? id : this.clientToServer.getOrDefault(id, id);
        }

        public int applyServerToClient(int id) {
            return this.serverToClient == null ? id : this.serverToClient.getOrDefault(id, id);
        }

        public void add(int client, int server) {
            if (this.clientToServer == null) {
                this.clientToServer = new Int2IntOpenHashMap();
                this.serverToClient = new Int2IntOpenHashMap();
            }
            this.clientToServer.put(client, server);
            this.serverToClient.put(server, client);
        }

        public void clear() {
            this.clientToServer = null;
            this.serverToClient = null;
        }

    }

}
