module io.github.filipdostal.towerdefense {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires javafx.graphics;


    opens io.github.filipdostal.towerdefense to javafx.fxml;
    exports io.github.filipdostal.towerdefense;
    exports io.github.filipdostal.towerdefense.enemy;
    opens io.github.filipdostal.towerdefense.enemy to javafx.fxml;
    exports io.github.filipdostal.towerdefense.tower;
    opens io.github.filipdostal.towerdefense.tower to javafx.fxml;
    exports io.github.filipdostal.towerdefense.projectile;
    opens io.github.filipdostal.towerdefense.projectile to javafx.fxml;
    exports io.github.filipdostal.towerdefense.waveManager;
    opens io.github.filipdostal.towerdefense.waveManager to javafx.fxml;
}