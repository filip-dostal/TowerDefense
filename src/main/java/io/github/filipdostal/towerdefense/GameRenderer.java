package io.github.filipdostal.towerdefense;

import io.github.filipdostal.towerdefense.enemy.Enemy;
import io.github.filipdostal.towerdefense.projectile.Bullet;
import io.github.filipdostal.towerdefense.projectile.Projectile;
import io.github.filipdostal.towerdefense.projectile.Rocket;
import io.github.filipdostal.towerdefense.tower.Tower;
import io.github.filipdostal.towerdefense.tower.TowerType;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class GameRenderer {
    private final GraphicsContext gc;
    private final Image mapImage;

    public GameRenderer(GraphicsContext gc, Image mapImage) {
        this.gc = gc;
        this.mapImage = mapImage;

        gc.setImageSmoothing(false);
    }

    public void render(GameEngine engine, double mouseX, double mouseY) {
        gc.drawImage(mapImage, 0, 0, GameConfig.CANVAS_WIDTH, GameConfig.CANVAS_HEIGHT);
        for (Tower tower : engine.getPlacedTowers()) {
            drawTower(tower);
        }

        for (Enemy enemy : engine.getEnemies()) {
            drawEnemy(enemy);
        }

        for (Projectile projectile : engine.getProjectiles()) {
            drawProjectile(projectile);
        }

        TowerType selectedTower = engine.getSelectedTower();
        if (selectedTower != null) {
            double radius = selectedTower.getRadius();
            double range = selectedTower.getRange();
            boolean valid = engine.canPlaceTower(mouseX, mouseY, radius);

            gc.setFill(valid ? Color.rgb(0, 255, 0, 0.15) : Color.rgb(255, 0, 0, 0.15));
            gc.fillOval(mouseX - range, mouseY - range, range * 2, range * 2);

            gc.setStroke(valid ? Color.LIMEGREEN : Color.RED);
            gc.strokeOval(mouseX - radius, mouseY - radius, radius * 2, radius * 2);
        }

        gc.setFill(Color.WHITE);
        gc.setFont(new Font(20));
        gc.fillText("Wave: " + engine.getWaveManager().getCurrentWaveIndex() + " / " + engine.getWaveManager().getNumberOfWaves(),
                GameConfig.CANVAS_WIDTH - 140, 28);

        gc.fillText("Lives: " + engine.getLives() + " / " + GameConfig.STARTING_LIVES, GameConfig.CANVAS_WIDTH - 300, 28);

        switch (engine.getState()) {
            case GAME_OVER: gc.fillText("Game Over", (double) GameConfig.CANVAS_WIDTH / 2, (double) GameConfig.CANVAS_HEIGHT / 2); break;
            case WON: gc.fillText("You Won!", (double) GameConfig.CANVAS_WIDTH / 2, (double) GameConfig.CANVAS_HEIGHT / 2); break;
        }
    }

    private void drawEnemy(Enemy enemy) {
        Color color = switch (enemy.getType()) {
            case ELECTRIC -> Color.YELLOW;
            case TANK -> Color.SILVER;
            case LAVA -> Color.RED;
        };

        double drawX = enemy.getX() - (enemy.getWidth() / 2);
        double drawY = enemy.getY() - (enemy.getHeight() / 2);

        gc.setFill(color);
        gc.fillRect(drawX, drawY, enemy.getWidth(), enemy.getHeight());
    }

    private Color towerColor(TowerType type) {
        return switch (type) {
            case GROUND -> Color.TAN;
            case RAPID -> Color.ORANGE;
            case ROCKET -> Color.PURPLE;
        };
    }

    private void drawTower(Tower tower) {
        double size = tower.getSize();
        double drawX = tower.getCenterX() - (size / 2.0);
        double drawY = tower.getCenterY() - (size / 2.0);

        gc.setFill(towerColor(tower.getType()));
        gc.fillRect(drawX, drawY, size, size);
    }

    private void drawProjectile(Projectile projectile) {
        switch (projectile) {
            case Bullet bullet -> drawBullet(bullet);
            case Rocket rocket -> drawRocket(rocket);
            default -> {}
        }
    }

    private void drawBullet(Bullet bullet) {
        gc.setFill(towerColor(bullet.getTowerType()));
        gc.fillOval(bullet.getX() - 4, bullet.getY() - 4, 8, 8);
    }

    private void drawRocket(Rocket rocket) {
        if (!rocket.isExploding()) {
            gc.setFill(Color.DARKORANGE);
            gc.fillOval(rocket.getX() - 5, rocket.getY() - 5, 10, 10);
            return;
        }

        double progress = rocket.getExplosionProgress();
        double radius = rocket.getSplashRadius() * (0.4 + 0.6 * progress);
        double opacity = 0.45 * (1.0 - progress);
        double x = rocket.getImpactX();
        double y = rocket.getImpactY();

        gc.setFill(Color.rgb(255, 140, 0, opacity));
        gc.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        gc.setStroke(Color.rgb(255, 220, 100, opacity));
        gc.strokeOval(x - radius, y - radius, radius * 2, radius * 2);
    }
}
