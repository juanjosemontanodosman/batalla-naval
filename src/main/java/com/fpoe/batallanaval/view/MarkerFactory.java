package com.fpoe.batallanaval.view;

import javafx.scene.layout.Pane;

/**
 * Patron creacional Factory Method para las marcas del tablero.
 * <p>Esta clase define el metodo fabrica {@link #createMarker()} y cada subclase
 * decide que figura 2D crea (X, bomba o llama). Quien la usa solo llama
 * {@link #create()} y no necesita saber como se dibuja cada marca.</p>
 */
public abstract class MarkerFactory {

    /** Tamano en pixeles de una casilla del tablero. */
    public static final double SIZE = 36;

    /**
     * Metodo fabrica: cada subclase dibuja su propia marca.
     *
     * @return panel con las figuras de la marca
     */
    protected abstract Pane createMarker();

    /**
     * Crea la marca y le aplica lo que todas tienen en comun:
     * tamano de una casilla y que no bloquee los clics del tablero.
     *
     * @return la marca lista para ponerla en el tablero
     */
    public Pane create() {
        Pane marker = createMarker();
        marker.setMinSize(SIZE, SIZE);
        marker.setPrefSize(SIZE, SIZE);
        marker.setMaxSize(SIZE, SIZE);
        marker.setMouseTransparent(true);
        marker.getStyleClass().add("marker");
        return marker;
    }

    /**
     * Devuelve la fabrica que corresponde a cada tipo de marca.
     *
     * @param type tipo de marca
     * @return la fabrica concreta
     */
    public static MarkerFactory of(MarkerType type) {
        return switch (type) {
            case WATER -> new WaterMarkerFactory();
            case HIT -> new HitMarkerFactory();
            case SUNK -> new SunkMarkerFactory();
        };
    }
}