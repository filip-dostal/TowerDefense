package io.github.filipdostal.towerdefense;

import io.github.filipdostal.towerdefense.enemy.Enemy;
import io.github.filipdostal.towerdefense.projectile.Projectile;
import io.github.filipdostal.towerdefense.tower.Tower;
import io.github.filipdostal.towerdefense.tower.TowerType;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class GameController {

    @FXML private BorderPane mainContainer;
    @FXML private Label moneyLabel;
    @FXML private VBox towerButtonContainer;

    private Canvas canvas;
    private GraphicsContext gc;
    private Image mapImage;
    private GameEngine gameEngine;

    private AnimationTimer gameLoop;
    private long lastUpdateNanos = 0;

    private double mouseX;
    private double mouseY;

    @FXML
    public void initialize() {
        gameEngine = new GameEngine();
        canvas = new Canvas(GameConfig.CANVAS_WIDTH, GameConfig.CANVAS_HEIGHT);
        gc = canvas.getGraphicsContext2D();
        gc.setImageSmoothing(false);
        mainContainer.setCenter(canvas);
        mapImage = new Image(getClass().getResourceAsStream(
                "/io/github/filipdostal/towerdefense/map_pngs/map.png"));

        canvas.setOnMouseClicked(event -> {
            if (gameEngine.placeTower(event.getX(), event.getY())) {
                updateMoneyLabel();
            }
            event.consume();
        });

        canvas.setOnMouseMoved(event -> {
            mouseX = event.getX();
            mouseY = event.getY();
        });

        createTowerButtons();
        updateMoneyLabel();
        startGame();
    }

    private void createTowerButtons() {
        for (TowerType type : TowerType.values()) {
            Button button = new Button(type.getDisplayName() + " ($" + type.getPrice() + ")");
            button.setMaxWidth(Double.MAX_VALUE);
            button.setOnAction(event -> selectTower(type));
            towerButtonContainer.getChildren().add(button);
        }
    }

    private void startGame() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastUpdateNanos == 0) {
                    lastUpdateNanos = now;
                    return;
                }

                double dt = Math.min((now - lastUpdateNanos) / 1_000_000_000.0, 0.05);
                lastUpdateNanos = now;

                gameEngine.update(dt);
                renderGame();
                updateMoneyLabel();
            }
        };
        gameLoop.start();
    }

    protected void renderGame() {
        gc.drawImage(mapImage, 0, 0, GameConfig.CANVAS_WIDTH, GameConfig.CANVAS_HEIGHT);
        for (Tower tower : gameEngine.getPlacedTowers()) {
            tower.render(gc);
        }

        for (Enemy enemy : gameEngine.getEnemies()) {
            enemy.render(gc);
        }

        for (Projectile bullet : gameEngine.getProjectiles()) {
            bullet.render(gc);
        }

        TowerType selectedTower = gameEngine.getSelectedTower();
        if (selectedTower != null) {
            double radius = selectedTower.getRadius();
            double range = selectedTower.getRange();
            boolean valid = gameEngine.canPlaceTower(mouseX, mouseY, radius);

            gc.setFill(valid ? Color.rgb(0, 255, 0, 0.15) : Color.rgb(255, 0, 0, 0.15));
            gc.fillOval(mouseX - range, mouseY - range, range * 2, range * 2);

            gc.setStroke(valid ? Color.LIMEGREEN : Color.RED);
            gc.strokeOval(mouseX - radius, mouseY - radius, radius * 2, radius * 2);
        }

        gc.setFill(Color.WHITE);
        gc.setFont(new Font(20));
        gc.fillText("Wave: " + gameEngine.getWaveManager().getCurrentWaveIndex() + " / " + gameEngine.getWaveManager().getNumberOfWaves(),
                GameConfig.CANVAS_WIDTH - 140, 28);

        gc.fillText("Lives: " + gameEngine.getLives() + " / " + GameConfig.STARTING_LIVES, GameConfig.CANVAS_WIDTH - 300, 28);

        switch (gameEngine.getState()) {
            case GAME_OVER: gc.fillText("Game Over", (double) GameConfig.CANVAS_WIDTH / 2, (double) GameConfig.CANVAS_HEIGHT / 2); break;
            case WON: gc.fillText("You Won!", (double) GameConfig.CANVAS_WIDTH / 2, (double) GameConfig.CANVAS_HEIGHT / 2); break;
        }
    }

    private void updateMoneyLabel() {
        moneyLabel.setText("Money: " + gameEngine.getMoney());
    }

    private void selectTower(TowerType towerType) {
        if (gameEngine.getSelectedTower() == towerType) {
            gameEngine.cancelTowerPlacement();
            return;
        }
        gameEngine.buyTower(towerType);
    }
}