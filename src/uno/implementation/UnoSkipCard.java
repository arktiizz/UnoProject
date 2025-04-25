package uno.implementation;

import uno.api.IUnoCard;
import uno.api.IUnoPlayer;

public class UnoSkipCard extends UnoCardBase
{
    public UnoSkipCard(String color)
    {
        super("Skip", color);
    }

    @Override
    public boolean canCardBePlacedOver(IUnoCard card)
    {
        return getCardColor().equals(card.getCardColor()) || getCardColor().equals(card.getCardColor());
    }

    @Override
    public void applyEffect(IUnoPlayer player)
    {
        UnoGame.getInstance().nextPlayer();
    }
}
