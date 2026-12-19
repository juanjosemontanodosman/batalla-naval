package com.fpoe.batallanaval.model;


import java.io.Serializable;
import java.util.ArrayList;

/**
 * Tablero de Batalla Naval de 10x10.
 * <p>Guarda una matriz de celdas y la lista de barcos colocados. Se encarga de
 * validar la ubicación de barcos, recibir disparos y determinar si la flota fue
 * hundida.</p>
 */
public class Board implements Serializable {

    /** Resultado posible de un disparo sobre el tablero. */
    public enum ShotResult {
        /** La casilla no tenía barco. */
        AGUA,
        /** El disparo impactó un barco, pero no lo hundió. */
        TOCADO,
        /** El disparo impactó y hundió completamente el barco. */
        HUNDIDO
    }

    /** Cantidad de filas y columnas del tablero. */
    public static final int SIZE = 10;
    /** Tamaños de la flota estándar: 1x4, 2x3, 3x2 y 4x1 (10 barcos). */
    public static final int[] FLEET = {4, 3, 3, 2, 2, 2, 1, 1, 1, 1};

    /** Matriz 10x10 que representa las casillas del tablero. */
    private final Cell[][] grid;            // matriz 10x10
    /** Barcos colocados en este tablero. */
    private final ArrayList<Ship> ships;    // lista de barcos

    /**
     * Se lanza cuando un barco no puede colocarse porque queda fuera del tablero
     * o se superpone con otro barco.
     */
    public static class InvalidPlacementException extends Exception {
        /**
         * Crea la excepción con el motivo del error.
         *
         * @param message descripción de por qué la ubicación no es válida
         */
        public InvalidPlacementException(String message) {
            super(message);
        }
    }

    /**
     * Se lanza cuando se intenta disparar a una casilla que ya fue disparada.
     */
    public static class CellAlreadyShotException extends RuntimeException {
        /**
         * Crea la excepción con el motivo del error.
         *
         * @param message descripción de la casilla repetida
         */
        public CellAlreadyShotException(String message) {
            super(message);
        }
    }

    /** Crea un tablero vacío de {@value #SIZE}x{@value #SIZE}. */
    public Board() {
        grid = new Cell[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++)
            for (int col = 0; col < SIZE; col++)
                grid[row][col] = new Cell();
        ships = new ArrayList<>();
    }

    /**
     * Coloca un barco en el tablero.
     *
     * @param ship barco a colocar
     * @throws InvalidPlacementException si el barco queda fuera del tablero o se
     *                                   superpone con otro
     */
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

    /**
     * Coloca la flota completa de forma aleatoria.
     * <p>Genera posiciones y orientaciones al azar hasta que todos los barcos de
     * {@link #FLEET} queden ubicados sin salirse ni superponerse.</p>
     */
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

    /**
     * Recibe un disparo en una casilla del tablero.
     *
     * @param row fila de la casilla (0 a 9)
     * @param col columna de la casilla (0 a 9)
     * @return {@link ShotResult#AGUA} si no había barco,
     *         {@link ShotResult#TOCADO} si impactó un barco sin hundirlo,
     *         {@link ShotResult#HUNDIDO} si el impacto hundió el barco
     * @throws IndexOutOfBoundsException si la casilla está fuera del tablero
     * @throws CellAlreadyShotException  si la casilla ya había sido disparada
     */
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

    /**
     * Indica si todos los barcos del tablero fueron hundidos.
     *
     * @return {@code true} si hay barcos y todos están hundidos; {@code false} en
     *         caso contrario
     */
    public boolean allShipsSunk() {
        for (Ship ship : ships) {
            if (!ship.isSunk()) return false;
        }
        return !ships.isEmpty();
    }

    /**
     * Devuelve la celda ubicada en la posición indicada.
     *
     * @param row fila (0 a 9)
     * @param col columna (0 a 9)
     * @return la celda en esa posición
     */
    public Cell getCell(int row, int col) {
        return grid[row][col];
    }

    /**
     * Devuelve la lista de barcos colocados en el tablero.
     *
     * @return lista de barcos
     */
    public ArrayList<Ship> getShips() {
        return ships;
    }
}
