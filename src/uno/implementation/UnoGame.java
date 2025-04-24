package uno.implementation;

import uno.api.IUnoCard;
import uno.api.IUnoPlayer;
import uno.api.UnoException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

public class UnoGame
{
	private final List<IUnoPlayer> players = new ArrayList<>();
    UnoCardManager cardManager = new UnoCardManager();
    private int currentPlayer = 0;
    private final boolean doesCurrentPlayerDrawnCard = false;
    private boolean gameRunning = false;

    private OnPlayerDrawCardHandler playerDrawCardHandler;

    private OnPlayerWinHandler onPlayerWinHandler;

    //TODO: Manage the game flow. Init -> Set cards rules
    // -> add players -> start game -> player draw cards
    // -> First player play -> wait player action -> Second player play
    // -> ... -> Player win -> Shutdown game

    // Cards should be created in this class
    // Uno card manager too

    public UnoGame()
    {
    	initCards();
    }
    
    private void initCards()
    {
        for (int i = 0; i <= 9; i++)
        {
            cardManager.addCard(new UnoNumberCard(i, "Blue"));
            cardManager.addCard(new UnoNumberCard(i, "Green"));
            cardManager.addCard(new UnoNumberCard(i, "Red"));
            cardManager.addCard(new UnoNumberCard(i, "Yellow"));
        }
        cardManager.addCard(new UnoPlusTwoCard("Blue"));
        cardManager.addCard(new UnoPlusTwoCard("Green"));
        cardManager.addCard(new UnoPlusTwoCard("Red"));
        cardManager.addCard(new UnoPlusTwoCard("Yellow"));

        cardManager.shuffleDrawPile();
    }
    
    public boolean isGameRunning()
    {
    	return gameRunning;
    }

    public void setPlayerDrawCardHandler(OnPlayerDrawCardHandler playerDrawCardHandler)
    {
        this.playerDrawCardHandler = playerDrawCardHandler;
    }

    public void setOnPlayerWinHandler(OnPlayerWinHandler onPlayerWinHandler)
    {
        this.onPlayerWinHandler = onPlayerWinHandler;
    }

    public void addPlayer(IUnoPlayer player) throws UnoException
    {
        if (isGameRunning())
            throw new UnoException("Can't add player to game, the game is already running");

        if (!players.contains(player))
            players.add(player);
    }
    
    public IUnoPlayer getCurrentTurnPlayer() throws UnoException
    {
        if (players.isEmpty())
            throw new UnoException("Can't get current turn player, no player in the game");

        if (!isGameRunning())
            throw new UnoException("Can't get current turn player, the game is not running");

        return players.get(currentPlayer);
    }
    
    // Return if the card is successfully discarded
    public boolean playerDiscardCard(IUnoPlayer player, IUnoCard card) throws UnoException
    {
        if (player != getCurrentTurnPlayer())
            return false;

        if (!canCardBeDiscarded(card))
            return false;

        if (!player.removeFromHand(card))
            return false;

        cardManager.discardCard(card);

        //check if wins
        if (player.getHand().isEmpty())
            stopGame(player);
        else
            nextPlayer();

        return true;
    }

    public void playerDrawCard(IUnoPlayer player)
    {

        // TODO: Check if the player has already drawn a card this turn
        if (player == null)
            throw new IllegalArgumentException("Failed to player draw card, player is null");

        if (!getCurrentTurnPlayer().equals(player))
            return;
        drawCard(player);
        nextPlayer();
    }

    public boolean canCardBeDiscarded(IUnoCard card)
    {
        IUnoCard lastCard = cardManager.getLastDiscardedCard();
        if (lastCard == null)
            return true;

        if (card instanceof UnoNumberCard numberCard)
        {
            if (lastCard instanceof UnoNumberCard lastNumberCard)
            {
                return lastNumberCard.getCardName().equals(numberCard.getCardName()) ||
                        lastNumberCard.getCardColor().equals(numberCard.getCardColor());
            }

            return false;
        }

        if (card instanceof UnoPlusTwoCard plusTwoCard)
        {
            if (lastCard instanceof UnoPlusTwoCard lastPlusTwoCard)
                return lastPlusTwoCard.getCardColor().equals(plusTwoCard.getCardColor());

            return false;
        }

        return false;
    }
    
    public void startGame()
    {
    	if (players.size() < 2) 
    		throw new IllegalStateException("Failed to start game, too few players");

        for (int i = 0; i < 7; i++)
        {
            for (IUnoPlayer player : players)
                drawCard(player);
        }

    	gameRunning = true;
    }

    private void nextPlayer()
    {
        currentPlayer = (currentPlayer + 1) % players.size();
    }

    private void drawCard(IUnoPlayer player) throws UnoException
    {
        if (player == null)
            throw new IllegalArgumentException("Failed to draw card, player is null");

        IUnoCard drawnCard = cardManager.drawCard();
        if (drawnCard != null)
        {
            player.addToHand(drawnCard);
            if (playerDrawCardHandler != null)
                playerDrawCardHandler.Handle(player, drawnCard);
        }
    }

    public UnoCardManager getCardManager()
    {
        return cardManager;
    }

    public IUnoCard getLastDiscardedCard()
    {
        return getCardManager().getLastDiscardedCard();
    }

    public void stopGame(IUnoPlayer winner)
    {
        if (onPlayerWinHandler != null)
            onPlayerWinHandler.Handle(winner);

        gameRunning = false;
    }

    @FunctionalInterface
    public interface OnPlayerDrawCardHandler
    {
        void Handle(IUnoPlayer player ,IUnoCard card);
    }

    @FunctionalInterface
    public interface OnPlayerWinHandler
    {
        void Handle(IUnoPlayer winner);
    }
}