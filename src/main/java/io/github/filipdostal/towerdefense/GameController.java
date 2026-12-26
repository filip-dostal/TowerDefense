package io.github.filipdostal.towerdefense;

import io.github.filipdostal.towerdefense.tower.TowerType;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class GameController {

    @FXML private BorderPane mainContainer;
    @FXML private Label moneyLabel;
    @FXML private VBox towerButtonContainer;

    private GameRenderer renderer;
    private GameEngine engine;

    private long lastUpdateNanos = 0;

    private double mouseX;
    private double mouseY;

    @FXML
    public void initialize() {
        engine = new GameEngine();

        Canvas canvas = new Canvas(GameConfig.CANVAS_WIDTH, GameConfig.CANVAS_HEIGHT);
        mainContainer.setCenter(canvas);
        Image mapImage = new Image(getClass().getResourceAsStream(
                "/io/github/filipdostal/towerdefense/map_pngs/map.png"));

        renderer = new GameRenderer(canvas.getGraphicsContext2D(), mapImage);

        canvas.setOnMouseClicked(event -> {
            if (engine.placeTower(event.getX(), event.getY())) {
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
        AnimationTimer gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastUpdateNanos == 0) {
                    lastUpdateNanos = now;
                    return;
                }

                double dt = Math.min((now - lastUpdateNanos) / 1_000_000_000.0, 0.05);
                lastUpdateNanos = now;

                engine.update(dt);
                renderer.render(engine, mouseX, mouseY);
                updateMoneyLabel();
            }
        };
        gameLoop.start();
    }

    private void updateMoneyLabel() {
        moneyLabel.setText("Money: " + engine.getMoney());
    }

    private void selectTower(TowerType towerType) {
        if (engine.getSelectedTower() == towerType) {
            engine.cancelTowerPlacement();
            return;
        }
        engine.buyTower(towerType);
    }
}