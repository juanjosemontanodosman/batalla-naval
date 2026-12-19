package com.fpoe.batallanaval.view;

import javafx.geometry.HPos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Tablero de 10x10 casillas con coordenadas (A-J arriba y 1-10 a la izquierda).
 * <p>Sirve para el tablero de posicion y para el tablero principal. Dibuja los
 * barcos ({@link ShipShape}) y las marcas de los disparos ({@link MarkerFactory}).</p>
 */
public class BoardView extends GridPane {

    /** Cantidad de filas y columnas. */
    public static final int SIZE = 10;
    private static final String LETTERS = "ABCDEFGHIJ";

    private final StackPane[][] cells = new StackPane[SIZE][SIZE];
    private final Pane[][] markers = new Pane[SIZE][SIZE];
    private final List<ShipShape> ships = new ArrayList<>();

    /** Construye el tablero vacio con sus coordenadas. */
    public BoardView() {
        getStyleClass().add("board");
        for (int i = 0; i <= SIZE; i++) {
            ColumnConstraints column = new ColumnConstraints(MarkerFactory.SIZE);
            column.setHalignment(HPos.CENTER);
            getColumnConstraints().add(column);
            RowConstraints row = new RowConstraints(MarkerFactory.SIZE);
            row.setValignment(VPos.CENTER);
            getRowConstraints().add(row);
        }
        for (int i = 0; i < SIZE; i++) {
            add(coordinate(String.valueOf(LETTERS.charAt(i))), i + 1, 0);
            add(coordinate(String.valueOf(i + 1)), 0, i + 1);
        }
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                StackPane cell = new StackPane();
                cell.getStyleClass().add("board-cell");
                cell.setPrefSize(MarkerFactory.SIZE, MarkerFactory.SIZE);
                cells[row][col] = cell;
                add(cell, col + 1, row + 1);
            }
        }
    }

    private Label coordinate(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("coord-label");
        return label;
    }

    /**
     * @param row fila (0 a 9)
     * @param col columna (0 a 9)
     * @return la casilla de esa posicion
     */
    public StackPane getCell(int row, int col) {
        return cells[row][col];
    }

    /**
     * Indica que hacer cuando se hace clic en una casilla.
     *
     * @param action recibe la fila y la columna de la casilla
     */
    public void setOnCellClicked(BiConsumer<Integer, Integer> action) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                final int r = row;
                final int c = col;
                cells[row][col].setOnMouseClicked(e -> action.accept(r, c));
            }
        }
    }

    /**
     * Dibuja un barco desde la casilla (row, col).
     *
     * @param row        fila inicial
     * @param col        columna inicial
     * @param size       casillas que ocupa
     * @param horizontal true si va hacia la derecha, false si va hacia abajo
     * @return el dibujo del barco
     */
    public ShipShape placeShip(int row, int col, int size, boolean horizontal) {
        ShipShape ship = new ShipShape(size);
        ship.setHorizontal(horizontal);
        add(ship, col + 1, row + 1, horizontal ? size : 1, horizontal ? 1 : size);
        GridPane.setHalignment(ship, HPos.CENTER);
        GridPane.setValignment(ship, VPos.CENTER);
        ships.add(ship);
        bringMarkersToFront();
        return ship;
    }

    /** Borra todos los barcos dibujados. */
    public void clearShips() {
        getChildren().removeAll(ships);
        ships.clear();
    }

    /**
     * Pone una marca (agua, tocado o hundido) en una casilla usando la fabrica.
     *
     * @param row  fila
     * @param col  columna
     * @param type tipo de marca
     */
    public void setMarker(int row, int col, MarkerType type) {
        if (markers[row][col] != null) {
            getChildren().remove(markers[row][col]);
        }
        Pane marker = MarkerFactory.of(type).create();
        markers[row][col] = marker;
        add(marker, col + 1, row + 1);
    }

    /** Borra todas las marcas del tablero. */
    public void clearMarkers() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (markers[row][col] != null) {
                    getChildren().remove(markers[row][col]);
                    markers[row][col] = null;
                }
            }
        }
    }

    /** Pone las marcas por encima de los barcos para que siempre se vean. */
    private void bringMarkersToFront() {
        for (Pane[] row : markers) {
            for (Node marker : row) {
                if (marker != null) {
                    marker.toFront();
                }
            }
        }
    }
}