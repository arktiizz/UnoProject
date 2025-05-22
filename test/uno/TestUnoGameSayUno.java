package uno;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.api.IllegalMoveException;
import uno.implementation.*;

import static org.junit.jupiter.api.Assertions.*;

public class TestUnoGameSayUno {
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

        alice.getPlayerHand().addToHand(new UnoNumberCard(2, "Green"));
        alice.getPlayerHand().addToHand(new UnoNumberCard(6, "Yellow"));


        bob.getPlayerHand().addToHand(new UnoNumberCard(2, "Blue"));
        bob.getPlayerHand().addToHand(new UnoNumberCard(4, "Yellow"));



        charles.getPlayerHand().addToHand(new UnoNumberCard(9, "Blue"));
        charles.getPlayerHand().addToHand(new UnoNumberCard(7, "Blue"));


        game.startGame(alice);
        game.getCardManager().getDrawPile().clear();

        cardManager = game.getCardManager();
        cardManager.addCard(new UnoNumberCard(6, "Yellow"));
        cardManager.addCard(new UnoNumberCard(2, "Green"));
        cardManager.addCard(new UnoNumberCard(5, "Red"));
        cardManager.addCard(new UnoNumberCard(0, "Green"));
        cardManager.addCard(new UnoNumberCard(3, "Blue"));

        cardManager.discardCard(new UnoNumberCard(8, "Green")); // initial discard pile

    }

    @Test
    public void testUnoAtTheRightTime(){
        //Verify that Alice has indeed 2 cards
        assertEquals(2,alice.getPlayerHand().getHand().size());
        //Alice plays the Green 2
        alice.discardCard(new UnoNumberCard(2,"Green"));
        //Alice says Uno!
        alice.sayUno();
        //Alice ends her turn
        alice.endTurn();
        //Verify that Alice now has only one card left
        assertEquals(1,alice.getPlayerHand().getHand().size());
        //Verify that the top card of the discard pile is the Green 2
        assertEquals(new UnoNumberCard(2,"Green"),game.getLastDiscardedCard());
        //Verify that the current player is Bob
        assertEquals(bob,game.getCurrentTurnPlayer());
    }
    @Test
    public void testForgetSayUno(){
        //Alice plays the Green 2
        alice.discardCard(new UnoNumberCard(2,"Green"));
        // WE ASSUME THAT WE CAN SAY UNO WHENEVER WE WANT AS LONG AS SHE STILL HAS HER LAST CARD
        alice.endTurn();
        //Verify that the top card of the discard pile is the Green 2
        assertEquals(new UnoNumberCard(2,"Green"),game.getLastDiscardedCard());
        //Make the other players play so it's Alice's turn again
        bob.drawCard();
        bob.endTurn();
        charles.drawCard();
        charles.endTurn();
        //Alice plays => Exception because she plays her last card without saying UNO!
        assertThrows(IllegalMoveException.class, () -> {alice.discardCard(new UnoNumberCard(6,"Yellow"));});
        //Verify that the current player is therefore Bob
        assertEquals(bob,game.getCurrentTurnPlayer());
    }

    @Test
    public void testUnoButPassYourTurn(){
        //Verify Alice current player
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Bob says Uno! => throws catch:
        assertThrows(IllegalMoveException.class, () -> {bob.sayUno();});
        //Verify that Alice is still the current player
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Verify that the top card of the discard pile is the Green 8
        assertEquals(new UnoNumberCard(8,"Green"),game.getLastDiscardedCard());
    }
}