package io.github.nyg404.farmenum;

public enum HarvestType {
    // Базовые культуры (уровень 0)
    WHEAT(0),
    CORN(0),
    CARROT(0),
    POTATO(0),
    RICE(0),

    // Бобовые (уровень 5)
    BEAN(5),
    PEA(5),

    // Орехи (уровень 20)
    ALMOND(20),
    WALNUT(20);

    private final int minLevel;

    HarvestType(int minLevel) {
        this.minLevel = minLevel;
    }

    public int getMinLevel() {
        return minLevel;
    }
}
