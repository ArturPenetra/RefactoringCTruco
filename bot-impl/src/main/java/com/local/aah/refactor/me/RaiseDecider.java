package com.local.aah.refactor.me;

import com.bueno.spi.model.GameIntel;
import com.bueno.spi.model.TrucoCard;

import java.util.List;

class RaiseDecider {

    private final HandEvaluator handEvaluator;

    RaiseDecider(HandEvaluator handEvaluator) {
        this.handEvaluator = handEvaluator;
    }

    boolean getMaoDeOnzeResponse(GameIntel intel) {
        List<TrucoCard> hand = intel.getCards();
        TrucoCard vira = intel.getVira();

        if (intel.getOpponentScore() == 11) {
            return true;
        }
        HandPower handPower = handEvaluator.getFirstRoundHandPower(hand, vira);

        return handPower.isAtLeast(HandPower.GOOD);
    }

    boolean decideIfRaises(GameIntel intel) {
        final int elevenHandPoints = 11;
        final int maxHandPoints = 12;
        List<GameIntel.RoundResult> rounds = intel.getRoundResults();
        TrucoCard vira = intel.getVira();
        List<TrucoCard> hand = intel.getCards();

        if (intel.getScore() == elevenHandPoints ||
                intel.getOpponentScore() == elevenHandPoints ||
                intel.getHandPoints() == maxHandPoints) {
            return false;
        }

        if (rounds.isEmpty()) {
            HandPower handPower = handEvaluator.getFirstRoundHandPower(hand, vira);

            return handPower.isAtLeast(HandPower.GOOD);
        }

        return switch (rounds.get(0)) {
            case WON -> shouldRaiseAfterWinningFirstRound(hand, vira);
            case DREW -> shouldRaiseAfterDrawingFirstRound(hand, vira);
            case LOST -> shouldRaiseAfterLosingFirstRound(hand, vira);
        };
    }

    private boolean shouldRaiseAfterWinningFirstRound(List<TrucoCard> hand, TrucoCard vira) {
        HandPower handPower = handEvaluator.getSecondRoundHandPower(hand, vira);
        return !handPower.isAtLeast(HandPower.GOOD);
    }

    private boolean shouldRaiseAfterDrawingFirstRound(List<TrucoCard> hand, TrucoCard vira) {
        HandPower handPower = handEvaluator.getSecondRoundHandPower(hand, vira);
        return handPower == HandPower.STRONG;
    }

    private boolean shouldRaiseAfterLosingFirstRound(List<TrucoCard> hand, TrucoCard vira) {
        if (handEvaluator.hasCopasAndZap(hand, vira)) {
            return true;
        }

        HandPower handPower = handEvaluator.getSecondRoundHandPower(hand, vira);
        return handPower.isAtLeast(HandPower.GOOD);
    }

    int getRaiseResponse(GameIntel intel) {
        boolean isFirstRound = intel.getRoundResults().isEmpty();
        List<GameIntel.RoundResult> rounds = intel.getRoundResults();
        List<TrucoCard> hand = intel.getCards();
        TrucoCard vira = intel.getVira();

        HandPower firstRoundHandPower = handEvaluator.getFirstRoundHandPower(hand, vira);

        if (handEvaluator.isPair(intel)) return 0;

        if (!isFirstRound) {
            if (rounds.get(0).equals(GameIntel.RoundResult.WON)) {
                HandPower secondRoundHandPower = handEvaluator.getSecondRoundHandPower(hand, vira);
                return raiseResponseForHandPower(secondRoundHandPower);
            }
            return -1;
        }

        return raiseResponseForHandPower(firstRoundHandPower);
    }

    private int raiseResponseForHandPower(HandPower handPower) {
        return switch (handPower) {
            case STRONG -> 1;
            case GOOD -> 0;
            default -> -1;
        };
    }
}
