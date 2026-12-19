package com.fpoe.batallanaval.model;

import java.io.Serializable;
import java.util.ArrayList;

public class Model implements Serializable {

    private final Board playerBoard;
    private final Board machineBoard;
    private final ShootingStrategy machineStrategy;
    private final ArrayList<Integer[]> machineAvailableShots; // lista sin disparar de la máquina


    public Model() {
        this.playerBoard = new Board();
        this.machineBoard = new Board();
        this.machineStrategy = new RandomShootingStrategy();
        this.machineAvailableShots = new ArrayList<>();
        resetAvailableShots();
    }

    private void resetAvailableShots() {
        machineAvailableShots.clear();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                machineAvailableShots.add(new Integer[]{row, col});
            }
        }
    }

    public void placeMachineFleetRandomly() {
        machineBoard.placeFleetRandomly();
    }

    public Board.ShotResult playerShoots(int row, int col) {
        return machineBoard.receiveShot(row, col);
    }

    public static class MachineShot implements Serializable{
        public Integer[] target;
        public Board.ShotResult result;
        MachineShot (Integer[] target, Board.ShotResult result){
            this.target = target;
            this.result = result;
        }
    }
    public MachineShot machineShoots() {
        Integer[]  target = machineStrategy.chooseTarget(machineAvailableShots);
        Board.ShotResult result = playerBoard.receiveShot(target[0], target[1]);
        return new MachineShot(target, result);
    }

    public String getWinner() {
        if (machineBoard.allShipsSunk()) return "PLAYER";
        if (playerBoard.allShipsSunk()) return "MACHINE";
        return null;
    }

    public Board getPlayerBoard() { return playerBoard; }
    public Board getMachineBoard() { return machineBoard; }
}