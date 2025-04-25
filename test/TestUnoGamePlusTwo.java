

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


        // Initialisation de la pioche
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
        // Vérifier qu’Alice est le joueur courant
        assertEquals(alice, game.getCurrentTurnPlayer());
        // Alice pose « +2 Vert »
        alice.discardCard(new UnoPlusTwoCard("Green"));
        // Alice finit son tour
        alice.endTurn();
        // Vérifier que Bob est le joueur courant
        assertEquals(bob, game.getCurrentTurnPlayer());
        // Vérifier que Bob possède 3 cartes
        //assertEquals(3, bob.getHand().size());
        // Vérifier que Bob possède 5 cartes
        assertEquals(5, bob.getPlayerHand().getHand().size());
        //ON PART DU PRINCIPE QUE SI IL REÇOIT UN PLUS 2 => SOIT IL PIOCHE SOIT IL JOUE S'IL LE PEUT/VEUT
        bob.drawCard();
        bob.endTurn();
        // Vérifier que Charles est le joueur courant
        assertEquals(charles, game.getCurrentTurnPlayer());
        // Charles pose le « 1 Vert »
        charles.discardCard(new UnoNumberCard(1, "Green"));
        // Charles finit son tour
        charles.endTurn();
        // Vérifier que Charles possède 2 cartes
        assertEquals(2, charles.getPlayerHand().getHand().size());
    }
/* PAS DE CUMUL DANS NOTRE JEU MAIS VOICI LES TESTS QUI AURAIENT ÉTÉ IMPLÉMANTÉS, DE PLUS ON PART DU PRINCIPE
QUE SI LE JOUEUR REÇOIT UN +2, IL PIOCHE 2 CARTES MAIS PEUT SURENCHÉRIR AVEC UN +2 S'IL EN A UN
    @Test
    public void coupLegalPlusDeuxAvecCumul() {
        // Vérifier qu’Alice est le joueur courant
        assertEquals(alice, game.getCurrentTurnPlayer());
        // Alice pioche une carte
        game.playerDrawCard(alice);
        // Alice finit son tour
        game.playerEndTurn(alice);
        // Vérifier que Bob est le joueur courant
        assertEquals(bob, game.getCurrentTurnPlayer());
        // Bob pioche une carte
        game.playerDrawCard(bob);
        // Bob finit son tour
        game.playerEndTurn(bob);
        // Vérifier que Charles est le joueur courant
        assertEquals(charles, game.getCurrentTurnPlayer());
        // Charles pose le « +2 Vert »
        game.playerDiscardCard(charles, new UnoPlusTwoCard("Green"));
        // Charles finit son tour
        game.playerEndTurn(charles);
        // Vérifier que Alice est le joueur courant
        assertEquals(alice, game.getCurrentTurnPlayer());
        // Alice pose le « +2 Vert »
        game.playerDiscardCard(alice, new UnoPlusTwoCard("Green"));
        // Alice finit son tour
        game.playerEndTurn(alice);
        // Vérifier que Bob est le joueur courant
        assertEquals(bob, game.getCurrentTurnPlayer());
        // Vérifier que Bob possède 4 cartes
        //assertEquals(4, bob.getHand().size());
        // Bob encaisse l’attaque (donc pioche 4 cartes et finit son tour automatiquement) ? méthode encaissement ?
        // Vérifier que Bob possède 8 cartes
        assertEquals(8, bob.getHand().size());
        game.playerEndTurn(bob);
        // Vérifier que Charles est le joueur courant
        assertEquals(charles, game.getCurrentTurnPlayer());
    }*/
}