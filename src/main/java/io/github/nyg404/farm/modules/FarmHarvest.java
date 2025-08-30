package io.github.nyg404.farm.modules;

import io.github.nyg404.farmenum.HarvestType;

import java.util.HashMap;
import java.util.Map;

public class FarmHarvest {
    private Map<HarvestType, Integer> animals = new HashMap<>();

    public int getCount(HarvestType type) {
        return animals.getOrDefault(type, 0);
    }

    public void add(HarvestType type, int count) {
        animals.put(type, getCount(type) + count);
    }

    public void set(HarvestType type, int count) {
        if (count < 0) count = 0;
        animals.put(type, count);
    }

    public void remove(HarvestType type, int count) {
        animals.put(type, Math.max(0, getCount(type) - count));
    }
}
