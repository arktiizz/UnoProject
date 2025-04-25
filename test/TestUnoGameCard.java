import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.api.IUnoCard;
import uno.api.IllegalMoveException;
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

            alice.addToHand(new UnoNumberCard(2, "Green"));
            alice.addToHand(new UnoNumberCard(6, "Yellow"));
            alice.addToHand(new UnoNumberCard(1, "Red"));

            bob.addToHand(new UnoNumberCard(2, "Blue"));
            bob.addToHand(new UnoNumberCard(4, "Yellow"));
            bob.addToHand(new UnoNumberCard(9, "Red"));


            charles.addToHand(new UnoNumberCard(9, "Blue"));
            charles.addToHand(new UnoNumberCard(7, "Blue"));
            charles.addToHand(new UnoNumberCard(0, "Blue"));

            game.startGame(alice);
            game.getCardManager().getDrawPile().clear();

            cardManager = game.getCardManager();
            cardManager.addCard(new UnoNumberCard(6, "Yellow"));
            cardManager.addCard(new UnoNumberCard(4, "Red"));
            cardManager.addCard(new UnoNumberCard(2, "Green"));
            cardManager.addCard(new UnoNumberCard(5, "Blue"));
            cardManager.addCard(new UnoNumberCard(0, "Green"));

            cardManager.discardCard(new UnoNumberCard(8, "Green")); // tas initial

        }


        @Test
        public void testLegalCoups() {
            //Vérifier que le joueur courant est bien Alice
            assertEquals(alice, game.getCurrentTurnPlayer());
            //Vérifier que Alice possède bien 3 cartes
            assertEquals(3, alice.getHand().size());
            //Alice joue le 2 Vert
            IUnoCard cardToPlay = new UnoNumberCard(2, "Green");
            game.playerDiscardCard(alice, cardToPlay);
            //Vérifier que Alice possède bien 2 cartes
            assertEquals(2, alice.getHand().size());
            //Verifier que les cartes d'Alice sont le 6 Jaune et 1 Rouge
            ArrayList<IUnoCard> Cards = alice.getHand();
            assertTrue(Cards.contains(new UnoNumberCard(6, "Yellow")));
            assertTrue(Cards.contains(new UnoNumberCard(1, "Red")));
            //Vérifier que le tas est bien le 2 Vert
            assertEquals(new UnoNumberCard(2, "Green"), game.getLastDiscardedCard());
            //Vériier que le nombre de cartes est 2
            assertEquals(2, cardManager.getDiscardPile().size());
            //Alice finit le tour => Vérifie que le joueur courant est Bob
            game.playerEndTurn(alice);
            assertEquals(bob, game.getCurrentTurnPlayer());
            //Vérifier que Bob possède 3 cartes
            assertEquals(3, bob.getHand().size());
            //Bob choisit le 2 Bleu
            IUnoCard bobCardToPlay = new UnoNumberCard(2, "Blue");
            //Bob pose le 2 Bleu
            game.playerDiscardCard(bob, bobCardToPlay);
            game.playerEndTurn(bob);
            //Vérifier que Bob possède bien 2 cartes
            assertEquals(2, bob.getHand().size());
            //Vérifier que les cartes de Bob sont le 4 Jaune et le 9 Rouge
            assertTrue(bob.getHand().contains(new UnoNumberCard(4, "Yellow")));
            assertTrue(bob.getHand().contains(new UnoNumberCard(9, "Red")));
            //Vérifier que la carte au sommet du tas est le 2 Bleu
            assertEquals(new UnoNumberCard(2, "Blue"), game.getLastDiscardedCard());
            //Vérifier que le nombre de cartes du tas est 3
            assertEquals(3, cardManager.getDiscardPile().size());
            //Vérifier que le joueur courant est Charles
            assertEquals(charles, game.getCurrentTurnPlayer());
        }
        @Test
        public void testIllegalCard(){
            assertEquals(alice, game.getCurrentTurnPlayer());
            IUnoCard _6_JAUNE = new UnoNumberCard(6, "Yellow");
            //Alice pose le 6 Jaune => Vérifier si on rentre dans le catch
            assertThrows(IllegalMoveException.class, () -> {game.playerDiscardCard(alice, _6_JAUNE);});
            //Vérifier donc qu'elle a toujours le même nombre de cartes
            assertEquals(3, alice.getHand().size());
            //Vérifier qu'elle possèdde toujours la carte
            ArrayList<IUnoCard> aliceHand = alice.getHand();
            assertTrue(aliceHand.contains(_6_JAUNE));
        }
        @Test
        public void testTwoConsecutiveCards(){
            //Alice pose le 2 Vert et finit son tour
            game.playerDiscardCard(alice,new UnoNumberCard(2, "Green") );
            game.playerEndTurn(alice);
            assertEquals(bob, game.getCurrentTurnPlayer());
            //Bob pose le 2 Bleu et finit son tour
            game.playerDiscardCard(bob,new UnoNumberCard(2, "Blue") );
            game.playerEndTurn(bob);
            assertEquals(charles, game.getCurrentTurnPlayer());
            //Charles pose le 7 Bleu
            game.playerDiscardCard(charles,new UnoNumberCard(7, "Blue") );
            game.playerEndTurn(charles);
            //Vérifier que Charles possède 2 cartes
            assertEquals(2, charles.getHand().size());
            //Charles pose le 7 Bleu (légal mais il a déjà joué)
            //Vérifier le catch approprié que Charles possède toujours 2 cartes dont le 2 bleu
            assertThrows(IllegalMoveException.class, () -> {game.playerDiscardCard(charles, new UnoNumberCard(9,"Blue"));});
            assertEquals(2, charles.getHand().size());
            assertTrue(charles.getHand().contains(new UnoNumberCard(9, "Blue")));

        }
        @Test
        public void testFinishTourWithoutDoingAnything(){
            //Alice finit son tour
            assertThrows(IllegalMoveException.class, () -> {game.playerEndTurn(alice);});
            //vérifier dans le catch que Alice possède toujours 3 cartes
            assertEquals(3, alice.getHand().size());

        }
        @Test
        public void testPlayAndDraw(){
            //Alice joue le 2 Vert (RAS)
            game.playerDiscardCard(alice,new UnoNumberCard(2, "Green"));
            game.playerEndTurn(alice);
            //Alice pioche
            //Vérifier catch et Alice possède 2 cartes
            assertThrows(IllegalMoveException.class, () -> {game.playerDrawCard(alice);});
            assertEquals(2, alice.getHand().size());
            //Vérifier carte de la pioche toujours la 0 Verte // LIFO pile
            assertEquals(new UnoNumberCard(0, "Green"), cardManager.drawCard());
        }
    }

