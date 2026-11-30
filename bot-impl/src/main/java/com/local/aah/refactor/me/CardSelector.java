package com.local.aah.refactor.me;

import com.bueno.spi.model.CardRank;
import com.bueno.spi.model.CardToPlay;
import com.bueno.spi.model.GameIntel;
import com.bueno.spi.model.TrucoCard;

import java.util.Comparator;
import java.util.List;

class CardSelector {

    private final HandEvaluator handEvaluator;

    CardSelector(HandEvaluator handEvaluator) {
        this.handEvaluator = handEvaluator;
    }

    CardToPlay chooseCard(GameIntel intel) {
        if (isFirstRound(intel)) {
            return chooseCardFirstRound(intel);
        } else {
            return chooseCardSubsequentRound(intel);
        }
    }

    private boolean isFirstRound(GameIntel intel) {
        return intel.getRoundResults().isEmpty();
    }

    private CardToPlay chooseCardFirstRound(GameIntel intel) {
        List<TrucoCard> hand = intel.getCards();
        TrucoCard vira = intel.getVira();

        if (handEvaluator.hasCopasAndZap(hand, vira)) {
            return CardToPlay.of(getWeakestCardInHand(intel));
        }

        if (intel.getOpponentCard().isPresent()) {
            TrucoCard opponentCard = intel.getOpponentCard().get();
            TrucoCard strongestCardInHand = getStrongestCardInHand(intel);
            TrucoCard weakestCardInHand = getWeakestCardInHand(intel);

            if (strongestCardInHand.compareValueTo(opponentCard, vira) > 0) {
                if (opponentCard.relativeValue(vira) < 8) {
                    return CardToPlay.of(weakestCapableOfWin(opponentCard, vira, hand));
                }
                return CardToPlay.of(strongestCardInHand);
            } else {
                return CardToPlay.of(weakestCardInHand);
            }
        }
        return CardToPlay.of(getStrongestCardInHand(intel));
    }

    private CardToPlay chooseCardSubsequentRound(GameIntel intel) {
        List<GameIntel.RoundResult> rounds = intel.getRoundResults();

        if (opponentCardIsHiddenOrZap(intel)) {
            return CardToPlay.of(getWeakestCardInHand(intel));
        }

        return switch (rounds.get(0)) {
            case DREW, LOST -> CardToPlay.of(getStrongestCardInHand(intel));
            case WON -> chooseCardAfterWinningFirstRound(intel);
        };
    }

    private CardToPlay chooseCardAfterWinningFirstRound(GameIntel intel) {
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

    private boolean opponentCardIsHiddenOrZap(GameIntel intel) {
        if (intel.getOpponentCard().isPresent()) {
            TrucoCard opponentCard = intel.getOpponentCard().get();
            TrucoCard vira = intel.getVira();
            return opponentCard.getRank().equals(CardRank.HIDDEN) || opponentCard.isZap(vira);
        }
        return false;
    }

    private TrucoCard getStrongestCardInHand(GameIntel intel) {
        TrucoCard vira = intel.getVira();
        List<TrucoCard> cards = intel.getCards();

        return cards.stream()
                .max(Comparator.comparingInt(card -> card.relativeValue(vira))).get();
    }

    private TrucoCard getWeakestCardInHand(GameIntel intel) {
        TrucoCard vira = intel.getVira();
        List<TrucoCard> cards = intel.getCards();

        return cards.stream().min(Comparator.comparingInt(card -> card.relativeValue(vira))).get();
    }

    private TrucoCard weakestCapableOfWin(TrucoCard opponentCard, TrucoCard vira, List<TrucoCard> hand) {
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
}
