package spout.util.minecraft.registry;

import net.minecraft.core.RegistryAccess;
import org.jspecify.annotations.Nullable;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

/**
 * A static getter for {@link RegistryAccess}.
 */
public final class RegistryAccessGetter {

    private RegistryAccessGetter() {
        throw new UnsupportedOperationException();
    }

    private static @Nullable MethodHandle GET_INSTANCE;
    private static @Nullable MethodHandle GET_CONNECTION;
    private static @Nullable MethodHandle REGISTRY_ACCESS;

    private static @Nullable RegistryAccess getForClient() {
        try {
            if (REGISTRY_ACCESS == null) {
                Class<?> minecraftClass = Class.forName("net.minecraft.client.Minecraft");
                MethodHandles.Lookup lookup = MethodHandles.lookup();
                GET_INSTANCE = lookup.unreflect(
                    minecraftClass.getDeclaredMethod("getInstance")
                );
                GET_CONNECTION = lookup.unreflect(
                    minecraftClass.getMethod("getConnection")
                );
                REGISTRY_ACCESS = lookup.unreflect(
                    GET_CONNECTION.type().returnType().getMethod("registryAccess")
                );
            }
            Object client = GET_INSTANCE.invoke();
            Object connection = GET_CONNECTION.invoke(client);
            return (RegistryAccess) REGISTRY_ACCESS.invoke(connection);
        } catch (Throwable _) {
            return null;
        }
    }

    private static @Nullable RegistryAccess SERVER_CACHED;

    public static RegistryAccess get() {
        if (SERVER_CACHED == null) {
            try {
                // Don't cache for client, because connection can change
                return getForClient();
            } catch (Throwable _) {
                try {
                    Object server = Class.forName("net.minecraft.server.MinecraftServer").getMethod("getServer").invoke(null);
                    SERVER_CACHED = (RegistryAccess) server.getClass().getMethod("registryAccess").invoke(server);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return SERVER_CACHED;
    }

}
