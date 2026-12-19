package com.fpoe.batallanaval.model;

import java.io.Serializable;
import java.util.ArrayList;

public class Board implements Serializable {

    public enum ShotResult {
        AGUA,
        TOCADO,
        HUNDIDO
    }

    public static final int SIZE = 10;
    public static final int[] FLEET = {4, 3, 3, 2, 2, 2, 1, 1, 1, 1};

    private final Cell[][] grid;            // matriz 10x10
    private final ArrayList<Ship> ships;    // lista de barcos

    public Board() {
        grid = new Cell[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++)
            for (int col = 0; col < SIZE; col++)
                grid[row][col] = new Cell();
        ships = new ArrayList<>();
    }

    public boolean allShipsSunk() {
        for (Ship ship : ships) {
            if (!ship.isSunk()) return false;
        }
        return !ships.isEmpty();
    }

    public Cell getCell(int row, int col) { return grid[row][col]; }
    public ArrayList<Ship> getShips() { return ships; }
}