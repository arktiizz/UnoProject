package uno.api;

import java.util.ArrayList;

public interface IUnoPlayer
{
    public void sayUno();
    public void discardCard(IUnoCard card);
    public void drawCard();
    public void endTurn();

    public IUnoPlayerHand getPlayerHand();
}
