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
	private List<IUnoPlayer> players = new ArrayList<>();
    private Stack<IUnoCard> drawPile = new Stack<>();
    private Stack<IUnoCard> discardPile = new Stack<>();
    private int currentPlayer = 0;
    private boolean gameRunning = false;
    
    //TODO: Manage the game flow. Init -> Set cards rules
    // -> add players -> start game -> player draw cards
    // -> First player play -> wait player action -> Second player play
    // -> ... -> Player win -> Shutdown game

    // Cards should be created in this class
    // Uno card manager too

    //TODO: Add a player draw card callback

    public UnoGame()
    {
    	initCards();
    }
    
    private void initCards() {
        Collections.shuffle(drawPile);
    }
    
    public boolean isGameRunning()
    {
    	return gameRunning;
    }
    
    public void addPlayer(IUnoPlayer player)
    {
        if (isGameRunning())
        {
            return;
        }
        if (!players.contains(player))
        {
            players.add(player);
        }
    }
    
    public IUnoPlayer getCurrentTurnPlayer()
    {
        if (!players.isEmpty())
        {
        	return players.get(currentPlayer);
        }
        return null;
    }
    
    // Return if the card is successfully discarded
    public boolean playerDiscardCard(IUnoPlayer player, IUnoCard card) throws UnoException
    {
        if (player != getCurrentTurnPlayer())
        {
            return false;
        }
        if (!canCardBeDiscarded(card))
        {
            return false;
        }
        discardPile.push(card);
        player.removeFromHand(card);
        
        //check if wins
        if (player.getHand().isEmpty()) 
        {
            gameRunning = false;
            System.out.println("Le joueur " + currentPlayer + " gagne la partie !");
        } 
        else 
        {
            nextPlayer();
        }
        return true;
    }

    public boolean canCardBeDiscarded(IUnoCard card)
    {
    	if (discardPile.isEmpty())
    	{
            return true;
        }
        IUnoCard topCard = discardPile.peek();
        return card.getCardColor() == topCard.getCardColor() || card.getCardName() == topCard.getCardName();
    }
    
    public void startGame() {
    	if (players.size() < 2) 
    	{
    		throw new IllegalStateException("C'est un peu triste de jouer seul");
    	}
    	gameRunning = true;
    	
    	for (IUnoPlayer player : players) {
    		for (int i = 0; i < 7; i++) {
    			player.addToHand(drawPile.pop());
    		}
    	}
    	
    	//Initialize discard pile
    	discardPile.push(drawPile.pop());
    }
    
    private void nextPlayer() {
        currentPlayer = (currentPlayer + 1) % players.size();
    }

    public void playerDrawCard(IUnoPlayer player) {
        if (drawPile.isEmpty()) {
            reshuffleDiscardIntoDraw();
        }
        if (!drawPile.isEmpty()) {
            player.addToHand(drawPile.pop());
        }
    }

    private void reshuffleDiscardIntoDraw() {
        if (discardPile.size() <= 1) {
            return;
        }
        IUnoCard topCard = discardPile.pop();
        List<IUnoCard> cards = new ArrayList<>(discardPile);
        discardPile.clear();
        discardPile.push(topCard);
        Collections.shuffle(cards);
        drawPile.addAll(cards);
    }
}