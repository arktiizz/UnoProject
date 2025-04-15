package server.app;

import uno.implementation.UnoCardManager;
import uno.implementation.UnoNumberCard;
import uno.implementation.UnoPlayer;

public class ServerApplication
{
    public static void main(String[] args)
    {
        UnoCardManager gameManager = new UnoCardManager();
        gameManager.addCard(new UnoNumberCard(0, "Blue"));
        gameManager.addCard(new UnoNumberCard(1, "Red"));
        gameManager.addCard(new UnoNumberCard(2, "Green"));
        gameManager.addCard(new UnoNumberCard(3, "Yellow"));

        gameManager.shuffleDrawPile();

        UnoPlayer player1 = new UnoPlayer();
        player1.addToHand(gameManager.drawCard());
        System.out.println(player1.getHand().getFirst().getCardColor() + " " + player1.getHand().getFirst().getCardName());
    }
}
