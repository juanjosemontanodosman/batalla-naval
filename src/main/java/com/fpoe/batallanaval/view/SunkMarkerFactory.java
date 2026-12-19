package com.fpoe.batallanaval.view;

import javafx.scene.layout.Pane;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

/**
 * Fabrica concreta: crea la marca de HUNDIDO, una llama sobre fondo rojo
 * hecha con dos poligonos y un rectangulo.
 */
public class SunkMarkerFactory extends MarkerFactory {

    @Override
    protected Pane createMarker() {
        Rectangle background = new Rectangle(0, 0, SIZE, SIZE);
        background.getStyleClass().add("marker-sunk-bg");

        Polygon flame = new Polygon(
                18, 4, 25, 14, 28, 22, 25, 30, 18, 33,
                11, 30, 8, 22, 11, 15, 14, 20);
        flame.getStyleClass().add("marker-flame");

        Polygon core = new Polygon(
                18, 15, 22, 22, 21, 29, 18, 31, 15, 29, 14, 23);
        core.getStyleClass().add("marker-flame-core");

        return new Pane(background, flame, core);
    }
}