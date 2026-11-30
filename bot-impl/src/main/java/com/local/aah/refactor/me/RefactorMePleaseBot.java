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
        return raiseDecider.getRaiseResponse(intel);
    }
}
