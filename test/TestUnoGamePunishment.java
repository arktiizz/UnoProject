import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.api.UnoException;
import uno.implementation.UnoCardManager;
import uno.implementation.UnoGame;
import uno.implementation.UnoNumberCard;
import uno.implementation.UnoPlayer;

import static org.junit.jupiter.api.Assertions.*;

public class TestUnoGamePunishment {
    private  UnoGame game;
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
    public void testPunishmentHitIllegalPlayerCurrent() {
        //Vérifier que le joueur courant est bien Alice
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Alice pose le 6 Jaune (coup illégal)
        assertThrows(UnoException.class, () -> {game.playerDiscardCard(alice,new UnoNumberCard(6,"Jaune"));});
        //Vérifier dans le catch ://
        //Punir Alice (+2)
        //Vérifier que Bob est le joueur courant
        assertEquals(bob,game.getCurrentTurnPlayer());
        //Vérifier que Alice possède 5 cartes dont le 6 Jaune et le 4 Rouge
        assertEquals(5,alice.getHand().size());
        assertTrue(alice.getHand().contains(new UnoNumberCard(6,"Jaune")));
        assertTrue(alice.getHand().contains(new UnoNumberCard(4,"Rouge")));
        //Vérifier que la prochaine carte de la pioche est le 2 Vert
        assertEquals(new UnoNumberCard(2,"Vert"),cardManager.drawCard());
    }

    @Test
    public void testActionButPassYourTurn(){
        //Vérifier que le joueur courant est bien Alice
        assertEquals(alice,game.getCurrentTurnPlayer());
        //Bob pioche mais ce n'est pas son tour, dans le catch :
        assertThrows(UnoException.class, () -> {bob.addToHand(cardManager.drawCard());});
        //Punir bob
        //Vérifier charles ? joueur courant
        assertEquals(charles,game.getCurrentTurnPlayer());
        //Vérifier Bob possède 5 cartes dont 6 Jaune et 4 Rouge
        assertEquals(5,bob.getHand().size());
        //Vérifier que la prochaine carte de la pioche est le 2 Vert
        assertEquals(new UnoNumberCard(2,"Vert"),cardManager.drawCard());
    }

}
