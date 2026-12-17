package com.fpoe.batallanaval.view;

import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

/**
 * Fabrica concreta: crea la marca de TOCADO, una bomba con mecha encendida
 * hecha con circulos y una linea.
 */
public class HitMarkerFactory extends MarkerFactory {

    @Override
    protected Pane createMarker() {
        Circle bomb = new Circle(17, 21, 9);
        bomb.getStyleClass().add("marker-bomb");

        Circle shine = new Circle(14, 18, 2.5);
        shine.getStyleClass().add("marker-bomb-shine");

        Line fuse = new Line(23, 14, 28, 8);
        fuse.setStrokeWidth(2.5);
        fuse.getStyleClass().add("marker-fuse");

        Circle spark = new Circle(29, 7, 3.5);
        spark.getStyleClass().add("marker-spark");

        return new Pane(bomb, shine, fuse, spark);
    }
}