package com.fpoe.batallanaval.view;

import javafx.beans.NamedArg;
import javafx.scene.Group;
import javafx.scene.control.Tooltip;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

/**
 * Dibujo 2D de un barco de la flota. Cada tipo de barco tiene su propia figura:
 * <ul>
 *     <li>4 casillas: portaaviones, con cubierta de vuelo, pista, torre y aviones.</li>
 *     <li>3 casillas: submarino, con casco redondeado, torre, periscopio y aleta.</li>
 *     <li>2 casillas: destructor, con casco en punta y dos canones.</li>
 *     <li>1 casilla: fragata, pequena, con cabina, mastil y bandera.</li>
 * </ul>
 * <p>Las figuras se dibujan a lo largo ("along") y a lo ancho ("across") del barco.
 * Si el barco es vertical se intercambian los ejes X e Y.</p>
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
        Tooltip.install(this, new Tooltip(getTypeName() + " (" + size + ")"));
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

    /** @return el nombre del tipo de barco segun su tamano */
    public String getTypeName() {
        return switch (size) {
            case 4 -> "Portaaviones";
            case 3 -> "Submarino";
            case 2 -> "Destructor";
            default -> "Fragata";
        };
    }

    /** Dibuja la figura que corresponde al tipo de barco. */
    private void draw() {
        getChildren().clear();
        double length = size * MarkerFactory.SIZE - 2 * MARGIN;
        switch (size) {
            case 4 -> drawCarrier(length);
            case 3 -> drawSubmarine(length);
            case 2 -> drawDestroyer(length);
            default -> drawFrigate(length);
        }
    }

    /** Portaaviones: casco, cubierta de vuelo, linea de pista, torre y dos aviones. */
    private void drawCarrier(double length) {
        double mid = THICKNESS / 2;
        add(poly("ship-hull", 0, 2, length - 16, 2, length, mid, length - 16, THICKNESS - 2, 0, THICKNESS - 2));
        add(rect("carrier-deck", 3, 4, length - 22, THICKNESS - 8));
        for (double x = 8; x < length - 30; x += 14) {
            add(rect("carrier-line", x, mid - 1, 8, 2));
        }
        add(rect("carrier-island", length * 0.55, 4, 16, 5));
        add(circle("ship-turret", length * 0.55 + 8, 6.5, 1.8));
        add(poly("carrier-plane", 12, mid + 2, 22, mid + 5, 12, mid + 8));
        add(poly("carrier-plane", 32, mid + 2, 42, mid + 5, 32, mid + 8));
    }

    /** Submarino: casco redondeado, aleta trasera, linea central, torre y periscopio. */
    private void drawSubmarine(double length) {
        double mid = THICKNESS / 2;
        Rectangle body = rect("sub-hull", 0, 4, length, THICKNESS - 8);
        body.setArcWidth(THICKNESS - 8);
        body.setArcHeight(THICKNESS - 8);
        add(body);
        add(poly("sub-fin", 2, mid - 8, 12, mid, 2, mid + 8));
        add(line("sub-line", 12, mid, length - 10, mid));
        Rectangle sail = rect("sub-sail", length * 0.38, mid - 4, 22, 8);
        sail.setArcWidth(8);
        sail.setArcHeight(8);
        add(sail);
        add(circle("sub-periscope", length * 0.38 + 16, mid, 2));
    }

    /** Destructor: casco en punta, cubierta y dos canones apuntando a la proa. */
    private void drawDestroyer(double length) {
        double mid = THICKNESS / 2;
        add(poly("ship-hull", 0, 3, length - 14, 3, length, mid, length - 14, THICKNESS - 3, 0, THICKNESS - 3));
        add(rect("ship-deck", 4, mid - 4, length - 22, 8));
        for (double gun : new double[]{14, 38}) {
            add(line("ship-gun", gun + 3, mid, gun + 12, mid));
            add(circle("ship-turret", gun, mid, 4.5));
        }
    }

    /** Fragata: casco pequeno, cabina, mastil y bandera roja. */
    private void drawFrigate(double length) {
        double mid = THICKNESS / 2;
        add(poly("ship-hull", 0, 5, length - 10, 5, length, mid, length - 10, THICKNESS - 5, 0, THICKNESS - 5));
        add(rect("ship-deck", 3, mid - 3, 12, 6));
        add(poly("frigate-flag", 19, mid, 19, mid - 9, 27, mid - 6));
        add(circle("ship-mast", 19, mid, 2.5));
    }

    // ---------- Ayudas para dibujar respetando la orientacion ----------

    private void add(javafx.scene.Node node) {
        getChildren().add(node);
    }

    /** Coordenada X: si el barco es vertical se intercambian los ejes. */
    private double px(double along, double across) {
        return horizontal ? along : across;
    }

    /** Coordenada Y: si el barco es vertical se intercambian los ejes. */
    private double py(double along, double across) {
        return horizontal ? across : along;
    }

    /** Poligono a partir de pares (a lo largo, a lo ancho). */
    private Polygon poly(String style, double... alongAcross) {
        Polygon polygon = new Polygon();
        for (int i = 0; i < alongAcross.length; i += 2) {
            polygon.getPoints().add(px(alongAcross[i], alongAcross[i + 1]));
            polygon.getPoints().add(py(alongAcross[i], alongAcross[i + 1]));
        }
        polygon.getStyleClass().add(style);
        return polygon;
    }

    /** Rectangulo que respeta la orientacion del barco. */
    private Rectangle rect(String style, double along, double across, double length, double width) {
        Rectangle rectangle = horizontal
                ? new Rectangle(along, across, length, width)
                : new Rectangle(across, along, width, length);
        rectangle.getStyleClass().add(style);
        return rectangle;
    }

    /** Circulo que respeta la orientacion del barco. */
    private Circle circle(String style, double along, double across, double radius) {
        Circle circle = new Circle(px(along, across), py(along, across), radius);
        circle.getStyleClass().add(style);
        return circle;
    }

    /** Linea que respeta la orientacion del barco. */
    private Line line(String style, double along1, double across1, double along2, double across2) {
        Line line = new Line(px(along1, across1), py(along1, across1), px(along2, across2), py(along2, across2));
        line.getStyleClass().add(style);
        return line;
    }
}