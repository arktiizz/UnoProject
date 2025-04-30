package jdbc;
import uno.*;

import java.sql.*;

public class DaoUno {
    private static Connection connection = null;

    /*
    ---------- LISTE DES REQUETES SQL NECESSAIRES AU PROJET -------------
     */
    private final static String sqlNbPlayers = "SELECT COUNT(*) AS nb_players FROM score WHERE id_game = ?"; //count the number of player
    private final static String sqlSearchName = "SELECT name FROM player WHERE name = ?"; //search a name in the database
    private final static String sqlInsert = "INSERT INTO Player (name) VALUES (?)"; //insert a player in the database
    private final static String sqlScoreOfGame = "SELECT score FROM score WHERE id_game = ?"; //score of a game with id
    private final static String sqlDeletePlayer = "DELETE FROM Player WHERE name=?"; //delete a player in the database

    //connect the project to the database
    public static void connect() {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection("jdbc:mysql://localhost:8889/UnoProject", "uno_user", "uno_pass");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    //return the number of players in a game
    public static int getNumberPlayersinGame(int id) throws SQLException {

        try (
                PreparedStatement request = connection.prepareStatement(sqlNbPlayers)) {
            request.setInt(1, id);
            try (ResultSet result = request.executeQuery()) {
                if (result.next()) {
                    return result.getInt(1);
                } else {
                    return 0; // no result
                }
            }

        }
    }
    // Returns true if a player with the given name exists in the database
    public static boolean playerExists(String pseudo) throws SQLException {

        try (PreparedStatement request = connection.prepareStatement(sqlSearchName)) {
            request.setString(1, pseudo);
            try (ResultSet result = request.executeQuery()) {
                return result.next(); // true si au moins une ligne trouvée
            }
        }
    }

}