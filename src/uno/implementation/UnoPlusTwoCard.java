package uno.implementation;

import uno.api.IUnoCard;
import uno.api.IUnoPlayer;

public class UnoPlusTwoCard extends UnoCardBase
{
    public UnoPlusTwoCard(String color)
    {
        super("plus2", color);
    }

    @Override
    public boolean canCardBePlacedOver(IUnoCard card)
    {
        return getCardColor().equals(card.getCardColor()) || getCardColor().equals(card.getCardColor());
    }

    @Override
    public void applyEffect(IUnoPlayer player)
    {
        UnoGame.getInstance().drawCard(player);
        UnoGame.getInstance().drawCard(player);
    }
}
