package com.fpoe.batallanaval.model;

import java.io.Serializable;

public class Cell implements Serializable {
    private Ship ship;     // nulo si no hay un barco ahí
    private boolean shot;

    public boolean hasShip() { return ship != null; }
    public boolean isShot() { return shot; }

    public void setShot(boolean shot) {
        this.shot = shot;
    }
}