package io.github.filipdostal.towerdefense;

import io.github.filipdostal.towerdefense.waveManager.EnemyGroup;
import io.github.filipdostal.towerdefense.waveManager.Wave;
import io.github.filipdostal.towerdefense.waveManager.WaveManager;
import io.github.filipdostal.towerdefense.enemy.Enemy;
import io.github.filipdostal.towerdefense.enemy.EnemyType;
import io.github.filipdostal.towerdefense.projectile.Projectile;
import io.github.filipdostal.towerdefense.tower.RapidTower;
import io.github.filipdostal.towerdefense.tower.GroundTower;
import io.github.filipdostal.towerdefense.tower.Tower;
import io.github.filipdostal.towerdefense.tower.TowerType;
import io.github.filipdostal.towerdefense.tower.RocketTower;

import java.util.ArrayList;
import java.util.List;

public class GameEngine {
    private final List<Tower> placedTowers = new ArrayList<>();
    private TowerType towerToPlace = null;
    private int money = GameConfig.STARTING_MONEY;
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private final Map map;
    private final WaveManager waveManager;
    private int lives = GameConfig.STARTING_LIVES;
    private GameState state = GameState.PLAYING;

    public GameEngine() {
        map = new Map(GameConfig.MAP_GRID_PATH, GameConfig.CANVAS_WIDTH, GameConfig.CANVAS_HEIGHT);

        List<Wave> waves = List.of(
                new Wave(List.of(
                        new EnemyGroup(EnemyType.ELECTRIC, 1, 0.85),
                        new EnemyGroup(EnemyType.TANK, 1, 0.85),
                        new EnemyGroup(EnemyType.LAVA, 1, 0.85)
                ), 50),
                new Wave(List.of(
                        new EnemyGroup(EnemyType.ELECTRIC, 2, 0.85),
                        new EnemyGroup(EnemyType.TANK, 2, 0.85),
                        new EnemyGroup(EnemyType.LAVA, 1, 0.85)
                ), 60),
                new Wave(List.of(
                        new EnemyGroup(EnemyType.ELECTRIC, 3, 0.85),
                        new EnemyGroup(EnemyType.TANK, 3, 0.85),
                        new EnemyGroup(EnemyType.LAVA, 2, 0.85)
                ), 75)
        );
        waveManager = new WaveManager(waves, map.getWaypoints());
    }

    public void update(double dt) {
        if (state != GameState.PLAYING) {
            return;
        }

        money += waveManager.update(enemies, dt);
        updateEnemies(dt);
        updateTowers(dt);
        updateBullets(dt);
        deleteDeadEnemies();
        checkGameState();
    }

    private void checkGameState() {
        if (lives <= 0) {
            state = GameState.GAME_OVER;
        } else if (waveManager.isCompleted()) {
            state = GameState.WON;
        }
    }

    private void updateEnemies(double dt) {
        for (Enemy enemy : enemies) {
            enemy.move(dt);
        }
    }

    private void deleteDeadEnemies() {
        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);

            if (!enemy.isAlive()) {
                money += enemy.getReward();
                enemies.remove(i);
            } else if (enemy.hasReachedEnd()) {
                enemies.remove(i);
                lives = Math.max(0, lives - 1);
            }
        }
    }

    private void updateTowers(double dt) {
        for (Tower tower : placedTowers) {
            Projectile fired = tower.updateProjectile(enemies, dt);
            if (fired != null) {
                projectiles.add(fired);
            }
        }
    }

    private void updateBullets(double dt) {
        for (int i = projectiles.size() - 1; i >= 0; i--) {
            Projectile projectile = projectiles.get(i);
            Enemy target = projectile.getTarget();

            if (target != null && (!enemies.contains(target) || !target.isAlive())) {
                projectiles.remove(i);
                continue;
            }

            projectile.move(dt);

            if (!projectile.isActive()) {
                projectiles.remove(i);
            }
        }
    }

    public void buyTower(TowerType towerType) {
        if (state != GameState.PLAYING) return;
        if (money >= towerType.getPrice()) {
            towerToPlace = towerType;
        } else {
            System.out.println("not enough money");
        }
    }

    public boolean placeTower(double x, double y) {
        if (towerToPlace == null) {
            return false;
        }

        if (!canPlaceTower(x, y, towerToPlace.getRadius())) {
            return false;
        }

        placedTowers.add(createTower(towerToPlace, x, y));
        money -= towerToPlace.getPrice();
        towerToPlace = null;
        return true;
    }

    public boolean canPlaceTower(double x, double y, double radius) {
        if (x - radius <= 0 || x + radius >= GameConfig.CANVAS_WIDTH
                || y - radius <= 0 || y + radius >= GameConfig.CANVAS_HEIGHT) {
            return false;
        }

        if (!map.isAreaBuildable(x, y, radius)) {
            return false;
        }

        for (Tower tower : placedTowers) {
            double distance = Math.hypot(x - tower.getCenterX() , y - tower.getCenterY());
            if (distance < radius + tower.getRadius()) {
                return false;
            }
        }
        return true;
    }

    private Tower createTower(TowerType type, double x, double y) {
        return switch (type) {
            case GROUND -> new GroundTower(x, y);
            case RAPID -> new RapidTower(x, y);
            case ROCKET -> new RocketTower(x, y);
        };
    }

    public void cancelTowerPlacement() {
        towerToPlace = null;
    }

    public List<Tower> getPlacedTowers() {
        return List.copyOf(placedTowers);
    }

    public int getMoney() {
        return money;
    }

    public List<Enemy> getEnemies() {
        return List.copyOf(enemies);
    }

    public List<Projectile> getProjectiles() {
        return List.copyOf(projectiles);
    }

    public boolean hasSelectedTower() {
        return towerToPlace != null;
    }

    public TowerType getSelectedTower() {
        return towerToPlace;
    }

    public WaveManager getWaveManager() {
        return waveManager;
    }

    public GameState getState() {
        return state;
    }

    public int getLives() {
        return lives;
    }
}
