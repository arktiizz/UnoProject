import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.api.IllegalMoveException;
import uno.implementation.*;

import static org.junit.jupiter.api.Assertions.*;

public class TestUnoGameSayUno {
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


        bob.getPlayerHand().addToHand(new UnoNumberCard(2, "Blue"));
        bob.getPlayerHand().addToHand(new UnoNumberCard(4, "Yellow"));



        charles.getPlayerHand().addToHand(new UnoNumberCard(9, "Blue"));
        charles.getPlayerHand().addToHand(new UnoNumberCard(7, "Blue"));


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
        assertEquals(2,alice.getPlayerHand().getHand().size());
        //Alice pose le 2 Vert
        alice.discardCard(new UnoNumberCard(2,"Green"));
        //Alice dit Uno !
        alice.sayUno();
        //Alice finit son tour
        alice.endTurn();
        //Vérifier qu'Alice n'a plus qu'une seule carte
        assertEquals(1,alice.getPlayerHand().getHand().size());
        //Vérifier que la carte au sommet du tas est le 2 Vert
        assertEquals(new UnoNumberCard(2,"Green"),game.getLastDiscardedCard());
        //Vérifier que le joueur courant est Bob
        assertEquals(bob,game.getCurrentTurnPlayer());
    }
    @Test
    public void testForgetSayUno(){
        //Alice pose le 2 Vert
        alice.discardCard(new UnoNumberCard(2,"Green"));
        // NOUS ON PART DU PRINCIPE QU'ON PEUT DIRE UNO QUAND ON VEUT TANT QU'ELLE A ENCORE SA DERNIÈRE CARTE
        alice.endTurn();
        //Vérifier que la carte au sommet du tas est le 2 Vert
        assertEquals(new UnoNumberCard(2,"Green"),game.getLastDiscardedCard());
        //on fait jouer les autres joueurs pour que ce soit à nouveau à Alice de jouer
        bob.drawCard();
        bob.endTurn();
        charles.drawCard();
        charles.endTurn();
        //Alice joue => Exception car elle joue sa dernière carte sans avoir dit UNO !
        assertThrows(IllegalMoveException.class, () -> {alice.discardCard(new UnoNumberCard(6,"Yellow"));});
        //Vérifier que le joueur courant est donc bob
        assertEquals(bob,game.getCurrentTurnPlayer());
    }

    @Test
    public void testUnoButPassYourTurn(){
        //Vérifier Alice joueur courant
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Bob dit Uno! => lance catch:
        assertThrows(IllegalMoveException.class, () -> {bob.sayUno();});
        //Vérifier qu'Alice est toujours le joueur courant
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Vérifier que la carte au sommet du tas est le 8 Vert
        assertEquals(new UnoNumberCard(8,"Green"),game.getLastDiscardedCard());
    }
}
