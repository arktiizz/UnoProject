package uno;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.implementation.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestUnoGamePlusTwo {
    private UnoGame game;
    private UnoPlayer alice;
    private UnoPlayer bob;
    private UnoPlayer charles;
    private UnoCardManager cardManager;

    @BeforeEach
    public void init() {
        game = UnoGame.getInstance();
        game.reset();
        alice = new UnoPlayer();
        bob = new UnoPlayer();
        charles = new UnoPlayer();

        game.addPlayer(alice);
        game.addPlayer(bob);
        game.addPlayer(charles);

        alice.getPlayerHand().addToHand(new UnoPlusTwoCard("Green"));
        alice.getPlayerHand().addToHand(new UnoNumberCard(9, "Blue"));
        alice.getPlayerHand().addToHand(new UnoNumberCard(4, "Yellow"));

        bob.getPlayerHand().addToHand(new UnoNumberCard(6, "Yellow"));
        bob.getPlayerHand().addToHand(new UnoNumberCard(6, "Green"));
        bob.getPlayerHand().addToHand(new UnoNumberCard(7, "Blue"));

        charles.getPlayerHand().addToHand(new UnoNumberCard(1, "Blue"));
        charles.getPlayerHand().addToHand(new UnoPlusTwoCard("Green"));
        charles.getPlayerHand().addToHand(new UnoNumberCard(1, "Green"));


        cardManager = game.getCardManager();
        game.getCardManager().getDrawPile().clear();


        // Draw pile initialization
        cardManager.addCard(new UnoNumberCard(0, "Blue"));
        cardManager.addCard(new UnoNumberCard(8, "Green"));
        cardManager.addCard(new UnoNumberCard(2, "Green"));
        cardManager.addCard(new UnoNumberCard(4, "Red"));
        cardManager.addCard(new UnoNumberCard(2, "Green"));
        cardManager.discardCard(new UnoNumberCard(9, "Green"));
        game.startGame(alice);
    }

    @Test
    public void testLegalPlusTwo() {
        // Verify that Alice is the current player
        assertEquals(alice, game.getCurrentTurnPlayer());
        // Alice plays "+2 Green"
        alice.discardCard(new UnoPlusTwoCard("Green"));
        // Alice ends her turn
        alice.endTurn();
        // Verify that Bob is the current player
        assertEquals(bob, game.getCurrentTurnPlayer());
        // Verify that Bob has 3 cards
        //assertEquals(3, bob.getHand().size());
        // Verify that Bob has 5 cards
        assertEquals(5, bob.getPlayerHand().getHand().size());
        //WE ASSUME THAT IF A PLAYER RECEIVES A +2 => EITHER THEY DRAW OR THEY PLAY IF THEY CAN/WANT TO
        bob.drawCard();
        bob.endTurn();
        // Verify that Charles is the current player
        assertEquals(charles, game.getCurrentTurnPlayer());
        // Charles plays the "Green 1"
        charles.discardCard(new UnoNumberCard(1, "Green"));
        // Charles ends his turn
        charles.endTurn();
        // Verify that Charles has 2 cards
        assertEquals(2, charles.getPlayerHand().getHand().size());
    }
/* NO STACKING IN OUR GAME BUT HERE ARE THE TESTS THAT WOULD HAVE BEEN IMPLEMENTED, MOREOVER WE ASSUME
THAT IF THE PLAYER RECEIVES A +2, THEY DRAW 2 CARDS BUT CAN OVERBID WITH A +2 IF THEY HAVE ONE
    @Test
    public void legalPlusTwoWithStacking() {
        // Verify that Alice is the current player
        assertEquals(alice, game.getCurrentTurnPlayer());
        // Alice draws a card
        game.playerDrawCard(alice);
        // Alice ends her turn
        game.playerEndTurn(alice);
        // Verify that Bob is the current player
        assertEquals(bob, game.getCurrentTurnPlayer());
        // Bob draws a card
        game.playerDrawCard(bob);
        // Bob ends his turn
        game.playerEndTurn(bob);
        // Verify that Charles is the current player
        assertEquals(charles, game.getCurrentTurnPlayer());
        // Charles plays the "+2 Green"
        game.playerDiscardCard(charles, new UnoPlusTwoCard("Green"));
        // Charles ends his turn
        game.playerEndTurn(charles);
        // Verify that Alice is the current player
        assertEquals(alice, game.getCurrentTurnPlayer());
        // Alice plays the "+2 Green"
        game.playerDiscardCard(alice, new UnoPlusTwoCard("Green"));
        // Alice ends her turn
        game.playerEndTurn(alice);
        // Verify that Bob is the current player
        assertEquals(bob, game.getCurrentTurnPlayer());
        // Verify that Bob has 4 cards
        //assertEquals(4, bob.getHand().size());
        // Bob takes the hit (so draws 4 cards and ends his turn automatically)? hit method?
        // Verify that Bob has 8 cards
        assertEquals(8, bob.getHand().size());
        game.playerEndTurn(bob);
        // Verify that Charles is the current player
        assertEquals(charles, game.getCurrentTurnPlayer());
    }*/
}