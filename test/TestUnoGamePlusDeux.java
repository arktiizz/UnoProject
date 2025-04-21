import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.implementation.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestUnoGamePlusDeux {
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

        alice.addToHand(new UnoPlusTwoCard("plus2", "Vert"));
        alice.addToHand(new UnoNumberCard(9, "Bleu"));
        alice.addToHand(new UnoNumberCard(4, "Jaune"));

        bob.addToHand(new UnoNumberCard(6, "Jaune"));
        bob.addToHand(new UnoNumberCard(6, "Vert"));
        bob.addToHand(new UnoNumberCard(7, "Bleu"));

        charles.addToHand(new UnoNumberCard(1, "Bleu"));
        charles.addToHand(new UnoPlusTwoCard("plus2", "Vert"));
        charles.addToHand(new UnoNumberCard(1, "Vert"));


        UnoCardManager cardManager = new UnoCardManager();
        //le tas
        cardManager.discardCard(new UnoNumberCard(9, "Vert"));
        //la pioche
        cardManager.addCard(new UnoNumberCard(0, "Bleu"));
        cardManager.addCard(new UnoNumberCard(8, "Vert"));
        cardManager.addCard(new UnoNumberCard(2, "Vert"));
        cardManager.addCard(new UnoNumberCard(4, "Rouge"));
        cardManager.addCard(new UnoNumberCard(2, "Vert"));
    }

    @Test
    public void coupLegalPlusDeux(){
        //Vérifier qu’Alice est le joueur courant
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Alice pose « +2 Vert »
        assertTrue(game.playerDiscardCard(alice,new UnoPlusTwoCard("plus2","vert")));
        //Alice finit son tour
        //Vérifier que Bob est le joueur courant
        assertEquals(bob,game.getCurrentTurnPlayer());
        //Vérifier que Bob possède 3 cartes
        assertEquals(3,bob.getHand().size());
        //Bob doit encaisser l’attaque (donc piocher 2 cartes et finir automatiquement son tour) ? à faire méthode
        //Vérifier que Bob possède 5 cartes
        assertEquals(5,bob.getHand().size());
        //Vérifier que Charles est le joueur courant
        assertEquals(charles, game.getCurrentTurnPlayer());
        //Charles pose le « 1 Vert »
        assertTrue(game.playerDiscardCard(bob,new UnoNumberCard(1,"vert")));
        //Charles finit son tour
        //Vérifier que Charles possède 2 cartes
        assertEquals(2,charles.getHand().size());
    }

    @Test
    public void coupLegalPlusDeuxAvecCumul(){
        //Vérifier qu’Alice est le joueur courant
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Alice pioche une carte
        alice.addToHand(cardManager.drawCard());
        //Alice finit son tour
        //Vérifier que Bob est le joueur courant
        assertEquals(bob,game.getCurrentTurnPlayer());
        //Bob pioche une carte
        bob.addToHand(cardManager.drawCard());
        // Bob finit son tour
        //Vérifier que Charles est le joueur courant
        assertEquals(charles,game.getCurrentTurnPlayer());
        //Charles pose le « +2 Vert »
        game.playerDiscardCard(charles,new UnoPlusTwoCard("plus2","vert"));
        //Charles finit son tour
        //Vérifier que Alice est le joueur courant
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Alice pose le « +2 Vert »
        game.playerDiscardCard(alice,new UnoPlusTwoCard("plus2","vert"));
        //Alice finit son tour
        //Vérifier que Bob est le joueur courant
        assertEquals(bob,game.getCurrentTurnPlayer());
        //Vérifier que Bob possède 4 cartes
        assertEquals(4,bob.getHand().size());
        //Bob encaisse l’attaque (donc pioche 4 cartes et finit son tour automatiquement) ? méthode encaissement ?
        //Vérifier que Bob possède 8 cartes
        assertEquals(8,bob.getHand().size());
        //Vérifier que Charles est le joueur courant
        assertEquals(charles,game.getCurrentTurnPlayer());
    }
}
