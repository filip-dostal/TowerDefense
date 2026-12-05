package io.github.filipdostal.towerdefense.waveManager;

import java.util.List;

public record Wave(List<EnemyGroup> enemyGroups, int reward) {

}
