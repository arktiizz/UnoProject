package uno;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.api.IllegalMoveException;
import uno.implementation.*;

import static org.junit.jupiter.api.Assertions.*;

public class TestUnoGameSkipCard {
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

        alice.getPlayerHand().addToHand(new UnoSkipCard("Red")); //Red Skip
        alice.getPlayerHand().addToHand(new UnoNumberCard(9, "Blue"));
        alice.getPlayerHand().addToHand(new UnoNumberCard(4, "Yellow"));

        bob.getPlayerHand().addToHand(new UnoNumberCard(6, "Yellow"));
        bob.getPlayerHand().addToHand(new UnoNumberCard(6, "Green"));
        bob.getPlayerHand().addToHand(new UnoNumberCard(7, "Blue"));

        charles.getPlayerHand().addToHand(new UnoNumberCard(9, "Blue"));
        charles.getPlayerHand().addToHand(new UnoSkipCard("Green")); //Green Skip
        charles.getPlayerHand().addToHand(new UnoNumberCard(1, "Red"));


        cardManager = game.getCardManager();
        game.getCardManager().getDrawPile().clear();


        // Draw pile initialization
        cardManager.addCard(new UnoNumberCard(0, "Blue"));
        cardManager.addCard(new UnoNumberCard(8, "Green"));
        cardManager.addCard(new UnoNumberCard(2, "Green"));
        cardManager.addCard(new UnoNumberCard(4, "Red"));
        cardManager.addCard(new UnoNumberCard(2, "Green"));
        cardManager.discardCard(new UnoNumberCard(9, "Red"));
        game.startGame(alice);
    }
    @Test
    public void testLegalBlowsWithSkipCard(){
        //Verify that Alice is indeed the current player
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Alice plays the "Red Skip"
        alice.discardCard(new UnoSkipCard("Red"));
        //Alice ends her turn
        alice.endTurn();
        //Verify that Charles is the current player
        assertEquals(charles,game.getCurrentTurnPlayer());
        //Verify that the card on the discard pile is indeed the "Red Skip"
        assertEquals(new UnoSkipCard("Red"),game.getLastDiscardedCard());
        //Charles plays the "Green Skip"

        charles.discardCard(new UnoSkipCard("Green"));
        //Charles ends his turn
        charles.endTurn();
        //Verify that Bob is the current player
        assertEquals(bob,game.getCurrentTurnPlayer());
        //Verify that the card on the discard pile is indeed the "Green Skip"
        assertEquals(new UnoSkipCard("Green"),game.getLastDiscardedCard());
        //Bob plays the Green 6
        bob.discardCard(new UnoNumberCard(6,"Green"));
        //Bob ends his turn
        bob.endTurn();
        //Verify that Charles is the current player
        assertEquals(charles,game.getCurrentTurnPlayer());
        //Verify that the card on the discard pile is indeed the Green 6
        assertEquals(new UnoNumberCard(6,"Green"),game.getLastDiscardedCard());
    }

    @Test
    public void testIllegalSkipCardOnSingleCard(){
        //Verify that Alice is indeed the current player
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Alice plays the Blue 9
        alice.discardCard(new UnoNumberCard(9,"Blue"));
        //Alice ends her turn
        alice.endTurn();
        //Bob plays the Blue 7
        bob.discardCard(new UnoNumberCard(7,"Blue"));
        //Bob ends his turn
        bob.endTurn();
        //Verify that Charles is the current player
        assertEquals(charles,game.getCurrentTurnPlayer());
        //Verify that Charles has indeed 3 cards
        assertEquals(3,charles.getPlayerHand().getHand().size());
        //Charles plays the "Green Skip" //Error because the discard pile is Blue
        assertThrows(IllegalMoveException.class, () -> {charles.discardCard(new UnoSkipCard("Green"));});
        //Charles ends his turn
        //Verify in the appropriate exception that Charles still has 3 cards +2 penalty
        assertEquals(5,charles.getPlayerHand().getHand().size());

    }
}