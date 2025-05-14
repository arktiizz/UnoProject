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
    public void sayUno() throws IllegalArgumentException
    {
        UnoGame.getInstance().playerSayUno(this);
    }

    @Override
    public void discardCard(IUnoCard card) throws IllegalArgumentException
    {
        UnoGame.getInstance().playerDiscardCard(this, card);
    }

    @Override
    public void drawCard() throws IllegalArgumentException
    {
        UnoGame.getInstance().playerDrawCard(this);
    }

    @Override
    public void endTurn() throws IllegalArgumentException
    {
        UnoGame.getInstance().playerEndTurn(this);
    }
}
