package io.github.filipdostal.towerdefense.enemy;

import io.github.filipdostal.towerdefense.tower.TowerType;

public enum EnemyType {
    ELECTRIC(TowerType.GROUND),
    METAL(TowerType.FIRE),
    LAVA(TowerType.WATER);

    public final TowerType weakness;

    EnemyType(TowerType weakness) {
        this.weakness = weakness;
    }
}
