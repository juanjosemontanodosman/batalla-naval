package com.fpoe.batallanaval.view;

/**
 * Tipos de marca que se pueden dibujar sobre una casilla del tablero.
 */
public enum MarkerType {
    /** Disparo al agua: se dibuja una X. */
    WATER,
    /** Disparo que toco un barco: se dibuja una bomba. */
    HIT,
    /** Casilla de un barco hundido: se dibuja una llama. */
    SUNK
}