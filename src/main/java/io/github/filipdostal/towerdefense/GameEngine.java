package io.github.filipdostal.towerdefense;

import io.github.filipdostal.towerdefense.enemy.Enemy;
import io.github.filipdostal.towerdefense.enemy.Zombie;
import io.github.filipdostal.towerdefense.projectile.Projectile;
import io.github.filipdostal.towerdefense.tower.Tower;
import io.github.filipdostal.towerdefense.tower.TowerTest;
import io.github.filipdostal.towerdefense.tower.TowerType;

import javafx.animation.AnimationTimer;

import java.awt.geom.Point2D;
import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GameEngine {
    private final GameController controller;
    private final List<Tower> placedTowers = new ArrayList<>();
    private TowerType towerToPlace = null;
    private int playerMoney = GameConfig.STARTING_MONEY;
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private List<Point2D> waypoints = new ArrayList<>();
    char[][] grid;

    public GameEngine(GameController controller) {
        this.controller = controller;
        grid = createGrid();
        waypoints = loadWaypoints(grid);
    }

    public void startGame() {
        AnimationTimer gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                updateEnemies();
                updateTowers();
                updateBullets();
                deleteDeadEnemies();

                controller.renderGame();
            }
        };

        Enemy zombie1 = new Zombie(waypoints, 1);
        enemies.add(zombie1);
        gameLoop.start();
    }

    private void updateEnemies() {
        for (Enemy enemy : enemies) {
            enemy.move();
        }
    }

    private void deleteDeadEnemies() {
        enemies.removeIf(enemy -> !enemy.isAlive());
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
        if (x - radius <= 0  || x + radius >= GameConfig.CANVAS_WIDTH
                || y - radius <= 0 || y + radius >= GameConfig.CANVAS_HEIGHT) {
            return false;
        }

        if (isUnplaceable(x, y) || isUnplaceable(x + radius, y + radius) || isUnplaceable(x + radius, y - radius)
                || isUnplaceable(x - radius, y + radius) || isUnplaceable(x - radius, y - radius)) {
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

    private boolean isUnplaceable(double x, double y) {
        int col = (int) (x / GameConfig.TILE_WIDTH);
        int row = (int) (y / GameConfig.TILE_HEIGHT);
        return grid[row][col] != '0';
    }

    private Tower createTower(TowerType type, double x, double y) {
        return switch (type) {
            case TOWERTEST -> new TowerTest(x, y);
        };
    }

    public void cancleTowerPlacement() {
        towerToPlace = null;
    }

    public List<Tower> getPlacedTowers() {
        return List.copyOf(placedTowers);
    }

    public int getPlayerMoney() {
        return playerMoney;
    }

    public List<Enemy> getEnemies() {
        return List.copyOf(enemies);
    }

    public List<Projectile> getProjectiles() {
        return List.copyOf(projectiles);
    }

    private char[][] createGrid() {
        char[][] grid = new char[24][32];

        try (BufferedReader br = new BufferedReader(new java.io.InputStreamReader(GameEngine.class.getResourceAsStream(GameConfig.MAP_GRID_PATH)))) {
            String line;
            int row = 0;
            while ((line = br.readLine()) != null) {
                for (int col = 0; col < line.length(); col++) {
                    grid[row][col] = line.charAt(col);
                }
                row++;
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return grid;
    }

    private List<Point2D> loadWaypoints(char[][] grid) {
        Point2D[] orderedPoints = new Point2D[6];

        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[0].length; col++) {
                char symbol = grid[row][col];

                int x = (int) ((col + 0.5) * GameConfig.TILE_WIDTH);
                int y = (int) ((row + 0.5) * GameConfig.TILE_HEIGHT);

                if (symbol == 's') {
                    orderedPoints[0] = new Point2D.Double(x, y);
                } else if (Character.isDigit(symbol) && symbol != '0' && symbol != '1') {
                    int index = Character.getNumericValue(symbol);
                    orderedPoints[index - 1] = new Point2D.Double(x, y);
                } else if (symbol == 'e') {
                    orderedPoints[5] =  new Point2D.Double(x, y);
                }
            }
        }

        return new ArrayList<>(Arrays.asList(orderedPoints));
    }

    public boolean hasSelectedTower() {
        return towerToPlace != null;
    }

    public TowerType getSelectedTower() {
        return towerToPlace;
    }

}
