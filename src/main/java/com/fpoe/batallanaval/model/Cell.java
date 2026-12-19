package com.fpoe.batallanaval.model;

import java.io.Serializable;

public class Cell implements Serializable {
    private Ship ship;     // nulo si no hay un barco ahí
    public enum CellState { EMPTY, SHIP, WATER, HIT, SUNK }
    private CellState state = CellState.EMPTY;

    public CellState getState() { return state; }

    public void setState(CellState state) {
        this.state = state;
    }
}