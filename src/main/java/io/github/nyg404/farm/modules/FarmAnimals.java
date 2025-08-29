package io.github.nyg404.farm.modules;

import io.github.nyg404.farmenum.AnimalsType;
import lombok.Data;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Data
public class FarmAnimals {
    private Map<AnimalsType, Integer> animals = new HashMap<>();

    public int getCount(AnimalsType type) {
        return animals.getOrDefault(type, 0);
    }

    public void add(AnimalsType type, int count) {
        animals.put(type, getCount(type) + count);
    }

    public void set(AnimalsType type, int count) {
        if (count < 0) count = 0;
        animals.put(type, count);
    }


    public void remove(AnimalsType type, int count) {
        animals.put(type, Math.max(0, getCount(type) - count));
    }
}
