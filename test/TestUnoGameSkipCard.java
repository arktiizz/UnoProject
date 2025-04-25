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

        alice.getPlayerHand().addToHand(new UnoSkipCard("Red")); //Rouge passe
        alice.getPlayerHand().addToHand(new UnoNumberCard(9, "Blue"));
        alice.getPlayerHand().addToHand(new UnoNumberCard(4, "Yellow"));

        bob.getPlayerHand().addToHand(new UnoNumberCard(6, "Yellow"));
        bob.getPlayerHand().addToHand(new UnoNumberCard(6, "Green"));
        bob.getPlayerHand().addToHand(new UnoNumberCard(7, "Blue"));

        charles.getPlayerHand().addToHand(new UnoNumberCard(9, "Bleu"));
        charles.getPlayerHand().addToHand(new UnoSkipCard("Green")); //Vert passe
        charles.getPlayerHand().addToHand(new UnoNumberCard(1, "Red"));


        cardManager = game.getCardManager();
        game.getCardManager().getDrawPile().clear();


        // Initialisation de la pioche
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
        //Vérifier que Alice est bien le joueur courant
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Alice pose le « Passe ton tout rouge »
        alice.discardCard(new UnoSkipCard("Red"));
        //Alice finit son tour
        alice.endTurn();
        //Vérifier que Charles est le joueur courant
        assertEquals(charles,game.getCurrentTurnPlayer());
        //Vérifier que la carte du tas est bien le « Passe ton tour rouge »
        assertEquals(new UnoSkipCard("Red"),game.getLastDiscardedCard());
        //Charles pose le « Passe ton tour vert »

        charles.discardCard(new UnoSkipCard("Green"));
        //Charles finit son tour
        charles.endTurn();
        //Vérifier que Bob est le joueur courant
        assertEquals(bob,game.getCurrentTurnPlayer());
        //Vérifier que la carte du tas est bien le « Passe ton tour vert »
        assertEquals(new UnoSkipCard("Green"),game.getLastDiscardedCard());
        //Bob pose le 6 Vert
        bob.discardCard(new UnoNumberCard(6,"Green"));
        //Bob finit son tour
        bob.endTurn();
        //Vérifier que Charles est le joueur courant
        assertEquals(charles,game.getCurrentTurnPlayer());
        //Vérifier que la carte du tas est bien le 6 Vert
        assertEquals(new UnoNumberCard(6,"Green"),game.getLastDiscardedCard());
    }

    @Test
    public void testIllegalSkipCardOnSingleCard(){
        //Vérifier que Alice est bien le joueur courant
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Alice pose le 9 bleu
        alice.discardCard(new UnoNumberCard(9,"Blue"));
        //Alice finit son tour
        alice.endTurn();
        //Bob pose le 7 Bleu
        bob.discardCard(new UnoNumberCard(7,"Blue"));
        //Bob finit son tour
        bob.endTurn();
        //Vérifier que Charles est le joueur courant
        assertEquals(charles,game.getCurrentTurnPlayer());
        //Vérifier que Charles possède bien 3 cartes
        assertEquals(3,charles.getPlayerHand().getHand().size());
        //Charles pose le « Passe ton tour vert » //Erreur car le tas est Bleu
        assertThrows(IllegalMoveException.class, () -> {charles.discardCard(new UnoSkipCard("Green"));});
        //Charles finit son tour
        //Vérifier dans l’exception appropriée que Charles a toujours 3 cartes +2 de punition
        assertEquals(5,charles.getPlayerHand().getHand().size());

    }
}
