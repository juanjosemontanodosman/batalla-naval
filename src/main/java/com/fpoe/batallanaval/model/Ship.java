package com.fpoe.batallanaval.model;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Representa un barco de la flota.
 * <p>Un barco tiene tamaño, posición inicial, orientación y un contador de
 * impactos. Se considera hundido cuando recibe tantos impactos como casillas
 * ocupa.</p>
 */
public class Ship implements Serializable {

    /** Número de casillas que ocupa el barco. */
    private final int size;

    /** Tipo de barco según su tamaño. */
    public enum ShipType {
        /** Barco de 4 casillas. */
        PORTAAVIONES,
        /** Barco de 3 casillas. */
        SUBMARINO,
        /** Barco de 2 casillas. */
        DESTRUCTOR,
        /** Barco de 1 casilla. */
        FRAGATA
    }

    /** Orientación posible al colocar un barco. */
    public enum Orientation {
        /** El barco ocupa casillas hacia la derecha. */
        HORIZONTAL,
        /** El barco ocupa casillas hacia abajo. */
        VERTICAL
    }

    /** Orientación con la que fue colocado el barco. */
    public Orientation placement;
    /** Fila inicial del barco (0 a 9). */
    private final int row;        // fila inicial
    /** Columna inicial del barco (0 a 9). */
    private final int col;        // columna inicial
    /** Cantidad de impactos recibidos. */
    private int hits;

    /**
     * Crea un barco.
     *
     * @param size      número de casillas que ocupa
     * @param row       fila inicial
     * @param col       columna inicial
     * @param placement orientación del barco
     */
    public Ship(int size, int row, int col, Orientation placement) {
        this.size = size;
        this.row = row;
        this.col = col;
        this.placement = placement;
        this.hits = 0;
    }

    /** Registra un impacto recibido por el barco. */
    public void registerHit() { hits++; }

    /**
     * Indica si el barco está hundido.
     *
     * @return {@code true} si los impactos recibidos son iguales o mayores al tamaño
     */
    public boolean isSunk() { return hits >= size; }

    /**
     * Calcula las coordenadas que ocupa el barco en el tablero.
     *
     * @return lista de coordenadas {@code [fila, columna]} ocupadas por el barco
     */
    public ArrayList<Integer[]> occupiedCells() {
        ArrayList<Integer[]> cells = new ArrayList<>();
        int currentRow = row;
        int currentCol = col;
        for (int i = 0; i < size; i++){
            cells.add(new Integer[]{currentRow, currentCol});
            if (placement == Orientation.HORIZONTAL){
                currentCol++;
            } else {
                currentRow++;
            }
        }
        return cells;
    }

    /**
     * @return el tamaño del barco
     */
    public int getSize() {
        return size;
    }

    /**
     * Determina el tipo de barco según su tamaño.
     *
     * @return el tipo correspondiente ({@link ShipType#FRAGATA},
     *         {@link ShipType#DESTRUCTOR}, {@link ShipType#SUBMARINO} o
     *         {@link ShipType#PORTAAVIONES})
     */
    public ShipType getType(){
        switch (size){
            case 1:
                return ShipType.FRAGATA;
            case 2:
                return ShipType.DESTRUCTOR;
            case 3:
                return ShipType.SUBMARINO;
            default:
                return ShipType.PORTAAVIONES;
        }
    }

    /**
     * @return la fila inicial del barco
     */
    public int getRow() {
        return row;
    }

    /**
     * @return la columna inicial del barco
     */
    public int getCol() {
        return col;
    }

    /**
     * @return la orientación del barco
     */
    public Orientation getOrientation() {
        return placement;
    }

    /**
     * @return la cantidad de impactos recibidos
     */
    public int getHits() {
        return hits;
    }
}
