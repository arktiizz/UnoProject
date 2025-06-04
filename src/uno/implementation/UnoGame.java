package uno.implementation;

import uno.api.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class UnoGame implements IUnoGame
{
    private static UnoGame instance = null;

	private final LinkedList<IUnoPlayer> players = new LinkedList<>();
    private final ArrayList<IUnoPlayer> playersHowSaidUno = new ArrayList<>();
    UnoCardManager cardManager = new UnoCardManager();
    private int currentPlayer = 0;
    private boolean gameRunning = false;

    private boolean doesLastCardEffectApplied = false;

    private boolean hasPlayerPlayedCard = false;
    private boolean hasPlayerDrawnCard = false;

    private IUnoPlayer gameWinner = null;

    private UnoGame()
    {
    	// Init cards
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

        cardManager.addCard(new UnoSkipCard("Blue"));
        cardManager.addCard(new UnoSkipCard("Green"));
        cardManager.addCard(new UnoSkipCard("Red"));
        cardManager.addCard(new UnoSkipCard("Yellow"));

        cardManager.shuffleDrawPile();
    }

    public static UnoGame getInstance()
    {
        if (instance == null)
            instance = new UnoGame();
        return instance;
    }

    @Override
    public void addPlayer(IUnoPlayer player) throws UnoException
    {
        if (isGameRunning())
            throw new UnoException("Can't add player to game, the game is already running");

        if (!players.contains(player))
            players.addLast(player);
    }

    @Override
    public void removePlayer(IUnoPlayer player)
    {
        if (player == null)
            return;

        players.remove(player);

        if (isGameRunning())
        {
            if (players.size() == 1)
                stopGame(players.getFirst());
        }
    }

    @Override
    public List<IUnoPlayer> getPlayers()
    {
        return players;
    }
    @Override
    public IUnoPlayer getCurrentTurnPlayer() throws UnoException
    {
        if (players.isEmpty())
            throw new UnoException("Can't get current turn player, no player in the game");

        if (!isGameRunning())
            throw new UnoException("Can't get current turn player, the game is not running");

        return players.get(currentPlayer);
    }

    // Return if the card is successfully discarded
    @Override
    public void playerDiscardCard(IUnoPlayer player, IUnoCard card) throws UnoException, IllegalMoveException
    {
        if (player != getCurrentTurnPlayer())
        {
            punishPlayer(player, false);
            throw new IllegalMoveException("Can't perform actions, player is not the current player");
        }

        if (getLastDiscardedCard() != null && !getLastDiscardedCard().canCardBePlacedOver(card))
        {
            punishPlayer(player, true);
            throw new IllegalMoveException("Can't place this card");
        }

        if(hasPlayerPlayedCard)
        {
            punishPlayer(player, true);
            throw new IllegalMoveException("Player already discarded a card");
        }

        if (player.getPlayerHand().getHand().size() == 1 && !playersHowSaidUno.contains(player))
        {
            punishPlayer(player, false);
            throw new IllegalMoveException("Player don't said uno before placing his last card");
        }
        player.getPlayerHand().removeFromHand(card);

        cardManager.discardCard(card);

        hasPlayerPlayedCard = true;

        doesLastCardEffectApplied = false;

        //check if wins
        if (player.getPlayerHand().getHand().isEmpty())
            stopGame(player);
    }

    @Override
    public void playerDrawCard(IUnoPlayer player) throws IllegalMoveException
    {
        if (player == null)
            throw new IllegalArgumentException("Failed to player draw card, player is null");

        if (!player.equals(getCurrentTurnPlayer()))
        {
            punishPlayer(player, false);
            throw new IllegalMoveException("Can't perform actions, player is not the current player");
        }

        if (hasPlayerDrawnCard || hasPlayerPlayedCard)
        {
            punishPlayer(player, false);
            throw new IllegalMoveException("Player already played this turn");
        }

        hasPlayerDrawnCard = true;
        drawCard(player);
    }

    @Override
    public void playerSayUno(IUnoPlayer player)
    {
        if (player == null)
            throw new IllegalArgumentException("Failed to player draw card, player is null");

        if (player.getPlayerHand().getHand().size() > 1)
        {
            punishPlayer(player, false);
            throw new IllegalMoveException("Uno said with more than 1 card in the player hand");
        }

        if (!playersHowSaidUno.contains(player))
            playersHowSaidUno.add(player);
    }

    @Override
    public void playerEndTurn(IUnoPlayer player) throws IllegalMoveException
    {
        if (player == null)
            throw new IllegalArgumentException("Failed to player draw card, player is null");

        if (player != getCurrentTurnPlayer())
        {
            punishPlayer(player, false);
            throw new IllegalMoveException("Can't perform actions, player is not the current player");
        }
        if (!hasPlayerDrawnCard && !hasPlayerPlayedCard)
        {
            punishPlayer(player, true);
            throw new IllegalMoveException("Can't end the turn, the player doesn't do actions");
        }
        nextPlayer();
    }

    public void punishPlayer(IUnoPlayer player, boolean skipTurn)
    {
        drawCard(player);
        drawCard(player);

        if (skipTurn && player.equals(getCurrentTurnPlayer()))
            nextPlayer();
    }

    private void turnStart(IUnoPlayer player)
    {
        if (!doesLastCardEffectApplied)
        {
            doesLastCardEffectApplied = true;
            if(getLastDiscardedCard() != null)
                getLastDiscardedCard().applyEffect(player);
        }
    }

    @Override
    public void startGame(IUnoPlayer startingPlayer) throws UnoException
    {
        if (startingPlayer == null || !players.contains(startingPlayer))
            throw new IllegalArgumentException("Starting player is invalid");

        if (isGameRunning())
            throw new UnoException("Failed to start game, game is already running");

    	if (players.size() < 2)
    		throw new IllegalStateException("Failed to start game, too few players");

    	gameRunning = true;

        currentPlayer = players.indexOf(startingPlayer);

        turnStart(getCurrentTurnPlayer());
    }

    public void nextPlayer()
    {
        hasPlayerPlayedCard = false;
        hasPlayerDrawnCard = false;

        currentPlayer = (currentPlayer + 1) % players.size();

        turnStart(getCurrentTurnPlayer());
    }

    @Override
    public void drawCard(IUnoPlayer player)
    {
        if (player == null)
            throw new IllegalArgumentException("Failed to draw card, player is null");

        IUnoCard drawnCard = cardManager.drawCard();
        if (drawnCard != null)
        {
            player.getPlayerHand().addToHand(drawnCard);

            playersHowSaidUno.remove(player);

        }
    }

    private void stopGame(IUnoPlayer winner) throws UnoException
    {
        if (!isGameRunning())
            throw new UnoException("Failed to stop game, game is not running");

        gameRunning = false;

        gameWinner = winner;
    }

    @Override
    public void reset()
    {
        gameRunning = false;
        hasPlayerPlayedCard = false;
        hasPlayerDrawnCard = false;
        doesLastCardEffectApplied = false;
        players.clear();
        playersHowSaidUno.clear();
        cardManager.reset();
    }

    @Override
    public boolean isGameRunning()
    {
        return gameRunning;
    }

    public UnoCardManager getCardManager() {
        return cardManager;
    }

    @Override
    public IUnoCard getLastDiscardedCard() {
        return getCardManager().getLastDiscardedCard();
    }

    @Override
    public IUnoPlayer getWinner() { return gameWinner; }
}