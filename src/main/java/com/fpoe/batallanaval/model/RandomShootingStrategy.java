package com.fpoe.batallanaval.model;

import java.util.ArrayList;

/**
 * Estrategia de disparo aleatoria.
 * <p>Selecciona una casilla al azar de la lista de casillas disponibles y la
 * elimina para evitar disparos repetidos.</p>
 */
public class RandomShootingStrategy implements ShootingStrategy {

    /**
     * Elige una casilla disponible al azar y la remueve de la lista.
     *
     * @param availableShots casillas disponibles que aún no han sido disparadas
     * @return la coordenada elegida {@code [fila, columna]}
     */
    @Override
    public Integer[] chooseTarget(ArrayList<Integer[]> availableShots) {
        int index = (int)(Math.random()*availableShots.size());
        return availableShots.remove(index); // elimina para no repetir casillas después
    }
}
