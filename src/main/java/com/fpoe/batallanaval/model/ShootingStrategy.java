package com.fpoe.batallanaval.model;

import java.io.Serializable;
import java.util.ArrayList;

public interface ShootingStrategy extends Serializable {
    /**
     * Elige a dónde tira la máquina
     * @param availableShots casillas del jugador que aún no han sido disparadas
     * @return las coordenadas elegidas
     */
    Integer[] chooseTarget(ArrayList<Integer[]> availableShots);
}