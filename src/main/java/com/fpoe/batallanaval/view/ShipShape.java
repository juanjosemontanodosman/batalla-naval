package com.fpoe.batallanaval.view;

import javafx.beans.NamedArg;
import javafx.scene.Group;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

/**
 * Dibujo 2D de un barco que ocupa {@code size} casillas del tablero.
 * <p>Se arma con un Polygon (casco con proa en punta), un Rectangle (cubierta)
 * y un Circle (torreta) por cada casilla. Puede estar horizontal o vertical.</p>
 */
public class ShipShape extends Group {

    /** Grosor del barco en pixeles. */
    private static final double THICKNESS = 24;
    /** Espacio entre el barco y el borde de la casilla. */
    private static final double MARGIN = 3;

    private final int size;
    private boolean horizontal = true;

    /**
     * Crea un barco horizontal.
     *
     * @param size cantidad de casillas que ocupa (1 a 4)
     */
    public ShipShape(@NamedArg("size") int size) {
        this.size = size;
        getStyleClass().add("ship");
        draw();
    }

    /** @return cantidad de casillas que ocupa el barco */
    public int getSize() {
        return size;
    }

    /** @return true si el barco esta horizontal */
    public boolean isHorizontal() {
        return horizontal;
    }

    /**
     * Cambia la orientacion del barco y lo vuelve a dibujar.
     *
     * @param horizontal true para horizontal, false para vertical
     */
    public void setHorizontal(boolean horizontal) {
        this.horizontal = horizontal;
        draw();
    }

    /** Dibuja el barco con figuras 2D segun su tamano y orientacion. */
    private void draw() {
        getChildren().clear();
        double length = size * MarkerFactory.SIZE - 2 * MARGIN;
        double bow = Math.min(14, length / 3);

        Polygon hull = new Polygon(
                px(0, 3), py(0, 3),
                px(length - bow, 3), py(length - bow, 3),
                px(length, THICKNESS / 2), py(length, THICKNESS / 2),
                px(length - bow, THICKNESS - 3), py(length - bow, THICKNESS - 3),
                px(0, THICKNESS - 3), py(0, THICKNESS - 3));
        hull.getStyleClass().add("ship-hull");

        Rectangle deck = rect(5, THICKNESS / 2 - 3, length - bow - 8, 6);
        deck.getStyleClass().add("ship-deck");

        getChildren().addAll(hull, deck);

        for (int i = 0; i < size; i++) {
            double center = i * MarkerFactory.SIZE + MarkerFactory.SIZE / 2 - MARGIN;
            Circle turret = new Circle(px(center, THICKNESS / 2), py(center, THICKNESS / 2), 4.5);
            turret.getStyleClass().add("ship-turret");
            getChildren().add(turret);
        }
    }

    /** Coordenada X: si el barco es vertical se intercambian los ejes. */
    private double px(double along, double across) {
        return horizontal ? along : across;
    }

    /** Coordenada Y: si el barco es vertical se intercambian los ejes. */
    private double py(double along, double across) {
        return horizontal ? across : along;
    }

    /** Rectangulo que respeta la orientacion del barco. */
    private Rectangle rect(double along, double across, double length, double width) {
        return horizontal
                ? new Rectangle(along, across, length, width)
                : new Rectangle(across, along, width, length);
    }
}