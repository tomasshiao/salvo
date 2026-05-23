package com.codeoftheweb.salvo.config;

import java.util.Locale;

public final class GameConfig {
    // Game settings
    public static final int MAX_PLAYERS = 2;
    public static final int MAX_SHIPS = 5;

    
    private GameConfig(){}
    
    // Scores
    public enum SCORE {
        WIN(1.0),
        LOSS(0.0),
        TIE(0.5);

        private final double value;

        SCORE(double value) {
            this.value = value;
        }

        public double getValue() {
            return value;
        }
    }

    // Ships
    public enum SHIP_TYPE {
        CARRIER(5),
        BATTLESHIP(4),
        DESTROYER(3),
        SUBMARINE(3),
        PATROL_BOAT(2);

        private final int size;

        SHIP_TYPE(int size) {
            this.size = size;
        }

        public int getSize() {
            return size;
        }

        public String getName() {
            return this.name().toLowerCase(Locale.ENGLISH);
        }
    }
}
