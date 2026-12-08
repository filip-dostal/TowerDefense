package io.github.filipdostal.towerdefense.waveManager;

import io.github.filipdostal.towerdefense.enemy.EnemyType;

public record EnemyGroup(EnemyType type, int count, double delayBetweenSpawns) {

}
