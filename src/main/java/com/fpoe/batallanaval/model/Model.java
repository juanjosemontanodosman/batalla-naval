package com.fpoe.batallanaval.model;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Modelo principal del juego Batalla Naval.
 * <p>Contiene el estado de la partida: el tablero del jugador, el tablero de la
 * máquina, la estrategia de disparo y la lista de casillas disponibles para la
 * máquina. Actúa como punto de acceso para las acciones del juego.</p>
 */
public class Model implements Serializable {

    /** Tablero donde el jugador ubica su flota. */
    private final Board playerBoard;
    /** Tablero donde la máquina ubica su flota. */
    private final Board machineBoard;
    /** Estrategia usada por la máquina para elegir disparos. */
    private final ShootingStrategy machineStrategy;
    /** Casillas del tablero del jugador que la máquina aún no ha disparado. */
    private final ArrayList<Integer[]> machineAvailableShots; // lista sin disparar de la máquina

    /**
     * Crea un nuevo modelo de juego con tableros vacíos y estrategia aleatoria.
     */
    public Model() {
        this.playerBoard = new Board();
        this.machineBoard = new Board();
        this.machineStrategy = new RandomShootingStrategy();
        this.machineAvailableShots = new ArrayList<>();
        resetAvailableShots();
    }

    /**
     * Reinicia la lista de casillas disponibles para los disparos de la máquina.
     */
    private void resetAvailableShots() {
        machineAvailableShots.clear();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                machineAvailableShots.add(new Integer[]{row, col});
            }
        }
    }

    /**
     * Coloca aleatoriamente la flota de la máquina en su tablero.
     */
    public void placeMachineFleetRandomly() {
        machineBoard.placeFleetRandomly();
    }

    /**
     * Ejecuta un disparo del jugador sobre el tablero de la máquina.
     *
     * @param row fila objetivo (0 a 9)
     * @param col columna objetivo (0 a 9)
     * @return resultado del disparo
     * @throws Board.CellAlreadyShotException si la casilla ya fue disparada
     */
    public Board.ShotResult playerShoots(int row, int col) {
        return machineBoard.receiveShot(row, col);
    }

    /**
     * Representa el resultado de un disparo realizado por la máquina.
     */
    public static class MachineShot implements Serializable{
        /** Coordenada disparada {@code [fila, columna]}. */
        public Integer[] target;
        /** Resultado del disparo. */
        public Board.ShotResult result;

        /**
         * Crea un registro del disparo de la máquina.
         *
         * @param target coordenada disparada
         * @param result resultado obtenido
         */
        MachineShot (Integer[] target, Board.ShotResult result){
            this.target = target;
            this.result = result;
        }
    }

    /**
     * Ejecuta un disparo de la máquina sobre el tablero del jugador usando la
     * estrategia configurada.
     *
     * @return información del disparo realizado (coordenada y resultado)
     */
    public MachineShot machineShoots() {
        Integer[]  target = machineStrategy.chooseTarget(machineAvailableShots);
        Board.ShotResult result = playerBoard.receiveShot(target[0], target[1]);
        return new MachineShot(target, result);
    }

    /**
     * Indica el ganador de la partida, si ya existe.
     *
     * @return {@code "PLAYER"} si la flota de la máquina fue hundida,
     *         {@code "MACHINE"} si la flota del jugador fue hundida,
     *         o {@code null} si aún no hay ganador
     */
    public String getWinner() {
        if (machineBoard.allShipsSunk()) return "PLAYER";
        if (playerBoard.allShipsSunk()) return "MACHINE";
        return null;
    }

    public Board getPlayerBoard() { return playerBoard; }
    public Board getMachineBoard() { return machineBoard; }
}
