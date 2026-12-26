package io.github.filipdostal.towerdefense.projectile;

import io.github.filipdostal.towerdefense.enemy.Enemy;
import io.github.filipdostal.towerdefense.tower.TowerType;

public class Bullet extends Projectile {
    private final TowerType towerType;

    public Bullet(double x, double y, Enemy target, int damage, TowerType towerType) {
        super(x, y, target, 300.0, damage);
        this.towerType = towerType;
    }

    @Override
    protected void onHit() {
        if (target != null) {
            target.dealDamage(damage, towerType);
            active = false;
        }
    }

    public TowerType getTowerType() {
        return towerType;
    }
}
