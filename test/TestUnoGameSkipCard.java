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
        game = new UnoGame();

        alice = new UnoPlayer();
        bob = new UnoPlayer();
        charles = new UnoPlayer();

        game.addPlayer(alice);
        game.addPlayer(bob);
        game.addPlayer(charles);

        alice.addToHand(new UnoSkipCard("Red")); //Rouge passe
        alice.addToHand(new UnoNumberCard(9, "Blue"));
        alice.addToHand(new UnoNumberCard(4, "Yellow"));

        bob.addToHand(new UnoNumberCard(6, "Yellow"));
        bob.addToHand(new UnoNumberCard(6, "Green"));
        bob.addToHand(new UnoNumberCard(7, "Blue"));

        charles.addToHand(new UnoNumberCard(9, "Bleu"));
        charles.addToHand(new UnoSkipCard("Green")); //Vert passe
        charles.addToHand(new UnoNumberCard(1, "Red"));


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
        game.playerDiscardCard(alice, new UnoSkipCard("Red"));
        //Alice finit son tour
        game.playerEndTurn(alice);
        //Vérifier que Charles est le joueur courant
        assertEquals(charles,game.getCurrentTurnPlayer());
        //Vérifier que la carte du tas est bien le « Passe ton tour rouge »
        assertEquals(new UnoSkipCard("Red"),game.getLastDiscardedCard());
        //Charles pose le « Passe ton tour vert »
        game.playerDiscardCard(charles, new UnoSkipCard("Green"));
        //Charles finit son tour
        game.playerEndTurn(charles);
        //Vérifier que Bob est le joueur courant
        assertEquals(bob,game.getCurrentTurnPlayer());
        //Vérifier que la carte du tas est bien le « Passe ton tour vert »
        assertEquals(new UnoSkipCard("Green"),game.getLastDiscardedCard());
        //Bob pose le 6 Vert
        game.playerDiscardCard(bob,new UnoNumberCard(6,"Green"));
        //Bob finit son tour
        game.playerEndTurn(bob);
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
        game.playerDiscardCard(alice,new UnoNumberCard(9,"Blue"));
        //Alice finit son tour
        game.playerEndTurn(alice);
        //Bob pose le 7 Bleu
        game.playerDiscardCard(bob,new UnoNumberCard(7,"Blue"));
        //Bob finit son tour
        game.playerEndTurn(bob);
        //Vérifier que Charles est le joueur courant
        assertEquals(charles,game.getCurrentTurnPlayer());
        //Vérifier que Charles possède bien 3 cartes
        assertEquals(3,charles.getHand().size());
        //Charles pose le « Passe ton tour vert » //Erreur car le tas est Bleu
        assertThrows(IllegalMoveException.class, () -> {game.playerDiscardCard(charles, new UnoSkipCard("Green"));});
        //Charles finit son tour
        //Vérifier dans l’exception appropriée que Charles a toujours 3 cartes
        assertEquals(3,charles.getHand().size());

    }
}
