package uno.api;

import java.util.List;

public interface IUnoGame
{
    /* Player management */


    void addPlayer(IUnoPlayer player) throws UnoException;

    void removePlayer(IUnoPlayer player);

    List<IUnoPlayer> getPlayers();

    IUnoPlayer getCurrentTurnPlayer() throws UnoException;



    /* Player moves */


    void playerDiscardCard(IUnoPlayer player, IUnoCard card) throws UnoException, IllegalMoveException;

    void playerDrawCard(IUnoPlayer player) throws IllegalMoveException;

    void playerEndTurn(IUnoPlayer player) throws IllegalMoveException;

    void playerSayUno(IUnoPlayer player);


    /* Game management */
    void startGame(IUnoPlayer startingPlayer) throws UnoException;

    void reset();

    void drawCard(IUnoPlayer player);

    boolean isGameRunning();

    IUnoCard getLastDiscardedCard();

    IUnoPlayer getWinner();
}
