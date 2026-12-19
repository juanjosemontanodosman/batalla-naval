package com.fpoe.batallanaval.controller;

import com.fpoe.batallanaval.facade.GameFacade;
import com.fpoe.batallanaval.model.Board;
import com.fpoe.batallanaval.model.Ship;
import com.fpoe.batallanaval.view.BoardView;
import com.fpoe.batallanaval.view.MarkerType;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.util.Duration;

/** Conecta los dos tableros con las reglas de turno del Facade. */
public class GameController {
    @FXML private BoardView playerBoard;
    @FXML private BoardView enemyBoard;
    @FXML private Label playerLabel;
    @FXML private Label turnLabel;
    @FXML private Label messageLabel;
    @FXML private Label sunkLabel;
    private GameFacade game;
    private final PauseTransition delay = new PauseTransition(Duration.millis(850));

    /** Inicializa la vista sin volver a generar los barcos.
     * @param game partida iniciada o recuperada */
    public void initGame(GameFacade game) {
        this.game = game;
        playerLabel.setText("Capitán: " + game.getNickname());
        playerBoard.setMouseTransparent(true);
        enemyBoard.setOnCellClicked(this::shoot);
        delay.setOnFinished(event -> machineTurn());
        refresh();
    }

    /** Ignora clics fuera de turno y conserva el turno si se repite una casilla. */
    private void shoot(int row, int col) {
        if (!game.isPlayerTurn() || game.getWinner() != null) return;
        switch (game.getMachineBoard().getCell(row, col).getState()) {
            case WATER, HIT, SUNK -> {
                messageLabel.setText("Ya disparaste allí. Elige otra casilla.");
                return;
            }
            default -> { }
        }
        var result = game.playerShoots(row, col);
        afterShot("Tu disparo", row, col, result);
    }

    /** Ejecuta un solo disparo sin bloquear el hilo de JavaFX. */
    private void machineTurn() {
        if (game.isPlayerTurn() || game.getWinner() != null) return;
        var shot = game.machineShoots();
        afterShot("Máquina", shot.target[0], shot.target[1], shot.result);
    }

    /** Muestra la coordenada del disparo antes de actualizar el turno. */
    private void afterShot(String actor, int row, int col, Board.ShotResult result) {
        String coordinate = "" + (char) ('A' + col) + (row + 1);
        messageLabel.setText(actor + " en " + coordinate + ": " + result);
        try {
            com.fpoe.batallanaval.persistence.GameStorage.save(game);
        } catch (java.io.IOException ex) {
            messageLabel.setText("No se pudo guardar: " + ex.getMessage());
        }
        refresh();
    }

    /** Comprueba el ganador antes de programar otro disparo. */
    private void refresh() {
        delay.stop();
        draw(playerBoard, game.getPlayerBoard(), true);
        draw(enemyBoard, game.getMachineBoard(), false);
        sunkLabel.setText("Barcos enemigos hundidos: " + game.getSunkCount() + " / " + Board.FLEET.length);
        String winner = game.getWinner();
        enemyBoard.setMouseTransparent(winner != null || !game.isPlayerTurn());
        if (winner != null) {
            turnLabel.setText("PLAYER".equals(winner) ? "¡Ganaste!" : "Ganó la máquina");
        } else if (game.isPlayerTurn()) {
            turnLabel.setText("Tu turno: dispara en el territorio enemigo");
        } else {
            turnLabel.setText("Turno de la máquina");
            delay.playFromStart();
        }
    }

    /** Dibuja la flota propia y solo los barcos enemigos hundidos. */
    private void draw(BoardView view, Board board, boolean own) {
        view.clearMarkers();
        view.clearShips();
        for (Ship ship : board.getShips()) {
            if (own || ship.isSunk()) {
                view.placeShip(ship.getRow(), ship.getCol(), ship.getSize(),
                        ship.getOrientation() == Ship.Orientation.HORIZONTAL).setMouseTransparent(true);
            }
        }
        for (int r = 0; r < BoardView.SIZE; r++) {
            for (int c = 0; c < BoardView.SIZE; c++) {
                MarkerType marker = switch (board.getCell(r, c).getState()) {
                    case WATER -> MarkerType.WATER;
                    case HIT -> MarkerType.HIT;
                    case SUNK -> MarkerType.SUNK;
                    default -> null;
                };
                if (marker != null) view.setMarker(r, c, marker);
            }
        }
    }
}