package com.local.aah.refactor.me;

import com.bueno.spi.model.CardRank;
import com.bueno.spi.model.CardToPlay;
import com.bueno.spi.model.GameIntel;
import com.bueno.spi.model.TrucoCard;
import com.bueno.spi.service.BotServiceProvider;

import java.util.Comparator;
import java.util.List;

public class RefactorMePleaseBot implements BotServiceProvider {

    private final HandEvaluator handEvaluator = new HandEvaluator();
    private final CardSelector cardSelector = new CardSelector(handEvaluator);
    private final RaiseDecider raiseDecider = new RaiseDecider(handEvaluator);

    @Override
    public boolean getMaoDeOnzeResponse(GameIntel intel) {
        List<TrucoCard> hand = intel.getCards();
        TrucoCard vira = intel.getVira();

        if (intel.getOpponentScore() == 11) {
            return true;
        }
        HandPower handPower = handEvaluator.getFirstRoundHandPower(hand, vira);

        return handPower.isAtLeast(HandPower.GOOD);

    }

    @Override
    public boolean decideIfRaises(GameIntel intel) {
        return raiseDecider.decideIfRaises(intel);
    }

    @Override
    public CardToPlay chooseCard(GameIntel intel) {
        return cardSelector.chooseCard(intel);
    }

    @Override
    public int getRaiseResponse(GameIntel intel) {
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