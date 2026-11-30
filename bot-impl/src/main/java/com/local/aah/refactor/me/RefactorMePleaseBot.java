package com.local.aah.refactor.me;

import com.bueno.spi.model.CardRank;
import com.bueno.spi.model.CardToPlay;
import com.bueno.spi.model.GameIntel;
import com.bueno.spi.model.TrucoCard;
import com.bueno.spi.service.BotServiceProvider;

import java.util.Comparator;
import java.util.List;

public class RefactorMePleaseBot implements BotServiceProvider {

    @Override
    public boolean getMaoDeOnzeResponse(GameIntel intel) {
        List<TrucoCard> hand = intel.getCards();
        TrucoCard vira = intel.getVira();

        if (intel.getOpponentScore() == 11) {
            return true;
        }
        HandPower handPower = getFirstRoundHandPower(hand, vira);

        return handPower.isAtLeast(HandPower.GOOD);

    }

    @Override
    public boolean decideIfRaises(GameIntel intel) {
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
            HandPower handPower = getFirstRoundHandPower(hand, vira);

            return handPower.isAtLeast(HandPower.GOOD);
        }

        return switch (rounds.get(0)) {
            case WON -> shouldRaiseAfterWinningFirstRound(hand, vira);
            case DREW -> shouldRaiseAfterDrawingFirstRound(hand, vira);
            case LOST -> shouldRaiseAfterLosingFirstRound(hand, vira);
        };
    }

    private boolean shouldRaiseAfterWinningFirstRound(List<TrucoCard> hand, TrucoCard vira) {
        HandPower handPower = getSecondRoundHandPower(hand, vira);
        return !handPower.isAtLeast(HandPower.GOOD);
    }

    private boolean shouldRaiseAfterDrawingFirstRound(List<TrucoCard> hand, TrucoCard vira) {
        HandPower handPower = getSecondRoundHandPower(hand, vira);
        return handPower == HandPower.STRONG;
    }

    private boolean shouldRaiseAfterLosingFirstRound(List<TrucoCard> hand, TrucoCard vira) {
        if (hasCopasAndZap(hand, vira)) {
            return true;
        }

        HandPower handPower = getSecondRoundHandPower(hand, vira);
        return handPower.isAtLeast(HandPower.GOOD);
    }

    @Override
    public CardToPlay chooseCard(GameIntel intel) {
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

        if (hasCopasAndZap(hand, vira)) {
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


    @Override
    public int getRaiseResponse(GameIntel intel) {
        boolean isFirstRound = intel.getRoundResults().isEmpty();
        List<GameIntel.RoundResult> rounds = intel.getRoundResults();
        List<TrucoCard> hand = intel.getCards();
        TrucoCard vira = intel.getVira();

        HandPower firstRoundHandPower = getFirstRoundHandPower(hand, vira);

        if (isPair(intel)) return 0;

        if (!isFirstRound) {
            if (rounds.get(0).equals(GameIntel.RoundResult.WON)) {
                HandPower secondRoundHandPower = getSecondRoundHandPower(hand, vira);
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

    private int getHandPower(List<TrucoCard> hand, TrucoCard vira) {
        int power = 0;
        for (TrucoCard card : hand) {
            power += card.relativeValue(vira);
        }
        return power;
    }


    public int getPowerRankFirstRound(List<TrucoCard> hand, TrucoCard vira) {
        return getFirstRoundHandPower(hand, vira).rank();
    }

    public int getPowerRankSecondRound(List<TrucoCard> hand, TrucoCard vira) {
        return getSecondRoundHandPower(hand, vira).rank();
    }

    private HandPower getFirstRoundHandPower(List<TrucoCard> hand, TrucoCard vira) {
        return HandPower.forFirstRound(getHandPower(hand, vira));
    }

    private HandPower getSecondRoundHandPower(List<TrucoCard> hand, TrucoCard vira) {
        return HandPower.forSecondRound(getHandPower(hand, vira));
    }

    private boolean isPair(GameIntel intel) {
        long pairCount = intel.getCards().stream()
                .filter(card -> card.isManilha(intel.getVira()))
                .count();

        return pairCount == 2;
    }

    public boolean hasCopasAndZap(List<TrucoCard> hand, TrucoCard vira) {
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

    public TrucoCard weakestCapableOfWin(TrucoCard opponentCard, TrucoCard vira, List<TrucoCard> hand) {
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