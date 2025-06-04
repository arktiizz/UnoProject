package database;

import java.sql.*;

public class DaoUno
{
    private static Connection connection = null;

    /*
    ---------- Liste des requêtes SQL nécessaires pour le projet -------------
     */
    private final static String sqlSearchName = "SELECT name FROM Player WHERE name = ?"; // Recherche un nom dans la base de données
    private final static String sqlInsertPlayer = "INSERT INTO Player (name) VALUES (?)"; // Insère un joueur dans la base de données
    private final static String sqlChangeScore = "UPDATE Score SET score = ? WHERE id_game = ? AND id_player = ?"; // Met à jour le score d'un joueur dans un jeu
    private final static String sqlInsertGame = "INSERT INTO Game (date_game) VALUES (?)"; // Insère un jeu dans la base de données
    private final static String sqlInsertPlayerInGame= "INSERT INTO Score (id_game, id_player, score) VALUES (?, ?, 0)"; // Initialiser pour le joueur sa partie
    private final static String sqlGetLastIdGame="SELECT MAX(id_game) AS last_id FROM Game";
    private final static String sqlGetIdOfPlayer = "SELECT id_player FROM Player WHERE name = ?";

    public static void connect()
    {
        try
        {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection("jdbc:mysql://localhost:8889/UnoProject?currentSchema=UnoProject", "uno_user", "uno_pass");
        }
        catch (ClassNotFoundException e)
        {
            throw new RuntimeException("Pilote de base de données introuvable", e);
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Connexion à la base de données échouée", e);
        }
    }

    public static boolean playerExists(String name) throws SQLException
    {
        try (PreparedStatement request = connection.prepareStatement(sqlSearchName))
        {
            request.setString(1, name);
            try (ResultSet result = request.executeQuery())
            {
                return result.next(); // Vrai si au moins une ligne est trouvée
            }
        }
    }

    public static void insertPlayer(String name) throws SQLException
    {
        if (!playerExists(name))
        {
            try (PreparedStatement request = connection.prepareStatement(sqlInsertPlayer))
            {
                request.setString(1, name);
                request.executeUpdate();
            }
        }
    }

    // Met à jour le score d'un joueur dans un jeu
    public static void updateScoreOfPlayer(int idGame, int idPlayer, int score) throws SQLException
    {
        try (PreparedStatement request = connection.prepareStatement(sqlChangeScore)) {
            request.setInt(1, score);
            request.setInt(2, idGame);
            request.setInt(3, idPlayer);
            request.executeUpdate();
        }
    }

    public static void insertGame(Date date) throws SQLException
    {
        try (PreparedStatement request = connection.prepareStatement(sqlInsertGame))
        {
            request.setDate(1, date);
            request.executeUpdate();
        }
        catch (SQLException e)
        {
            System.err.println("Erreur SQL dans insertGame : " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }


    public static void insertPlayerInGame(int idGame, int idPlayer)
    {
        try (PreparedStatement request = connection.prepareStatement(sqlInsertPlayerInGame))
        {
            request.setInt(1, idGame);
            request.setInt(2, idPlayer);
            request.executeUpdate();
        }
        catch (SQLException e)
        {
            System.out.println("Erreur dans l'insert player : " + e.getMessage());
        }
    }
    public static int getLastGameId()
    {
        try (PreparedStatement request = connection.prepareStatement(sqlGetLastIdGame); ResultSet result = request.executeQuery())
        {
            if (result.next())
            {
                return result.getInt("last_id");
            }
        }
        catch (SQLException e)
        {
            System.out.println("Aucun jeu trouvé dans la base de données.");
        }

        return 0;
    }

    public static int getPlayerIdByName(String name) throws SQLException
    {
        try (PreparedStatement request = connection.prepareStatement(sqlGetIdOfPlayer))
        {
            request.setString(1, name);
            try (ResultSet result = request.executeQuery())
            {
                if (result.next())
                    return result.getInt("id_player");
            }
        }
        throw new SQLException("Aucun joueur trouvé avec le nom : " + name);
    }
    
}