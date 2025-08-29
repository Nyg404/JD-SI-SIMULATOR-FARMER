package io.github.nyg404.farm;

import io.github.nyg404.farm.modules.FarmAnimals;
import io.github.nyg404.farm.modules.FarmStats;
import lombok.Getter;

@Getter
public class FarmModules {
    private final FarmStats stats;
    private final FarmAnimals animals;
    public FarmModules() {
        this.stats = new FarmStats();
        this.animals = new FarmAnimals();
    }
}
