import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.implementation.UnoCardManager;
import uno.implementation.UnoGame;
import uno.implementation.UnoNumberCard;
import uno.implementation.UnoPlayer;

public class TestUnoGamePunition {
    private  UnoGame game;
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
    public void punitionCoupIllegalJoueurCourant() {
        //Vérifier que le joueur courant est bien Alice
        //Alice pose le 6 Jaune (coup illégal)
        //Vérifier dans le catch ://
        //Punir Alice (+2)
        //Vérifier que Bob est le joueur courant
        //Vérifier que Alice possède 5 cartes dont le 6 Jaune et le 4 Rouge
        //Vérifier que la prochaine carte de la pioche est le 2 Vert
    }

    @Test
    public void actionMaisPasSonTour(){
        //Vérifier que le joueur courant est bien Alice
        //Bob pioche mais ce n'est pas son tour, dans le catch :
        //Punir bob
        //Vérifier Alice joueur courant
        //Vérifier Bob possède 5 cartes dont 6 Jaune et 4 Rouge
        //Vérifier que la prochaine carte de la pioche est le 2 Vert
    }

}
