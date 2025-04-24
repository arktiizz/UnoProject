import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.implementation.UnoCardManager;
import uno.implementation.UnoGame;
import uno.implementation.UnoNumberCard;
import uno.implementation.UnoPlayer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestUnoGameUno {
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

        alice.addToHand(new UnoNumberCard(2, "Vert"));
        alice.addToHand(new UnoNumberCard(6, "Jaune"));
        alice.addToHand(new UnoNumberCard(1, "Rouge"));

        bob.addToHand(new UnoNumberCard(2, "Bleu"));
        bob.addToHand(new UnoNumberCard(4, "Jaune"));
        bob.addToHand(new UnoNumberCard(9, "Rouge"));

        charles.addToHand(new UnoNumberCard(9, "Bleu"));
        charles.addToHand(new UnoNumberCard(7, "Bleu"));
        charles.addToHand(new UnoNumberCard(0, "Bleu"));


        UnoCardManager cardManager = new UnoCardManager();
        cardManager.discardCard(new UnoNumberCard(8, "Vert"));
    }

    @Test
    public void unoBonMoment(){
        //Vérifier qu'Alice a birn 2 cartes
        assertEquals(2,alice.getHand().size());
        //Alice pose le 2 Vert
        game.playerDiscardCard(alice,new UnoNumberCard(2,"Vert"));
        //Alice dit Uno !
        //Alice finit son tour
        //Vérifier qu'Alice n'a plus qu'une seule carte
        //Vérifier que la carte au sommet du tas est le 2 Vert
        //Vérifier que le joueur courant est Bob
    }
    @Test
    public void oubliUno(){
        //Alice pose le 2 Vert
        //Alice finit son tour => Catch
        //Punir alice
        //Vérifier que Alice a 4 cartes
        //Vérifier que la carte au sommet du tas est le 8 Vert
        //Vérifier que le joueur courant est Bob
    }

    @Test
    public void unoMaisPasSonTour(){
        //Vérifier Alice joueur courant
        //Bob dit Uno! => lance catch:
        //Punir Bob
        //Vérifier que Bob a maintenant 4 cartes
        //Vérifier qu'Alice est toujours le joueur courant
        //Vérifier que la carte au sommet du tas est le 8 Vert
    }
}
