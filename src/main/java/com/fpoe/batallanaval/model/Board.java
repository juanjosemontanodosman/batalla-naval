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

    public class InvalidPlacementException extends Exception {
        public InvalidPlacementException(String message) {
            super(message);
        }
    }

    public class CellAlreadyShotException extends RuntimeException {
        public CellAlreadyShotException(String message) {
            super(message);
        }
    }

    public Board() {
        grid = new Cell[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++)
            for (int col = 0; col < SIZE; col++)
                grid[row][col] = new Cell();
        ships = new ArrayList<>();
    }

    public void placeShip(Ship ship) throws InvalidPlacementException {
        if (
                ship.getCol() < 0 || ship.getCol() > 10-(ship.getOrientation() == Ship.Orientation.HORIZONTAL ? ship.getSize() : 1) ||
                ship.getRow() < 0 || ship.getRow() > 10-(ship.getOrientation() == Ship.Orientation.VERTICAL ? ship.getSize() : 1)
        ){
            throw new InvalidPlacementException("Posición fuera de rango");
        }

        for (Integer[] cell : ship.occupiedCells()){
            if (grid[cell[0]][cell[1]].hasShip()){
                throw new InvalidPlacementException("Ya hay un barco en esa ubicación");
            }
        }

        for (Integer[] cell : ship.occupiedCells()){
            grid[cell[0]][cell[1]].setShip(ship);
            grid[cell[0]][cell[1]].setState(Cell.CellState.SHIP);
        }
        ships.add(ship);
    }

    public void placeFleetRandomly(){
        boolean isBoardReady;
        do {
            isBoardReady = true;
            for (int size : FLEET) {
                try {
                    placeShip(new Ship(size, (int)(Math.random()*10), (int)(Math.random()*10), (int)(Math.random()*2) == 0 ? Ship.Orientation.HORIZONTAL : Ship.Orientation.VERTICAL));
                } catch (InvalidPlacementException e) {
                    for (int row = 0; row < SIZE; row++) {
                        for (int col = 0; col < SIZE; col++) {
                            grid[row][col].setShip(null);
                            grid[row][col].setState(Cell.CellState.EMPTY);
                        }
                    }
                    ships.clear();
                    isBoardReady = false;
                    break;
                }
            }
        } while (!isBoardReady);
    }

    public ShotResult receiveShot(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            throw new IndexOutOfBoundsException("Casilla fuera del tablero");
        }
        Cell cell = grid[row][col];
        if (cell.getState() == Cell.CellState.WATER
                || cell.getState() == Cell.CellState.HIT
                || cell.getState() == Cell.CellState.SUNK) {
            throw new CellAlreadyShotException("Casilla (" + row + "," + col + ") ya disparada");
        }

        if (!cell.hasShip()) {
            cell.setState(Cell.CellState.WATER);
            return ShotResult.AGUA;
        }

        Ship ship = cell.getShip();
        ship.registerHit();
        if (ship.isSunk()) {
            for (Integer[] c : ship.occupiedCells()) {
                grid[c[0]][c[1]].setState(Cell.CellState.SUNK);
            }
            return ShotResult.HUNDIDO;
        }
        cell.setState(Cell.CellState.HIT);
        return ShotResult.TOCADO;
    }

    public boolean allShipsSunk() {
        for (Ship ship : ships) {
            if (!ship.isSunk()) return false;
        }
        return !ships.isEmpty();
    }

    public Cell getCell(int row, int col) {
        return grid[row][col];
    }

    public ArrayList<Ship> getShips() {
        return ships;
    }
}