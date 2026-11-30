package com.local.aah.refactor.me;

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
}
