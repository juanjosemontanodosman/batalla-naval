package com.fpoe.batallanaval.view;

import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;

/**
 * Fabrica concreta: crea la marca de AGUA, una X roja hecha con dos lineas.
 */
public class WaterMarkerFactory extends MarkerFactory {

    @Override
    protected Pane createMarker() {
        Line first = new Line(10, 10, 26, 26);
        Line second = new Line(26, 10, 10, 26);
        for (Line line : new Line[]{first, second}) {
            line.setStrokeWidth(4);
            line.setStrokeLineCap(StrokeLineCap.ROUND);
            line.getStyleClass().add("marker-water");
        }
        return new Pane(first, second);
    }
}