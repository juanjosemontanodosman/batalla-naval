package com.fpoe.batallanaval.model;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Estrategia para elegir el próximo disparo de la máquina.
 * <p>Permite cambiar la forma en que la máquina selecciona casillas (por ejemplo,
 * aleatoria o inteligente) sin modificar la lógica del juego.</p>
 */
public interface ShootingStrategy extends Serializable {
    /**
     * Elige la casilla objetivo para el siguiente disparo.
     *
     * @param availableShots casillas disponibles que aún no han sido disparadas,
     *                       representadas como {@code [fila, columna]}
     * @return la coordenada elegida para disparar
     */
    Integer[] chooseTarget(ArrayList<Integer[]> availableShots);
}
