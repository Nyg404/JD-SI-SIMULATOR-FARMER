package io.github.nyg404.farm;

import io.github.nyg404.farm.modules.FarmAnimals;
import io.github.nyg404.farm.modules.FarmInventory;
import io.github.nyg404.farm.modules.FarmStats;
import io.github.nyg404.farmenum.AnimalsType;
import lombok.Getter;

@Getter
public class FarmModules {
    private final FarmStats stats;
    private final FarmInventory<AnimalsType> animals;
    public FarmModules() {
        this.stats = new FarmStats();
        this.animals = new FarmInventory<>(AnimalsType.class);
    }
}
