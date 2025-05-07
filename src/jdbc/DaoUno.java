package jdbc;
import uno.*;

import java.sql.*;

public class DaoUno {
    private static Connection connection = null;

    /*
    ---------- List of required SQL requests for the project -------------
     */
    private final static String sqlNbPlayers = "SELECT COUNT(*) AS nb_players FROM score WHERE id_game = ?"; //count the number of player
    private final static String sqlSearchName = "SELECT name FROM player WHERE name = ?"; //search a name in the database
    private final static String sqlInsertPlayer = "INSERT INTO Player (name) VALUES (?)"; //insert a player in the database
    private final static String sqlScoreOfPlayerInGame = "SELECT score FROM score WHERE id_game = ? and id_player=?"; //score of a game with id
    private final static String sqlDeletePlayer = "DELETE FROM Player WHERE name=?"; //delete a player in the database
    private final static String sqlChangeScore = "UPDATE score SET score=? WHERE id_game=? and name=?"; //change a score of a player in a game
    private final static String sqlInsertGame="INSERT INTO Game(id_game,date) VALUES (?,?)";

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
    public static int getNumberPlayersInGame(int id) throws SQLException {

        try (PreparedStatement request = connection.prepareStatement(sqlNbPlayers)) {
            request.setInt(1, id);
            try (ResultSet result = request.executeQuery()) {
                if (result.next()) {
                    return result.getInt(1);
                } else {
                    return 0; // no result
                }
            }

        }
        catch (SQLException e) {
            throw new RuntimeException(e);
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
        catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    //insert a player in the database if the pseudo is not already in the db
    public static void insertPlayer(String pseudo) throws SQLException {
        if(!playerExists(pseudo)) {
            try (PreparedStatement request = connection.prepareStatement(sqlInsertPlayer)) {
                request.setString(1, pseudo);
                request.executeUpdate();
            }
            catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }
    //update the score of a player in the game
    public static void updateScoreOfPlayer(String pseudo,int id,int score) throws SQLException {
        try (PreparedStatement request = connection.prepareStatement(sqlChangeScore)) {
            request.setInt(1, score);
            request.setInt(2, id);
            request.setString(3, pseudo);
            request.executeUpdate();
        }
        catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    //delete a player
    public static void deletePlayer(String pseudo) throws SQLException {
        try (PreparedStatement request = connection.prepareStatement(sqlDeletePlayer)) {
            request.setString(1, pseudo);
            request.executeUpdate();
        }
        catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    //return the score of a player in a specific game
    public static int scoreOfPlayerInSpecificGame(int id_game,int id_player) throws SQLException {
        try (PreparedStatement request = connection.prepareStatement(sqlScoreOfPlayerInGame)) {
            request.setInt(1, id_game);
            request.setInt(2, id_player);
            try (ResultSet result = request.executeQuery()) {
                if (result.next()) {
                    return result.getInt(1);
                }
            }

        }
        catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return 0;
    }
    //insertGame
    public static void insertGame(Date date) throws SQLException {
        try (PreparedStatement request = connection.prepareStatement(sqlInsertGame)) {
            request.setDate(1, date);
            request.executeUpdate();
        }
        catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}