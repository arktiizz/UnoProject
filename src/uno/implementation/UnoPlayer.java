package uno.implementation;

import uno.api.IUnoCard;
import uno.api.IUnoPlayer;

import java.util.ArrayList;

public class UnoPlayer implements IUnoPlayer
{
    private final ArrayList<IUnoCard> hand;

    public UnoPlayer()
    {
        hand = new ArrayList<>();
    }


    @Override
    public void addToHand(IUnoCard card)
    {
        hand.add(card);
    }

    @Override
    public ArrayList<IUnoCard> getHand()
    {
        return hand;
    }

    @Override
    public IUnoCard removeFromHand(int index) {
        return hand.remove(index);
    }

    @Override
    public boolean removeFromHand(IUnoCard card)
    {

        return hand.remove(card);
    }
}
