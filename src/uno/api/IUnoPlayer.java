package uno.api;

import java.util.ArrayList;

public interface IUnoPlayer
{
    void addToHand(IUnoCard card);

    ArrayList<IUnoCard> getHand();

    IUnoCard removeFromHand(int index);

    boolean removeFromHand(IUnoCard card);

}
