package com.fpoe.batallanaval.model;

import java.io.Serializable;
import java.util.ArrayList;

public class Ship implements Serializable {

    private final int size;
    public enum ShipType { PORTAAVIONES, SUBMARINO, DESTRUCTOR, FRAGATA }
    private final int row;        // fila inicial
    private final int col;        // columna inicial
    private final boolean horizontal;
    private int hits;

    public Ship(int size, int row, int col, boolean horizontal) {
        this.size = size;
        this.row = row;
        this.col = col;
        this.horizontal = horizontal;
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
            if (horizontal){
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

    public boolean isHorizontal() {
        return horizontal;
    }

    public int getHits() {
        return hits;
    }
}