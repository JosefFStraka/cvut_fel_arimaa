package dev.m4gicpi3.arimma.Models;

import java.util.ArrayList;

public class ArimmaNotationRecord {
    final private ArrayList<ArimmaTurn> turns;

    public ArimmaNotationRecord() {
        turns = new ArrayList<>(2);
    }

    public void addTurn(ArimmaTurn turn) {
        turns.add(turn);
    }

    public ArimmaTurn getTurn(int index) {
        return turns.get(index);
    }

    public int getTurnsCount() {
        return turns.size();
    }


}
