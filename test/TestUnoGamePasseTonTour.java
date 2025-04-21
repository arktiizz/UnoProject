import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.implementation.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestUnoGamePasseTonTour {
    private UnoGame game;
    private UnoPlayer alice;
    private UnoPlayer bob;
    private UnoPlayer charles;

    @BeforeEach
    public void init() {
        game = new UnoGame();

        alice = new UnoPlayer();
        bob = new UnoPlayer();
        charles = new UnoPlayer();

        game.addPlayer(alice);
        game.addPlayer(bob);
        game.addPlayer(charles);

        //alice.addToHand(new UnoCardBase("Passe","Rouge"));
        alice.addToHand(new UnoNumberCard(6, "Jaune"));
        alice.addToHand(new UnoNumberCard(1, "Rouge"));

        bob.addToHand(new UnoNumberCard(2, "Bleu"));
        bob.addToHand(new UnoNumberCard(4, "Jaune"));
        bob.addToHand(new UnoNumberCard(9, "Rouge"));

        charles.addToHand(new UnoNumberCard(9, "Bleu"));
        charles.addToHand(new UnoNumberCard(7, "Bleu"));
        charles.addToHand(new UnoNumberCard(0, "Bleu"));


        UnoCardManager cardManager = new UnoCardManager();
        //le tas
        cardManager.discardCard(new UnoNumberCard(8, "Vert"));
        //la pioche
        cardManager.addCard(new UnoNumberCard(6, "Jaune"));
        cardManager.addCard(new UnoNumberCard(4, "Rouge"));
        cardManager.addCard(new UnoNumberCard(2, "Vert"));
        cardManager.addCard(new UnoNumberCard(5, "Bleu"));
        cardManager.addCard(new UnoNumberCard(0, "Vert"));
    }
    @Test
    public void coupsLegauxAvecPTT(){
        //Vérifier que Alice est bien le joueur courant
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Alice pose le « Passe ton tout rouge »

        //Alice finit son tour
        //Vérifier que Charles est le joueur courant
        //Vérifier que la carte du tas est bien le « Passe ton tour rouge »
        //Charles pose le « Passe ton tour vert »
        //Charles finit son tour
        //Vérifier que Bob est le joueur courant
        //Vérifier que la carte du tas est bien le « Passe ton tour vert »
        //Bob pose le 6 Vert
        //Bob finit son tour
        //Vérifier que Charles est le joueur courant
        //Vérifier que la carte du tas est bien le 6 Vert
    }

    @Test
    public void illegalPTTSurCarteSimple(){
        //Vérifier que Alice est bien le joueur courant
        //Alice pose le 9 bleu
        //Alice finit son tour
        //Bob pose le 7 Bleu
        //Bob finit son tour
        //Vérifier que Charles est le joueur courant
        //Vérifier que Charles possède bien 3 cartes
        //Charles pose le « Passe ton tour vert »
        //Charles finit son tour
        //Vérifier dans l’exception appropriée que Charles a toujours 3 cartes
    }
}
