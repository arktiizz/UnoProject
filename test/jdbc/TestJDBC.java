package jdbc;
import database.DaoUno;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.api.IllegalMoveException;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class TestJDBC {
        LocalDate date= LocalDate.now();

    @Test
    public void testJDBC() throws SQLException {
            DaoUno.connect();
            //utilisé pour remettre l'auto incrémentation à zéro afin d'avoir les bonnes comparaisons dans les tests suivants
            DaoUno.resetTable();
            //insertion des joueurs dans la base
            DaoUno.insertPlayer("Aurelien");
            DaoUno.insertPlayer("Victor");
        //créer une partie
        DaoUno.insertGame(Date.valueOf(date));
        //créer une partie
        DaoUno.insertGame(Date.valueOf(date));
        //connecter le joueur à la partie 1 pour initialiser son score à 0
        DaoUno.insertPlayerInGame(1,1);
        //connecter le joueur à la partie 2
        DaoUno.insertPlayerInGame(2,1);
        //connecter un autre joueur à la partie 2
        DaoUno.insertPlayerInGame(2,2);
        //Vérifier qu'il y a bien 1 joueur dans la partie 1
        assertEquals(1,DaoUno.getNumberPlayersInGame(1));
        //Vérifier qu'il y a bien 2 joueurs dans la partie 2
        assertEquals(2,DaoUno.getNumberPlayersInGame(2));
        //Suppression du Joueur Victor
        DaoUno.deletePlayer("Victor");
        //Vérifier qu'il y a une personne de moins dans la partie => Si on supprime un joueur, on le supprime de partout
        assertEquals(1,DaoUno.getNumberPlayersInGame(2));
        //Changer le score du joueur 1 dans la partie 1 à 12
        DaoUno.updateScoreOfPlayer(1,1,12);
        //Vérifier que le changement a été effectif
        assertEquals(12,DaoUno.scoreOfPlayerInSpecificGame(1,1));
        //Remise à 0 des valeurs dans les tables afin de ne pas mettre de fausses parties vides dans le jeu
        DaoUno.resetTable();

    }
}
