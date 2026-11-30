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
}
