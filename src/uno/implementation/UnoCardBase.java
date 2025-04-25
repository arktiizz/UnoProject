package uno.implementation;

import uno.api.IUnoCard;
import uno.api.IUnoPlayer;

import java.util.Objects;

public abstract class UnoCardBase implements IUnoCard
{
    private final String cardName;
    private final String cardColor;

    public UnoCardBase(String name, String color)
    {
        this.cardName = name;
        this.cardColor = color;
    }

    @Override
    public String getCardName() {
        return cardName;
    }

    @Override
    public String getCardColor()
    {
        return cardColor;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UnoCardBase that = (UnoCardBase) o;
        return Objects.equals(cardName, that.cardName) && Objects.equals(cardColor, that.cardColor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cardName, cardColor);
    }

    @Override
    public String toString() {
        return "Card{" + cardName + "; " + cardColor + '}';
    }

    @Override
    public void applyEffect(IUnoPlayer player) {}

    @Override
    public boolean canCardBePlacedOver(IUnoCard card) { return false; }
}
