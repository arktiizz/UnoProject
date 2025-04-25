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

        cardManager.discardCard(new UnoNumberCard(8, "Green")); // tas initial

    }

    @Test
    public void testPunishmentIllegalAlice(){
        //Vérifier que le joueur courant est bien Alice
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Alice pose le « 6 jaune » (coup illégal)
        assertThrows(IllegalMoveException.class, () -> {alice.discardCard(new UnoNumberCard(6,"Yellow"));});
        //Dans le catch approprié :
        //Punir Alice
        //Vérifier que Bob est le joueur courant
        assertEquals(bob,game.getCurrentTurnPlayer());
        //Vérifier que Alice possède 5 cartes dont le « 6 jaune » et le « 4 rouge » (les  cartes de la pioche)
        assertEquals(5,alice.getPlayerHand().getHand().size());
        assertTrue(alice.getPlayerHand().getHand().contains(new UnoNumberCard(6,"Yellow")));
        assertTrue(alice.getPlayerHand().getHand().contains(new UnoNumberCard(5,"Blue")));
        //Vérifier que la prochaine carte de la pioche est le « 2 vert »
        assertEquals(new UnoNumberCard(2,"Green"),cardManager.drawCard());
    }

    public void testIllegalActionBob(){
        //Vérifier que le joueur courant est bien Alice
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Bob pioche (ce n’est pas son tour)
        assertThrows(IllegalMoveException.class, () -> {bob.drawCard();});
        //Dans le catch approprié :
        //Punir Bob
        assertEquals(5,bob.getPlayerHand().getHand().size());
        //Vérifier que Alice est toujours le joueur courant
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Vérifier que Bob possède 5 cartes dont le « 6 jaune » et le « 4 rouge » (les 2 cartes de la pioche)
        assertTrue(bob.getPlayerHand().getHand().contains(new UnoNumberCard(6,"Yellow")));
        assertTrue(bob.getPlayerHand().getHand().contains(new UnoNumberCard(5,"Blue")));
        //Vérifier que la prochaine carte de la pioche est le « 2 vert »
        assertEquals(new UnoNumberCard(2,"Green"),cardManager.drawCard());
    }
}
