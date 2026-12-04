package io.github.filipdostal.towerdefense;

import io.github.filipdostal.towerdefense.enemy.Enemy;
import io.github.filipdostal.towerdefense.enemy.Zombie;
import io.github.filipdostal.towerdefense.projectile.Projectile;
import io.github.filipdostal.towerdefense.tower.Tower;
import io.github.filipdostal.towerdefense.tower.TowerTest;
import io.github.filipdostal.towerdefense.tower.TowerType;

import java.util.ArrayList;
import java.util.List;

public class GameEngine {
    private final List<Tower> placedTowers = new ArrayList<>();
    private TowerType towerToPlace = null;
    private int playerMoney = GameConfig.STARTING_MONEY;
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private int currentWave = 0;
    private int zombiesToSpawn = 0;
    private int spawnTimer = 0;
    private final Map map;

    public GameEngine() {
        map = new Map(GameConfig.MAP_GRID_PATH, GameConfig.CANVAS_WIDTH, GameConfig.CANVAS_HEIGHT);
    }

    public void update() {
        updateWaves();
        updateEnemies();
        updateTowers();
        updateBullets();
        deleteDeadEnemies();
    }

    private void updateWaves() {
        // start the next wave when all zombies from the last wave are gone
        if (zombiesToSpawn == 0 && enemies.isEmpty() && currentWave < GameConfig.MAX_WAVES) {
            currentWave++;
            zombiesToSpawn = currentWave; // wave 1 has 1 zombie, wave 2 has 2, ...
            spawnTimer = 180; // wait 3 seconds before the wave starts
        }

        // send the zombies one by one, one every second
        if (zombiesToSpawn > 0) {
            spawnTimer--;
            if (spawnTimer <= 0) {
                enemies.add(new Zombie(map.getWaypoints(), 1));
                zombiesToSpawn--;
                spawnTimer = 60;
            }
        }
    }

    private void updateEnemies() {
        for (Enemy enemy : enemies) {
            enemy.move();
        }
    }

    private void deleteDeadEnemies() {
        // zombies that walked to the end are deleted too, so the next wave can start
        enemies.removeIf(enemy -> !enemy.isAlive() || enemy.hasReachedEnd());
    }

    private void updateTowers() {
        for (Tower tower : placedTowers) {
            Projectile fired = tower.updateProjectile(enemies);
            if (fired != null) {
                projectiles.add(fired);
            }
        }
    }

    private void updateBullets() {
        for (int i = projectiles.size() - 1; i >= 0; i--) {
            Projectile projectile = projectiles.get(i);

            if (!enemies.contains(projectile.getTarget()) || projectile.getTarget().getHealth() <= 0) {
                projectiles.remove(i);
                continue;
            }

            projectile.move();

            if (!projectile.isActive()) {
                projectiles.remove(i);
            }
        }
    }

    public void buyTower(TowerType towerType) {
        if (playerMoney >= towerType.getPrice()) {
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
        playerMoney -= towerToPlace.getPrice();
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
            case TOWERTEST -> new TowerTest(x, y);
        };
    }

    public void cancletowerplacement() {
        towerToPlace = null;
    }

    public List<Tower> getPlacedTowers() {
        return List.copyOf(placedTowers);
    }

    public int getPlayerMoney() {
        return playerMoney;
    }

    public int getCurrentWave() {
        return currentWave;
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

}
