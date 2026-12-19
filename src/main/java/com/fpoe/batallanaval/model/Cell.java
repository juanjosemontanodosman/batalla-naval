package com.fpoe.batallanaval.model;

import java.io.Serializable;

/**
 * Representa una casilla del tablero.
 * <p>Una celda puede contener un barco y guarda su estado actual (vacía, con
 * barco, agua, tocada o hundida).</p>
 */
public class Cell implements Serializable {
    /** Barco que ocupa esta celda; {@code null} si no hay barco. */
    private Ship ship;     // nulo si no hay un barco ahí

    /**
     * Asigna el barco que ocupa esta celda.
     *
     * @param ship barco a asociar, o {@code null} si queda vacía
     */
    public void setShip(Ship ship) {
        this.ship = ship;
    }

    /**
     * @return el barco que ocupa la celda, o {@code null} si no hay ninguno
     */
    public Ship getShip() {
        return ship;
    }

    /** Estado posible de una celda durante la partida. */
    public enum CellState {
        /** La celda está vacía y no ha sido disparada. */
        EMPTY,
        /** La celda tiene un barco y no ha sido disparada. */
        SHIP,
        /** La celda fue disparada y no había barco. */
        WATER,
        /** La celda fue disparada e impactó un barco. */
        HIT,
        /** La celda pertenece a un barco que fue hundido. */
        SUNK
    }
    /** Estado actual de la celda. */
    private CellState state = CellState.EMPTY;

    /**
     * @return el estado actual de la celda
     */
    public CellState getState() { return state; }

    /**
     * Indica si la celda tiene un barco asignado.
     *
     * @return {@code true} si hay un barco en la celda
     */
    public boolean hasShip() { return ship != null; }

    /**
     * Cambia el estado de la celda.
     *
     * @param state nuevo estado
     */
    public void setState(CellState state) {
        this.state = state;
    }
}
