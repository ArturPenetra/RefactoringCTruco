package com.local.aah.refactor.me;

enum HandPower {
    WEAK(1),
    FAIR(2),
    GOOD(3),
    STRONG(4);

    private final int rank;

    HandPower(int rank) {
        this.rank = rank;
    }

    static HandPower forFirstRound(int power) {
        return of(power, 13, 20, 28, 36);
    }

    static HandPower forSecondRound(int power) {
        return of(power, 11, 16, 21, 25);
    }

    private static HandPower of(int power, int fairMin, int goodMin, int strongMin, int max) {
        if (power >= strongMin && power <= max) {
            return STRONG;
        } else if (power >= goodMin && power < strongMin) {
            return GOOD;
        } else if (power >= fairMin && power < goodMin) {
            return FAIR;
        } else {
            return WEAK;
        }
    }

    int rank() {
        return rank;
    }

    boolean isAtLeast(HandPower other) {
        return rank >= other.rank;
    }
}
