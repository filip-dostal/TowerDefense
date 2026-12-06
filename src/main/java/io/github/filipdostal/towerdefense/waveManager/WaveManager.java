package io.github.filipdostal.towerdefense.waveManager;

import io.github.filipdostal.towerdefense.enemy.Enemy;
import io.github.filipdostal.towerdefense.enemy.EnemyType;
import io.github.filipdostal.towerdefense.enemy.Zombie;

import java.awt.geom.Point2D;
import java.util.*;

public class WaveManager {
    public record EnemyToSpawn(EnemyType type, int delay) {}

    private enum State {DELAY_BEFORE_START, SPAWNING, WAITING_FOR_CLEAR, COMPLETED }

    private State state = State.DELAY_BEFORE_START;
    private int currentWaveIndex = -1;
    private int timer = 180;
    private final Queue<EnemyToSpawn> enemiesToSpawn = new LinkedList<>();

    private final List<Wave> waves;

    private final List<Point2D> waypoints;

    public WaveManager(List<Wave> waves, List<Point2D> waypoints) {
        this.waves = waves;
        this.waypoints = waypoints;
    }

    public int update(List<Enemy> enemies) {
        switch (state) {
            case DELAY_BEFORE_START -> {
                timer--;
                if (timer <= 0) {
                    startWave();
                }
            }
            case SPAWNING -> {
                timer--;
                if (enemiesToSpawn.isEmpty()) {
                    state = State.WAITING_FOR_CLEAR;
                }
                if (timer <= 0) {
                    EnemyToSpawn enemyToSpawn = enemiesToSpawn.poll();
                    enemies.add(createEnemy(enemyToSpawn));
                    timer = enemyToSpawn.delay;
                }
            }
            case WAITING_FOR_CLEAR -> {
                if (!enemies.isEmpty()) {
                    return 0;
                }
                if (currentWaveIndex < waves.size() - 1) {
                    state = State.DELAY_BEFORE_START;
                    timer = 180;
                } else {
                    state = State.COMPLETED;
                }
                return waves.get(currentWaveIndex).reward();
            }
        }
        return 0;
    }

    private void startWave() {
        if (currentWaveIndex >= waves.size() - 1) {
            return;
        }

        currentWaveIndex++;

        Wave wave = waves.get(currentWaveIndex);

        for (EnemyGroup enemyGroup : wave.enemyGroups()) {
            for (int i = enemyGroup.count(); i > 0; i--) {
                enemiesToSpawn.add(new EnemyToSpawn(enemyGroup.type(), enemyGroup.delayBetweenSpawns()));
            }
        }

        timer = 0;
        state = State.SPAWNING;
    }

    private Enemy createEnemy(EnemyToSpawn enemyToSpawn) {
        EnemyType type = enemyToSpawn.type;
        return switch (type) {
            case ZOMBIE -> new Zombie(waypoints);
        };
    }

    public boolean isCompleted() {
        return state == State.COMPLETED;
    }

    public int getCurrentWaveIndex() {
        return currentWaveIndex + 1;
    }

    public int getNumberOfWaves() {
        return waves.size();
    }
}
