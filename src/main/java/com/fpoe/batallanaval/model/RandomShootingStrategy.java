package com.fpoe.batallanaval.model;

import java.util.ArrayList;

public class RandomShootingStrategy implements ShootingStrategy {

    @Override
    public Integer[] chooseTarget(ArrayList<Integer[]> availableShots) {
        int index = (int)(Math.random()*availableShots.size());
        return availableShots.remove(index); // elimina para no repetir casillas después
    }
}