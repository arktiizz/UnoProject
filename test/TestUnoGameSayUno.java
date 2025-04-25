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
        game.playerDiscardCard(alice,new UnoNumberCard(2,"Green"));
        //Alice dit Uno !
        game.playerSayUno(alice);
        //Alice finit son tour
        game.playerEndTurn(alice);
        //Vérifier qu'Alice n'a plus qu'une seule carte
        assertEquals(1,alice.getHand().size());
        //Vérifier que la carte au sommet du tas est le 2 Vert
        assertEquals(new UnoNumberCard(2,"Green"),game.getLastDiscardedCard());
        //Vérifier que le joueur courant est Bob
        assertEquals(bob,game.getCurrentTurnPlayer());
    }
    @Test
    public void testForgetSayUno(){
        //Alice pose le 2 Vert
        game.playerDiscardCard(alice,new UnoNumberCard(2,"Green"));
        // NOUS ON PART DU PRINCIPE QU'ON PEUT DIRE UNO QUAND ON VEUT TANT QU'ELLE A ENCORE SA DERNIÈRE CARTE
        game.playerEndTurn(alice);
        //Vérifier que la carte au sommet du tas est le 2 Vert
        assertEquals(new UnoNumberCard(2,"Green"),game.getLastDiscardedCard());
        //on fait jouer les autres joueurs pour que ce soit à nouveau à Alice de jouer
        game.playerDrawCard(bob);
        game.playerEndTurn(bob);
        game.playerDrawCard(charles);
        game.playerEndTurn(charles);
        //Alice joue => Exception car elle joue sa dernière carte sans avoir dit UNO !
        assertThrows(IllegalMoveException.class, () -> {game.playerDiscardCard(alice, new UnoNumberCard(6,"Yellow"));});
        //Vérifier que le joueur courant est quand même Alice
        assertEquals(alice,game.getCurrentTurnPlayer());
    }

    @Test
    public void testUnoButPassYourTurn(){
        //Vérifier Alice joueur courant
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Bob dit Uno! => lance catch:
        assertThrows(IllegalMoveException.class, () -> {game.playerSayUno(bob);});
        //Vérifier qu'Alice est toujours le joueur courant
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Vérifier que la carte au sommet du tas est le 8 Vert
        assertEquals(new UnoNumberCard(8,"Green"),game.getLastDiscardedCard());
    }
}
