package database;

import java.sql.*;

public class DaoUno {
    private static Connection connection = null;

    /*
    ---------- Liste des requêtes SQL nécessaires pour le projet -------------
     */
    private final static String sqlNbPlayers = "SELECT COUNT(*) as nb_players FROM score WHERE id_game = ?"; // Compte le nombre de joueurs
    private final static String sqlSearchName = "SELECT name FROM player WHERE name = ?"; // Recherche un nom dans la base de données
    private final static String sqlInsertPlayer = "INSERT INTO player (name) VALUES (?)"; // Insère un joueur dans la base de données
    private final static String sqlScoreOfPlayerInGame = "SELECT score FROM score WHERE id_game = ? AND id_player = ?"; // Récupère le score d'un joueur dans un jeu
    private final static String sqlDeletePlayer = "DELETE FROM player WHERE name = ?"; // Supprime un joueur de la base de données
    private final static String sqlChangeScore = "UPDATE score SET score = ? WHERE id_game = ? AND id_player = ?"; // Met à jour le score d'un joueur dans un jeu
    private final static String sqlInsertGame = "INSERT INTO game (date_game) VALUES (?)"; // Insère un jeu dans la base de données
    private final static String sqlInsertPlayerInGame= "INSERT INTO score (id_game, id_player, score) VALUES (?, ?, 0)"; // Initialiser pour le joueur sa partie
    private final static String sqlGetLastIdGame="SELECT MAX(id_game) AS last_id FROM game";
    private final static String sqlGetIdOfPlayer = "SELECT id_player FROM player WHERE name = ?";
    // Connecte le projet à la base de données
    public static void connect() {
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

    // Retourne le nombre de joueurs dans un jeu
    public static int getNumberPlayersInGame(int idGame) throws SQLException
    {
        try (PreparedStatement request = connection.prepareStatement(sqlNbPlayers))
        {
            request.setInt(1, idGame);

            try (ResultSet result = request.executeQuery())
            {
                if (result.next())
                    return result.getInt("nb_players");
                else
                    return 0; // Aucun résultat
            }
        }
    }

    // Retourne vrai si un joueur avec le nom donné existe dans la base de données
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

    // Insère un joueur dans la base de données si le nom n'est pas déjà présent
    public static void insertPlayer(String name) throws SQLException {
        if (!playerExists(name)) {
            try (PreparedStatement request = connection.prepareStatement(sqlInsertPlayer)) {
                request.setString(1, name);
                request.executeUpdate();
            }
        }
    }

    // Met à jour le score d'un joueur dans un jeu
    public static void updateScoreOfPlayer(int idGame, int idPlayer, int score) throws SQLException {
        try (PreparedStatement request = connection.prepareStatement(sqlChangeScore)) {
            request.setInt(1, score);
            request.setInt(2, idGame);
            request.setInt(3, idPlayer);
            request.executeUpdate();
        }
    }

    // Supprime un joueur de la base de données
    public static void deletePlayer(String name) throws SQLException {
        try (PreparedStatement request = connection.prepareStatement(sqlDeletePlayer)) {
            request.setString(1, name);
            request.executeUpdate();
        }
    }

    // Retourne le score d'un joueur dans un jeu spécifique
    public static int scoreOfPlayerInSpecificGame(int idGame, int idPlayer) throws SQLException {
        try (PreparedStatement request = connection.prepareStatement(sqlScoreOfPlayerInGame)) {
            request.setInt(1, idGame);
            request.setInt(2, idPlayer);
            try (ResultSet result = request.executeQuery()) {
                if (result.next()) {
                    return result.getInt("score");
                }
            }
        }
        return 0; // Score par défaut si aucun résultat trouvé
    }

    // Insère un nouveau jeu dans la base de données
    public static void insertGame(Date date) throws SQLException {
        try (PreparedStatement request = connection.prepareStatement(sqlInsertGame)) {
            request.setDate(1, date);
            request.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException("problème");
        }
    }

    public static void insertPlayerInGame(int idGame, int idPlayer)
    {
        try (PreparedStatement request = connection.prepareStatement(sqlInsertPlayerInGame))
        {
            request.setInt(1, idGame);
            request.setInt(2, idPlayer);
            request.executeUpdate();
        } catch (SQLException e) {}
    }

    //add for reset the auto-increment
    public static void resetTable() throws SQLException {
        try (
                PreparedStatement ps1 = connection.prepareStatement("DELETE FROM Player;");
                PreparedStatement ps2 = connection.prepareStatement("DELETE FROM Game;");
                PreparedStatement ps3 = connection.prepareStatement("ALTER TABLE Player AUTO_INCREMENT = 1;");
                PreparedStatement ps4 = connection.prepareStatement("ALTER TABLE Game AUTO_INCREMENT = 1;")
        )
        {
            ps1.executeUpdate();
            ps2.executeUpdate();
            ps3.executeUpdate();
            ps4.executeUpdate();
        } catch (SQLException e)
        {
            throw new SQLException("Problème de reset table", e);
        }
    }

    public static int getLastGameId() throws SQLException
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
            throw new SQLException("Aucun jeu trouvé dans la base de données.");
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