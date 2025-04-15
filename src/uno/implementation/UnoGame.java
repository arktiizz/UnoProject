package uno.implementation;

import uno.api.IUnoCard;
import uno.api.IUnoPlayer;

public class UnoGame
{
    //TODO: Manage the game flow. Init -> Set cards rules
    // -> add players -> start game -> player draw cards
    // -> First player play -> wait player action -> Second player play
    // -> ... -> Player win -> Shutdown game

    // Cards should be created in this class
    // Uno card manager too

    //TODO: Add a player draw card callback

    public UnoGame()
    {

    }

    public boolean isGameRunning()
    {
        // TODO: complete
        return false;
    }

    public void addPlayer(IUnoPlayer player)
    {
        if (isGameRunning())
            return;

        //TODO: check and add player
    }


    public IUnoPlayer getCurrentTurnPlayer()
    {
        //TODO: Complete
        return null;
    }

    // Return if the card is succssfull discarded
    public boolean playerDiscardCard(IUnoPlayer player, IUnoCard card)
    {
        if (player != getCurrentTurnPlayer())
            return false;

        if (!canCardBeDiscarded(card))
            return false;

        // TODO: discard

        // TODO: Next player
        return true;
    }

    public boolean canCardBeDiscarded(IUnoCard card)
    {
        //TODO: check for rules
        return false;
    }

}
