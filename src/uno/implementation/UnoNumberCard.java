package uno.implementation;

import uno.api.IUnoCard;
import uno.api.IUnoPlayer;

public class UnoNumberCard extends UnoCardBase
{
    public UnoNumberCard(int number, String color)
    {
        super(String.valueOf(number), color);
    }

    @Override
    public boolean canCardBePlacedOver(IUnoCard card)
    {
        return getCardColor().equals(card.getCardColor()) || getCardColor().equals(card.getCardColor());
    }
}
