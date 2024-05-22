package dev.m4gicpi3.arimma.Models;

import dev.m4gicpi3.arimma.Enums.PlayerColor;

public class GamePlayer {
    private final PlayerColor color;
    private final boolean isBot;
    private long timeSpendNano;

    public PlayerColor getColor() {
        return color;
    }

    public boolean isBot() {
        return isBot;
    }

    public long getTimeSpendNano() {
        return timeSpendNano;
    }

    public void setTimeSpendNano(long timeSpendNano) {
        this.timeSpendNano = timeSpendNano;
    }

    public GamePlayer(PlayerColor color, boolean isBot) {
        this.color = color;
        this.isBot = isBot;
    }
}
