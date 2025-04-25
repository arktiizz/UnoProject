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

        alice.addToHand(new UnoNumberCard(2, "Green"));
        alice.addToHand(new UnoNumberCard(6, "Yellow"));


        bob.addToHand(new UnoNumberCard(2, "Blue"));
        bob.addToHand(new UnoNumberCard(4, "Yellow"));



        charles.addToHand(new UnoNumberCard(9, "Blue"));
        charles.addToHand(new UnoNumberCard(7, "Blue"));


        game.startGame(alice);
        game.getCardManager().getDrawPile().clear();

        cardManager = game.getCardManager();
        cardManager.addCard(new UnoNumberCard(6, "Yellow"));
        cardManager.addCard(new UnoNumberCard(2, "Green"));
        cardManager.addCard(new UnoNumberCard(5, "Red"));
        cardManager.addCard(new UnoNumberCard(0, "Green"));
        cardManager.addCard(new UnoNumberCard(3, "Blue"));

        cardManager.discardCard(new UnoNumberCard(8, "Green")); // tas initial

    }

    @Test
    public void testUnoAtTheRightTime(){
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
    public void testForgetSayUno(){
        //Alice pose le 2 Vert
        //Alice finit son tour => Catch
        //Punir alice
        //Vérifier que Alice a 4 cartes
        //Vérifier que la carte au sommet du tas est le 8 Vert
        //Vérifier que le joueur courant est Bob
    }

    @Test
    public void testUnoButPassYourTurn(){
        //Vérifier Alice joueur courant
        //Bob dit Uno! => lance catch:
        //Punir Bob
        //Vérifier que Bob a maintenant 4 cartes
        //Vérifier qu'Alice est toujours le joueur courant
        //Vérifier que la carte au sommet du tas est le 8 Vert
    }
}
