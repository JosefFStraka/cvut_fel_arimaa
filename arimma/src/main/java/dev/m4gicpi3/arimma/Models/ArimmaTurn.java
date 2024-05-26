package dev.m4gicpi3.arimma.Models;

import dev.m4gicpi3.arimma.Enums.PlayerColor;

import java.util.ArrayList;

public class ArimmaTurn {
    private boolean takeback;
    private int index;
    public final ArrayList<String> turnSteps;
    private PlayerColor playerColor;

    public boolean isTakeback() {
        return takeback;
    }

    public void setTakeback(boolean takeback) {
        this.takeback = takeback;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public PlayerColor getPlayerColor() {
        return playerColor;
    }

    public void setPlayerColor(PlayerColor playerColor) {
        this.playerColor = playerColor;
    }

    public ArimmaTurn(int index, PlayerColor playerColor) {
        this.index = index;
        this.playerColor = playerColor;
        turnSteps = new ArrayList<>(4);
    }
    public ArimmaTurn(GamePlayer player) {
        this.index = player.getTurnNumber();
        this.playerColor = player.getColor();
        turnSteps = new ArrayList<>(4);
    }

    public void addStep(String step) {
        turnSteps.add(step);
    }

    public String getString() {
        if (takeback) {
            return "takeback";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(playerColor.getChar()).append(index).append(" ");

        for (String step : turnSteps) {
            sb.append(step).append(" ");
        }
        if (!sb.isEmpty()) {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return "ArimmaTurn{" +
                "turnSteps=" + turnSteps +
                '}';
    }
}
