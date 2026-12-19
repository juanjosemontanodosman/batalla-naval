package com.fpoe.batallanaval.facade;

import com.fpoe.batallanaval.model.*;
import java.io.Serializable;

/** Coordina la colocación y los turnos sin depender de JavaFX. */
public final class GameFacade implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Model model = new Model();
    private final String nickname;
    private boolean started;
    private boolean playerTurn = true;

    /** Crea una partida y genera una sola vez la flota rival.
     * @param name nombre del jugador */
    public GameFacade(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Escribe tu nickname");
        nickname = name.strip();
        model.placeMachineFleetRandomly();
    }

    /** Coloca un barco disponible.
     * @param row fila inicial
     * @param col columna inicial
     * @param size tamaño del barco
     * @param horizontal orientación horizontal si es verdadero
     * @throws Board.InvalidPlacementException si la ubicación es inválida */
    public void placeShip(int row, int col, int size, boolean horizontal)
            throws Board.InvalidPlacementException {
        if (started) throw new IllegalStateException("La batalla ya comenzó");
        int remaining = 0;
        for (int n : Board.FLEET) if (n == size) remaining++;
        for (Ship s : getPlayerBoard().getShips()) if (s.getSize() == size) remaining--;
        if (remaining <= 0) throw new IllegalArgumentException("Barco no disponible");
        getPlayerBoard().placeShip(new Ship(size, row, col,
                horizontal ? Ship.Orientation.HORIZONTAL : Ship.Orientation.VERTICAL));
    }

    /** Inicia la batalla únicamente con la flota completa. */
    public void start() {
        if (started || getPlayerBoard().getShips().size() != Board.FLEET.length)
            throw new IllegalStateException("Verifica la flota y el estado de la partida");
        started = true;
    }

    /** Valida la fase y el turno antes de disparar.
     * @param human verdadero para el jugador */
    private void checkTurn(boolean human) {
        if (!started || getWinner() != null || playerTurn != human)
            throw new IllegalStateException("No se puede disparar en este momento");
    }

    /** Realiza un disparo humano.
     * @param row fila objetivo
     * @param col columna objetivo
     * @return resultado del disparo */
    public Board.ShotResult playerShoots(int row, int col) {
        checkTurn(true);
        Board.ShotResult result = model.playerShoots(row, col);
        playerTurn = result != Board.ShotResult.AGUA;
        return result;
    }

    /** @return un único disparo de la máquina con sus coordenadas */
    public Model.MachineShot machineShoots() {
        checkTurn(false);
        Model.MachineShot shot = model.machineShoots();
        playerTurn = shot.result == Board.ShotResult.AGUA;
        return shot;
    }

    /** @return cantidad de barcos enemigos hundidos */
    public int getSunkCount() {
        int count = 0;
        for (Ship ship : getMachineBoard().getShips()) if (ship.isSunk()) count++;
        return count;
    }
    /** @return nombre del jugador */
    public String getNickname() { return nickname; }
    /** @return verdadero si corresponde jugar al humano */
    public boolean isPlayerTurn() { return playerTurn; }
    /** @return ganador o null si la batalla continúa */
    public String getWinner() { return model.getWinner(); }
    /** @return tablero humano para consulta */
    public Board getPlayerBoard() { return model.getPlayerBoard(); }
    /** @return tablero rival para consulta */
    public Board getMachineBoard() { return model.getMachineBoard(); }
}
