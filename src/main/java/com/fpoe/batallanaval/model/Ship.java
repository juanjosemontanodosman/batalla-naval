package com.fpoe.batallanaval.model;

import java.io.Serializable;
import java.util.ArrayList;

public class Ship implements Serializable {

    private final int size;
    public enum ShipType { PORTAAVIONES, SUBMARINO, DESTRUCTOR, FRAGATA }
    public enum Orientation { HORIZONTAL, VERTICAL }
    public Orientation placement;
    private final int row;        // fila inicial
    private final int col;        // columna inicial
    private int hits;

    public Ship(int size, int row, int col, Orientation placement) {
        this.size = size;
        this.row = row;
        this.col = col;
        this.placement = placement;
        this.hits = 0;
    }

    public void registerHit() { hits++; }
    public boolean isSunk() { return hits >= size; }

    /** Returns the coordinates of the ship, relative to the top left corner of the board */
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

    public int getSize() {
        return size;
    }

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


    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public Orientation getOrientation() {
        return placement;
    }

    public int getHits() {
        return hits;
    }
}