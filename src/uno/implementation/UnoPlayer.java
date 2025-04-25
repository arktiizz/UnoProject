package uno.implementation;

import uno.api.IUnoCard;
import uno.api.IUnoPlayer;
import uno.api.IUnoPlayerHand;

import java.util.ArrayList;

public class UnoPlayer implements IUnoPlayer
{
    private PlayerHand hand;

    public UnoPlayer() { hand = new PlayerHand(); }

    @Override
    public IUnoPlayerHand getPlayerHand() { return hand; }

    @Override
    public void sayUno()
    {
        UnoGame.getInstance().playerSayUno(this);
    }

    @Override
    public void discardCard(IUnoCard card)
    {
        UnoGame.getInstance().playerDiscardCard(this, card);
    }

    @Override
    public void drawCard()
    {
        UnoGame.getInstance().playerDrawCard(this);
    }

    @Override
    public void endTurn()
    {
        UnoGame.getInstance().playerEndTurn(this);
    }
}
