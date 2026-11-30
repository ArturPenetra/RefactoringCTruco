package com.local.aah.refactor.me;

import com.bueno.spi.model.GameIntel;
import com.bueno.spi.model.TrucoCard;

import java.util.List;

class HandEvaluator {

    int getHandPower(List<TrucoCard> hand, TrucoCard vira) {
        int power = 0;
        for (TrucoCard card : hand) {
            power += card.relativeValue(vira);
        }
        return power;
    }

    HandPower getFirstRoundHandPower(List<TrucoCard> hand, TrucoCard vira) {
        return HandPower.forFirstRound(getHandPower(hand, vira));
    }

    HandPower getSecondRoundHandPower(List<TrucoCard> hand, TrucoCard vira) {
        return HandPower.forSecondRound(getHandPower(hand, vira));
    }

    boolean isPair(GameIntel intel) {
        long pairCount = intel.getCards().stream()
                .filter(card -> card.isManilha(intel.getVira()))
                .count();

        return pairCount == 2;
    }

    boolean hasCopasAndZap(List<TrucoCard> hand, TrucoCard vira) {
        boolean hasCopas = false;
        boolean hasZap = false;

        for (TrucoCard card : hand) {
            if (card.isCopas(vira)) {
                hasCopas = true;
            } else if (card.isZap(vira)) {
                hasZap = true;
            }

            if (hasCopas && hasZap) {
                break;
            }
        }

        return hasCopas && hasZap;
    }
}
