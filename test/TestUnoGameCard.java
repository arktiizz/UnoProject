import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.api.IUnoCard;
import uno.api.IllegalMoveException;
import uno.api.UnoException;
import uno.implementation.*;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class TestUnoGameCard {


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
      cardManager.addCard(new UnoNumberCard(3, "Green"));
      cardManager.addCard(new UnoNumberCard(5, "Blue"));
      cardManager.addCard(new UnoNumberCard(0, "Green"));

      cardManager.discardCard(new UnoNumberCard(8, "Green")); // initial discard pile

    }


    @Test
    public void testLegalCoups() {
      // Verify that the current player is Alice
      assertEquals(alice, game.getCurrentTurnPlayer());
      // Verify that Alice has 3 cards
      assertEquals(3, alice.getPlayerHand().getHand().size());
      // Alice plays the Green 2
      IUnoCard cardToPlay = new UnoNumberCard(2, "Green");
      alice.discardCard(cardToPlay);
      // Verify that Alice has 2 cards
      assertEquals(2, alice.getPlayerHand().getHand().size());
      // Verify that Alice's cards are the Yellow 6 and Red 1
      ArrayList<IUnoCard> Cards = alice.getPlayerHand().getHand();
      assertTrue(Cards.contains(new UnoNumberCard(6, "Yellow")));
      assertTrue(Cards.contains(new UnoNumberCard(1, "Red")));
      // Verify that the discard pile top card is the Green 2
      assertEquals(new UnoNumberCard(2, "Green"), game.getLastDiscardedCard());

      // Verify that the number of cards in the discard pile is 2
      assertEquals(2, cardManager.getDiscardPile().size());
      // Alice ends her turn => Verify that the current player is Bob
      alice.endTurn();
      assertEquals(bob, game.getCurrentTurnPlayer());
      // Verify that Bob has 3 cards
      assertEquals(3, bob.getPlayerHand().getHand().size());
      // Bob chooses the Blue 2
      IUnoCard bobCardToPlay = new UnoNumberCard(2, "Blue");
      // Bob plays the Blue 2
      System.out.println(""+bob.getPlayerHand().getHand().size());
      bob.discardCard(bobCardToPlay);
      bob.endTurn();
      // Verify that Bob has 2 cards
      assertEquals(2, bob.getPlayerHand().getHand().size());
      // Verify that Bob's cards are the Yellow 4 and Red 9
      assertTrue(bob.getPlayerHand().getHand().contains(new UnoNumberCard(4, "Yellow")));
      assertTrue(bob.getPlayerHand().getHand().contains(new UnoNumberCard(9, "Red")));
      // Verify that the top card of the discard pile is the Blue 2
      assertEquals(new UnoNumberCard(2, "Blue"), game.getLastDiscardedCard());
      // Verify that the number of cards in the discard pile is 3
      assertEquals(3, cardManager.getDiscardPile().size());
      // Verify that the current player is Charles
      assertEquals(charles, game.getCurrentTurnPlayer());
    }
    @Test
    public void testIllegalCard(){
      assertEquals(alice, game.getCurrentTurnPlayer());
      IUnoCard _6_JAUNE = new UnoNumberCard(6, "Yellow");
      // Alice plays the Yellow 6 => Verify if the catch block is entered
      assertThrows(IllegalMoveException.class, () -> {alice.discardCard(_6_JAUNE);});
      // Verify that she still has the same number of cards
      assertEquals(5, alice.getPlayerHand().getHand().size());
      // Verify that she still has the card
      ArrayList<IUnoCard> aliceHand = alice.getPlayerHand().getHand();
      assertTrue(aliceHand.contains(_6_JAUNE));
    }
    @Test
    public void testTwoConsecutiveCards(){
      // Alice plays the Green 2 and ends her turn
      alice.discardCard(new UnoNumberCard(2, "Green") );
      alice.endTurn();
      assertEquals(bob, game.getCurrentTurnPlayer());
      // Bob plays the Blue 2 and ends his turn

      bob.discardCard(new UnoNumberCard(2, "Blue") );
      bob.endTurn();
      assertEquals(charles, game.getCurrentTurnPlayer());
      // Charles plays the Blue 7
      charles.discardCard(new UnoNumberCard(7, "Blue") );
      charles.endTurn();
      // Verify that Charles has 2 cards
      assertEquals(2, charles.getPlayerHand().getHand().size());
      // Charles plays the Blue 7 (legal but he has already played)
      // Verify the appropriate catch that Charles still has 2 cards including the Blue 2
      assertThrows(IllegalMoveException.class, () -> {charles.discardCard(new UnoNumberCard(9,"Blue"));});
      assertEquals(4, charles.getPlayerHand().getHand().size());
      assertTrue(charles.getPlayerHand().getHand().contains(new UnoNumberCard(9, "Blue")));

    }
    @Test
    public void testFinishTourWithoutDoingAnything(){
      // Alice ends her turn
      assertThrows(IllegalMoveException.class, () -> {alice.endTurn();});
      // Verify in the catch that Alice still has 3 cards
      assertEquals(5, alice.getPlayerHand().getHand().size());

    }
    @Test
    public void testPlayAndDraw(){
      // Alice plays the Green 2 (OK)
      alice.discardCard(new UnoNumberCard(2, "Green"));
      alice.endTurn();
      // Alice draws a card
      // Verify catch and Alice has 2 cards
      assertThrows(IllegalMoveException.class, () -> {alice.drawCard();});
      assertEquals(4, alice.getPlayerHand().getHand().size());
      // Verify draw pile top card is still the Green 0 // LIFO stack
      assertEquals(new UnoNumberCard(3, "Green"), cardManager.drawCard());
    }
  }