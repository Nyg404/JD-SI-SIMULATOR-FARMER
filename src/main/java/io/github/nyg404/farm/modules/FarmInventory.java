package io.github.nyg404.farm.modules;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

public class FarmInventory<T extends Enum<T>> {

    private final Map<T, Integer> items;

    public FarmInventory(Class<T> clazz) {
        this.items = new EnumMap<>(clazz);
    }

    public int getCount(T type) {
        return items.getOrDefault(type, 0);
    }

    public void add(T type, int count) {
        if (count <= 0) return;
        items.put(type, getCount(type) + count);
    }

    public void set(T type, int count) {
        items.put(type, Math.max(0, count));
    }

    public void remove(T type, int count) {
        if (count <= 0) return;
        items.put(type, Math.max(0, getCount(type) - count));
    }

    public Map<T, Integer> getAll() {
        return Map.copyOf(items);
    }

    public Map<T, Integer> filter(Function<T, Boolean> predicate) {
        Map<T, Integer> result = new EnumMap<>(items.getClass().getComponentType());
        items.forEach((key, value) -> {
            if (predicate.apply(key)) {
                result.put(key, value);
            }
        });
        return result;
    }
}
