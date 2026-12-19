package com.fpoe.batallanaval.controller;

import com.fpoe.batallanaval.facade.GameFacade;
import com.fpoe.batallanaval.model.Board;
import com.fpoe.batallanaval.model.Ship;
import com.fpoe.batallanaval.view.BoardView;
import com.fpoe.batallanaval.view.ShipShape;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controla la colocacion de los barcos del jugador
 * antes de comenzar la batalla naval.
 */
public class PlacementController {

    @FXML private BoardView positionBoard;
    @FXML private VBox fleetBox;
    @FXML private Button rotateButton;
    @FXML private Button showEnemyButton;
    @FXML private Button startButton;
    @FXML private Label messageLabel;
    @FXML private Label playerLabel;

    private GameFacade game;
    private ShipShape selected;
    private ShipShape dragging;

    private final Map<ShipShape, Ship> positions =
            new LinkedHashMap<>();

    /** Configura los eventos de la pantalla. */
    @FXML
    private void initialize() {

        for (Node node : fleetBox.getChildren()) {
            if (node instanceof HBox box) {
                for (Node child : box.getChildren()) {
                    if (child instanceof ShipShape ship) {
                        configureShip(ship, ship);
                    }
                }
            }
        }

        configureBoard();

        rotateButton.setOnAction(e -> rotateShip());
        showEnemyButton.setOnAction(e -> showEnemy());
        startButton.setOnAction(e -> startBattle());

        startButton.setDisable(true);

        messageLabel.setText(
            "Selecciona y arrastra los barcos al tablero."
        );
    }

    /**
     * Recibe la partida creada en la bienvenida.
     * @param game fachada de la partida actual
     */
    public void initGame(GameFacade game) {
        this.game = game;
        playerLabel.setText("Capitán: " + game.getNickname());
    }

    /**
     * Permite seleccionar y arrastrar un barco.
     * @param drawing dibujo visible
     * @param original barco original de la flota
     */
    private void configureShip(ShipShape drawing,
                               ShipShape original) {

        drawing.setMouseTransparent(false);
        drawing.setPickOnBounds(true);

        drawing.setOnMousePressed(e -> {
            selected = original;
            messageLabel.setText(
                "Seleccionado: " + original.getTypeName()
            );
        });

        drawing.setOnDragDetected(e -> {
            selected = original;
            dragging = original;

            var dragboard = drawing.startDragAndDrop(
                TransferMode.MOVE
            );

            ClipboardContent content = new ClipboardContent();
            content.putString("BARCO");
            dragboard.setContent(content);
            dragboard.setDragView(drawing.snapshot(null, null));

            e.consume();
        });

        drawing.setOnDragDone(e -> dragging = null);
    }

    /** Configura las casillas que reciben los barcos. */
    private void configureBoard() {

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                final int r = row;
                final int c = col;

                var cell = positionBoard.getCell(r, c);

                cell.setOnDragOver(e -> {
                    if (dragging != null) {
                        e.acceptTransferModes(TransferMode.MOVE);
                    }
                    e.consume();
                });

                cell.setOnDragDropped(e -> {

                    boolean success = false;

                    if (dragging != null) {
                        success = placeShip(
                            dragging, r, c,
                            dragging.isHorizontal()
                        );
                    }

                    e.setDropCompleted(success);
                    e.consume();
                });
            }
        }
    }

    /**
     * Valida una nueva posicion usando un tablero temporal.
     * @param shape barco seleccionado
     * @param row fila inicial
     * @param col columna inicial
     * @param horizontal orientacion del barco
     * @return verdadero si la posicion es valida
     */
    private boolean placeShip(ShipShape shape,
                              int row, int col,
                              boolean horizontal) {

        Board temporary = new Board();

        try {
            for (var entry : positions.entrySet()) {
                if (entry.getKey() != shape) {
                    temporary.placeShip(entry.getValue());
                }
            }

            Ship.Orientation orientation = horizontal
                ? Ship.Orientation.HORIZONTAL
                : Ship.Orientation.VERTICAL;

            Ship ship = new Ship(
                shape.getSize(), row, col, orientation
            );

            temporary.placeShip(ship);

            positions.put(shape, ship);

            shape.setHorizontal(horizontal);
            shape.setVisible(false);
            shape.setManaged(false);

            redrawBoard();

            messageLabel.setText(
                "Barcos colocados: " + positions.size()
                + " / " + Board.FLEET.length
            );

            startButton.setDisable(
                positions.size() != Board.FLEET.length
            );

            return true;

        } catch (Board.InvalidPlacementException ex) {
            messageLabel.setText(ex.getMessage());
            return false;
        }
    }

    /** Actualiza los dibujos de los barcos colocados. */
    private void redrawBoard() {

        positionBoard.clearShips();

        for (var entry : positions.entrySet()) {

            Ship ship = entry.getValue();

            ShipShape drawing = positionBoard.placeShip(
                ship.getRow(),
                ship.getCol(),
                ship.getSize(),
                ship.getOrientation()
                    == Ship.Orientation.HORIZONTAL
            );

            configureShip(drawing, entry.getKey());

            drawing.setOnDragOver(e -> {
                if (dragging != null) {
                    e.acceptTransferModes(TransferMode.MOVE);
                }
                e.consume();
            });

            drawing.setOnDragDropped(e -> {
                boolean success = false;

                if (dragging != null) {
                    for (Integer[] cell : ship.occupiedCells()) {
                        var target = positionBoard.getCell(
                            cell[0], cell[1]
                        );

                        var point = target.sceneToLocal(
                            e.getSceneX(), e.getSceneY()
                        );

                        if (target.contains(point)) {
                            success = placeShip(
                                dragging, cell[0], cell[1],
                                dragging.isHorizontal()
                            );
                            break;
                        }
                    }
                }

                e.setDropCompleted(success);
                e.consume();
            });
        }
    }

    /** Cambia la orientacion del barco seleccionado. */
    private void rotateShip() {

        if (selected == null) {
            messageLabel.setText(
                "Primero selecciona un barco."
            );
            return;
        }

        boolean horizontal = !selected.isHorizontal();

        if (positions.containsKey(selected)) {

            Ship ship = positions.get(selected);

            placeShip(
                selected,
                ship.getRow(),
                ship.getCol(),
                horizontal
            );

        } else {

            selected.setHorizontal(horizontal);

            messageLabel.setText(
                horizontal
                    ? "Orientacion horizontal"
                    : "Orientacion vertical"
            );
        }
    }

    /**
     * Muestra la flota enemiga antes de la batalla.
     */
    private void showEnemy() {

        BoardView enemy = new BoardView();

        for (Ship ship : game.getMachineBoard().getShips()) {

            enemy.placeShip(
                ship.getRow(),
                ship.getCol(),
                ship.getSize(),
                ship.getOrientation()
                    == Ship.Orientation.HORIZONTAL
            );
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.initOwner(positionBoard.getScene().getWindow());
        alert.setTitle("Flota enemiga");
        alert.setHeaderText("Ubicacion de los barcos enemigos");
        alert.getDialogPane().setContent(enemy);

        var css = getClass().getResource(
            "/com/fpoe/batallanaval/styles.css"
        );

        if (css != null) {
            alert.getDialogPane().getStylesheets()
                .add(css.toExternalForm());
        }

        alert.showAndWait();
    }

    /**
     * Confirma la flota y abre la pantalla de batalla.
     */
    private void startBattle() {

        if (positions.size() != Board.FLEET.length) {
            messageLabel.setText(
                "Debes colocar todos los barcos."
            );
            return;
        }

        try {

            var url = getClass().getResource(
                "/com/fpoe/batallanaval/game-view.fxml"
            );

            if (url == null) {
                throw new IOException(
                    "No se encontro game-view.fxml"
                );
            }

            FXMLLoader loader = new FXMLLoader(url);
            Parent root = loader.load();

            BoardView playerBoard = (BoardView)
                loader.getNamespace().get("playerBoard");

            Label player = (Label)
                loader.getNamespace().get("playerLabel");

            if (playerBoard == null || player == null) {
                throw new IOException(
                    "Revisa los identificadores del tablero."
                );
            }

            for (Ship ship : positions.values()) {

                boolean horizontal = ship.getOrientation()
                    == Ship.Orientation.HORIZONTAL;

                playerBoard.placeShip(
                    ship.getRow(),
                    ship.getCol(),
                    ship.getSize(),
                    horizontal
                );
            }

            player.setText("Capitán: " + game.getNickname());

            for (Ship ship : positions.values()) {
                game.placeShip(
                    ship.getRow(),
                    ship.getCol(),
                    ship.getSize(),
                    ship.getOrientation()
                        == Ship.Orientation.HORIZONTAL
                );
            }

            game.start();
            root.setUserData(game);

            var scene = positionBoard.getScene();
            scene.setRoot(root);
            scene.getWindow().sizeToScene();

        } catch (IOException |
                 Board.InvalidPlacementException |
                 IllegalStateException |
                 IllegalArgumentException ex) {

            messageLabel.setText(
                "No se pudo iniciar: " + ex.getMessage()
            );
        }
    }
}