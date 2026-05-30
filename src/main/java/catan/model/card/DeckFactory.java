package catan.model.card;

import catan.api.ExperimentCard;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

public class DeckFactory {
    public static final int DEFAULT_KNIGHT_COUNT = 15;
    public static final int DEFAULT_VICTORY_POINT_COUNT = 5;
    public static final int DEFAULT_ROAD_BUILDING_COUNT = 2;
    public static final int DEFAULT_MONOPOLY_COUNT = 2;

    private DeckFactory() {
    }

    public static Deck createDefaultDeck() {
        return builderWithDefaultCards().build();
    }

    public static Builder builderWithDefaultCards() {
        return builder()
                .addCard(KnightCard.class, DEFAULT_KNIGHT_COUNT)
                .addCard(VictoryPointCard.class, DEFAULT_VICTORY_POINT_COUNT)
                .addCard(RoadBuildingCard.class, DEFAULT_ROAD_BUILDING_COUNT)
                .addCard(MonopolyCard.class, DEFAULT_MONOPOLY_COUNT);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final List<Class<? extends ExperimentCard>> cardClasses = new ArrayList<>();

        private Builder() {
        }

        public Builder addCard(Class<? extends ExperimentCard> cardClass, int quantity) {
            if (cardClass == null) {
                throw new IllegalArgumentException("Card class cannot be null!");
            }
            if (quantity < 0) {
                throw new IllegalArgumentException("Card quantity cannot be negative!");
            }
            for (int i = 0; i < quantity; i++) {
                cardClasses.add(cardClass);
            }
            return this;
        }

        public Deck build() {
            Deck deck = new Deck();
            for (Class<? extends ExperimentCard> cardClass : cardClasses) {
                deck.addToDeck(createCard(cardClass));
            }
            deck.shuffle();
            return deck;
        }
        private static ExperimentCard createCard(Class<? extends ExperimentCard> cardClass) {
            try {
                return cardClass.getDeclaredConstructor().newInstance();
            } catch (NoSuchMethodException exception) {
                throw new IllegalArgumentException("Card class must have a no-argument constructor: " + cardClass.getName(), exception);
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException exception) {
                throw new IllegalStateException("Failed to create card: " + cardClass.getName(), exception);
            }
        }
    }
}
