package uno.api;

import java.util.ArrayList;

public interface IUnoPlayerHand
{
    void addToHand(IUnoCard card);

    ArrayList<IUnoCard> getHand();

    IUnoCard removeFromHand(int index);

    boolean removeFromHand(IUnoCard card);
}
