import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.api.IUnoCard;
import uno.api.IllegalMoveException;
import uno.implementation.*;

import static org.junit.jupiter.api.Assertions.*;

public class testUnoGamePunishment {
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
        alice.getPlayerHand().addToHand(new UnoNumberCard(1, "Red"));

        bob.getPlayerHand().addToHand(new UnoNumberCard(2, "Blue"));
        bob.getPlayerHand().addToHand(new UnoNumberCard(4, "Yellow"));
        bob.getPlayerHand().addToHand(new UnoNumberCard(9, "Red"));


        charles.getPlayerHand().addToHand(new UnoNumberCard(9, "Blue"));
        charles.getPlayerHand().addToHand(new UnoNumberCard(7, "Blue"));
        charles.getPlayerHand().addToHand(new UnoNumberCard(0, "Blue"));

        game.startGame(alice);
        game.getCardManager().getDrawPile().clear();

        cardManager = game.getCardManager();
        cardManager.addCard(new UnoNumberCard(6, "Yellow"));
        cardManager.addCard(new UnoNumberCard(4, "Red"));
        cardManager.addCard(new UnoNumberCard(2, "Green"));
        cardManager.addCard(new UnoNumberCard(5, "Blue"));
        cardManager.addCard(new UnoNumberCard(0, "Green"));

        cardManager.discardCard(new UnoNumberCard(8, "Green")); // initial discard pile

    }

    @Test
    public void testPunishmentIllegalAlice(){
        //Verify that the current player is Alice
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Alice plays the "Yellow 6" (illegal move)
        assertThrows(IllegalMoveException.class, () -> {alice.discardCard(new UnoNumberCard(6,"Yellow"));});
        //In the appropriate catch block:
        //Punish Alice
        //Verify that Bob is the current player
        assertEquals(bob,game.getCurrentTurnPlayer());
        //Verify that Alice has 5 cards including the "Yellow 6" and the "Blue 5" (the drawn cards)
        assertEquals(5,alice.getPlayerHand().getHand().size());
        assertTrue(alice.getPlayerHand().getHand().contains(new UnoNumberCard(6,"Yellow")));
        assertTrue(alice.getPlayerHand().getHand().contains(new UnoNumberCard(5,"Blue")));
        //Verify that the next card from the draw pile is the "Green 2"
        assertEquals(new UnoNumberCard(2,"Green"),cardManager.drawCard());
    }

    public void testIllegalActionBob(){
        //Verify that the current player is Alice
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Bob draws a card (not his turn)
        assertThrows(IllegalMoveException.class, () -> {bob.drawCard();});
        //In the appropriate catch block:
        //Punish Bob
        assertEquals(5,bob.getPlayerHand().getHand().size());
        //Verify that Alice is still the current player
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Verify that Bob has 5 cards including the "Yellow 6" and the "Blue 5" (the 2 drawn cards)
        assertTrue(bob.getPlayerHand().getHand().contains(new UnoNumberCard(6,"Yellow")));
        assertTrue(bob.getPlayerHand().getHand().contains(new UnoNumberCard(5,"Blue")));
        //Verify that the next card from the draw pile is the "Green 2"
        assertEquals(new UnoNumberCard(2,"Green"),cardManager.drawCard());
    }
}