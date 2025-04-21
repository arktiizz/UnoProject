import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.api.IUnoCard;
import uno.api.UnoException;
import uno.implementation.*;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class TestUnoGameCard {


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
        public void testCoupsLegaux() {
            //Vérifier que le joueur courant est bien Alice
            assertEquals(alice, game.getCurrentTurnPlayer());
            //Vérifier que Alice possède bien 3 cartes
            assertEquals(3, alice.getHand().size());
            //Alice joue le 2 Vert
            IUnoCard cardToPlay = new UnoNumberCard(2, "Vert");
            assertTrue(game.playerDiscardCard(alice, cardToPlay));
            //Vérifier que Alice possède bien 2 cartes
            assertEquals(2, alice.getHand().size());
            //Verifier que les cartes d'Alice sont le 6 Jaune et 1 Rouge
            ArrayList<IUnoCard> Cards = alice.getHand();
            assertTrue(Cards.contains(new UnoNumberCard(6, "Jaune")));
            assertTrue(Cards.contains(new UnoNumberCard(1, "Rouge")));
            //Vérifier que le tas est bien le 2 Vert
            UnoCardManager cardManager = new UnoCardManager();
            assertEquals(new UnoNumberCard(2, "Vert"), cardManager.getLastDiscaredCard());
            //Vériier que le nombre de cartes est 2
            assertEquals(2, cardManager.getDiscardPile().size());
            //Alice finit le tour => Vérifie que le joueur courant est Bob
            assertEquals(bob, game.getCurrentTurnPlayer());
            //Vérifier que Bob possède 3 cartes
            assertEquals(3, bob.getHand().size());
            //Bob choisit le 2 Bleu
            IUnoCard bobCardToPlay = new UnoNumberCard(2, "Bleu");
            //Bob pose le 2 Bleu
            assertTrue(game.playerDiscardCard(bob, bobCardToPlay));
            //Vérifier que Bob possède bien 2 cartes
            assertEquals(2, bob.getHand().size());
            //Vérifier que les cartes de Bob sont le 4 Jaune et le 9 Rouge
            assertTrue(bob.getHand().contains(new UnoNumberCard(4, "Jaune")));
            assertTrue(bob.getHand().contains(new UnoNumberCard(9, "Rouge")));
            //Vérifier que la carte au sommet du tas est le 2 Bleu
            assertEquals(new UnoNumberCard(2, "Bleu"), cardManager.getLastDiscaredCard());
            //Vérifier que le nombre de cartes du tas est 3
            assertEquals(3, cardManager.getDiscardPile().size());
            //Vérifier que le joueur courant est Charles
            assertEquals(charles, game.getCurrentTurnPlayer());
        }
        @Test
        public void testCarteIllegal(){
            assertEquals(alice, game.getCurrentTurnPlayer());
            IUnoCard _6_JAUNE = new UnoNumberCard(6, "Jaune");
            //Alice pose le 6 Jaune => Vérifier si on rentre dans le catch
            assertThrows(UnoException.class, () -> {game.playerDiscardCard(alice, _6_JAUNE);});
            //Vérifier donc qu'elle a toujours le même nombre de cartes
            assertEquals(3, alice.getHand().size());
            //Vérifier qu'elle possèdde toujours la carte
            ArrayList<IUnoCard> aliceHand = alice.getHand();
            assertTrue(aliceHand.contains(_6_JAUNE));
        }
        @Test
        public void testDeuxCartesSuite(){
            //Alice pose le 2 Vert et finit son tour
            assertTrue(game.playerDiscardCard(alice,new UnoNumberCard(2, "Vert") ));
            assertEquals(bob, game.getCurrentTurnPlayer());
            //Bob pose le 3 Bleu et finit son tour
            assertTrue(game.playerDiscardCard(bob,new UnoNumberCard(3, "Bleu") ));
            assertEquals(charles, game.getCurrentTurnPlayer());
            //Charles pose le 6 Bleu
            assertTrue(game.playerDiscardCard(charles,new UnoNumberCard(6, "Bleu") ));
            //Vérifier que Charles possède 2 cartes
            assertEquals(2, charles.getHand().size());
            //Charles pose le 7 Bleu (légal mais il a déjà joué)
            //Vérifier le catch approprié que Charles possède toujours 2 cartes dont le 2 bleu
            assertThrows(UnoException.class, () -> {game.playerDiscardCard(charles, new UnoNumberCard(7,"Bleu"));});
            assertEquals(2, charles.getHand().size());
            assertTrue(charles.getHand().contains(new UnoNumberCard(2, "Bleu")));

        }
        @Test
        public void testFinitTourSansRienFaire(){
            //Alice finit son tour
            //vérifier dans le catch que Alice possède toujours 3 cartes

        }
        @Test
        public void testJoueEtPioche(){
            //Alice joue le 2 Vert (RAS)
            assertTrue(game.playerDiscardCard(alice,new UnoNumberCard(2, "Vert")));
            //Alice pioche
            //Vérifier catch et Alice possède 2 cartes
            assertThrows(UnoException.class, () -> {alice.addToHand(cardManager.drawCard());});
            assertEquals(2, alice.getHand().size());
            //Vérifier carte de la pioche toujours le 6 Jaune
            assertEquals(new UnoNumberCard(6, "Jaune"), cardManager.drawCard());
        }
    }

