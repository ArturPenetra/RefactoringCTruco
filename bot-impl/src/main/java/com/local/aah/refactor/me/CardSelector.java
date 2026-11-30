package com.local.aah.refactor.me;

import com.bueno.spi.model.CardRank;
import com.bueno.spi.model.CardToPlay;
import com.bueno.spi.model.GameIntel;
import com.bueno.spi.model.TrucoCard;

import java.util.Comparator;
import java.util.List;

class CardSelector {

    TrucoCard getStrongestCardInHand(GameIntel intel) {
        TrucoCard vira = intel.getVira();
        List<TrucoCard> cards = intel.getCards();

        return cards.stream()
                .max(Comparator.comparingInt(card -> card.relativeValue(vira))).get();
    }

    TrucoCard getWeakestCardInHand(GameIntel intel) {
        TrucoCard vira = intel.getVira();
        List<TrucoCard> cards = intel.getCards();

        return cards.stream().min(Comparator.comparingInt(card -> card.relativeValue(vira))).get();
    }

    TrucoCard weakestCapableOfWin(TrucoCard opponentCard, TrucoCard vira, List<TrucoCard> hand) {
        TrucoCard weakestCard = null;

        for (TrucoCard card : hand) {
            if (weakestCard == null || card.compareValueTo(opponentCard, vira) > 0) {
                if (weakestCard == null || card.compareValueTo(weakestCard, vira) < 0) {
                    weakestCard = card;
                }
            }
        }
        return weakestCard;
    }

    CardToPlay chooseCardAfterWinningFirstRound(GameIntel intel) {
        List<GameIntel.RoundResult> rounds = intel.getRoundResults();
        TrucoCard vira = intel.getVira();
        List<TrucoCard> hand = intel.getCards();
        TrucoCard strongestCardInHand = getStrongestCardInHand(intel);
        TrucoCard weakestCardInHand = getWeakestCardInHand(intel);

        if (strongestCardInHand.isZap(vira) && rounds.size() == 1) {
            return CardToPlay.of(weakestCardInHand);
        }

        return CardToPlay.of(hand.get(0));
    }

    boolean opponentCardIsHiddenOrZap(GameIntel intel) {
        if (intel.getOpponentCard().isPresent()) {
            TrucoCard opponentCard = intel.getOpponentCard().get();
            TrucoCard vira = intel.getVira();
            return opponentCard.getRank().equals(CardRank.HIDDEN) || opponentCard.isZap(vira);
        }
        return false;
    }
}
