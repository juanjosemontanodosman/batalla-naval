package com.fpoe.batallanaval.model;

import java.io.Serializable;

public class Cell implements Serializable {
    private Ship ship;     // nulo si no hay un barco ahí

    public void setShip(Ship ship) {
        this.ship = ship;
    }

    public Ship getShip() {
        return ship;
    }

    public enum CellState { EMPTY, SHIP, WATER, HIT, SUNK }
    private CellState state = CellState.EMPTY;

    public CellState getState() { return state; }
    public boolean hasShip() { return ship != null; }
    public void setState(CellState state) {
        this.state = state;
    }
}