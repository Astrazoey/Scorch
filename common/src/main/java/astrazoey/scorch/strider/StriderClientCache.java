package astrazoey.scorch.strider;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class StriderClientCache {
    private static final Map<UUID, StriderData> CACHE = new ConcurrentHashMap<>();

    public static void update(UUID uuid, boolean hasHair, int hairStyle) {
        CACHE.put(uuid, new StriderData(hasHair, hairStyle));
    }

    public static StriderData get(UUID uuid) {
        return CACHE.getOrDefault(uuid, StriderData.DEFAULT);
    }

    public static void clear() {
        CACHE.clear();
    }

    public record StriderData(boolean hasHair, int hairStyle) {
        public static final StriderData DEFAULT = new StriderData(true, 0);
    }
}
