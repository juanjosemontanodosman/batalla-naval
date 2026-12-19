package com.fpoe.batallanaval.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/**
 * Leyenda que explica las marcas del tablero (agua, tocado y hundido).
 * Las figuras se crean con las fabricas de {@link MarkerFactory}.
 */
public class LegendView extends HBox {

    /** Construye la leyenda con las tres marcas. */
    public LegendView() {
        super(22);
        setAlignment(Pos.CENTER);
        getStyleClass().add("legend");
        addItem(MarkerType.WATER, "Agua");
        addItem(MarkerType.HIT, "Tocado");
        addItem(MarkerType.SUNK, "Hundido");
    }

    private void addItem(MarkerType type, String text) {
        Label label = new Label(text);
        label.getStyleClass().add("legend-label");
        HBox item = new HBox(6, MarkerFactory.of(type).create(), label);
        item.setAlignment(Pos.CENTER);
        getChildren().add(item);
    }
}