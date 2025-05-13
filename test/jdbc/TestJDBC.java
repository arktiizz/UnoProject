package jdbc;
import jdbc.DaoUno;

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
            DaoUno.insertPlayer("Aurelien");
            DaoUno.insertPlayer("Victor");

        DaoUno.insertGame(Date.valueOf(date)); //créer une partie
        DaoUno.insertGame(Date.valueOf(date)); //créer une deuxième partie
        DaoUno.insertPlayerInGame(1,1); //connecter le joueur à la partie 1 pour initialiser son score à 0
        DaoUno.insertPlayerInGame(2,1); //connecter le joueur à la partie 2
        DaoUno.insertPlayerInGame(2,2); //connecter un autre joueur à la partie 2
        assertEquals(1,DaoUno.getNumberPlayersInGame(1));
        assertEquals(2,DaoUno.getNumberPlayersInGame(2));
        DaoUno.deletePlayer("Victor");
        assertEquals(1,DaoUno.getNumberPlayersInGame(2));
        DaoUno.updateScoreOfPlayer(1,1,12);
        assertEquals(12,DaoUno.scoreOfPlayerInSpecificGame(1,1));


    }
}
