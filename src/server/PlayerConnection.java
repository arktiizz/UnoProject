package server;

import server.connection.ThreadConnection;

import java.net.Socket;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

public class PlayerConnection {
    private final ThreadConnection threadConnexion;
    // Voir à la fin de la classe pour la manière de gérer le protocole


    private String nickname;
    private final Server server;
    private final Socket socket;

    /**
     * A ce stade, on a pas encore échangé avec l'utilisateur. Donc on a
     * pas encore son pseudo
     */
    public PlayerConnection(Socket socket, Server server) {
        // On ne fait pas de contrôle. C'est le serveur qui appelle ce constructeur et on fait l'hypothèse
        // qu'il n'est pas buggé...
        this.socket = socket;
        this.server = server;

        threadConnexion = new ThreadConnection(this, socket);
        threadConnexion.start();
    }

    // ************* quelques méthodes standard d'une classe Java **********************

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Server getServer() {
        return server;
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        PlayerConnection that = (PlayerConnection) o;
        return Objects.equals(nickname, that.nickname);
    }

    @Override
    public String toString()
    {
        return "ConnexionUtilisateur{" +
                "pseudo='" + nickname + '\'' +
                '}';
    }

    public void processRequest(String request)
    {
        if (request == null) {
            try
            {
                server.disconnectPlayer(this);
            }
            catch (ServerException e)
            {
                // De toute façon, c'est mort et on ignore
            }

            return;
        }

        if (!checkProtocol(request))
        {
            threadConnexion.send("@ERROR Demande ignoré, non respect du protocole. \n {" + request + "}");
            return;
        }

        // On récupère le premier mot pour savoir comment traiter le request
        String requestType = request.split(" ")[0];
        switch (requestType)
        {
            case "@CONNECT" -> processConnection(request);
            case "@DISCONNECT" -> processDeconnection();
            case "@START_GAME" -> server.startGame(getNickname());
            case "@PLAY_CARD" -> processPlayCard(request);
            case "@DRAW" -> server.playerDrawCard(getNickname());
            case "@UNO" -> server.playerSayUno(getNickname());
            case "@END_TURN" -> server.endPlayerTurn(getNickname());
            default -> System.err.println("Unknown request : "+ requestType);
        }
    }


    /**
     * Après avoir accepté la connexion, le serveur attend se message pour pouvoir initialiser le pseudo. Si un
     * autre utilisateur
     * @param message Par exemple "@CONNEXION Alice"
     */
    private void processConnection(String message)
    {
        String[] mots = message.split(" ");

        try
        {
            setNickname(mots[1]);

            server.connectPlayer(this);
        }
        catch (ServerException e)
        {
            sendError("@ERROR nom d'utilisateur deja utilisé");
            setNickname("");
        }
    }

    /**
     * L'émetteur signale qu'il se déconnecte. Donc le serveur doit le supprimé de sa liste, sa socket est close, et son
     * thread doit être arrêté.
     */
    private void processDeconnection()
    {
        try
        {
            server.disconnectPlayer(this);
            socket.close();
            threadConnexion.fin();
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    /**
     * Le tableau de String 'protocole' définit précédemment contient tous les message susceptible d'être reçu d'un
     * utilisateur distant. On vérifie que le message correspond bienà l'un d'entre eux
     * @param message Le message dont on veut vérifier la conformité
     * @return true si ce message est conforme, false sinon
     */
    public boolean checkProtocol(String message)
    {
        for (String regex : Protocol.entries)
        {
            if (checkProtocolRegex(message, regex))
                return true;
        }
        return false;
    }

    /**
     * Chaque phrase du protocol est définie par une expression régulière.
     * @param request Le message à vérifier
     * @param regex La phrase du protocole  à laquelle on compare le message
     * @return true si ça matche, false sinon
     */
    public boolean checkProtocolRegex(String request, String regex)
    {
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        return pattern.matcher(request).matches();
    }

    private void processPlayCard(String message)
    {
        String[] mots = message.split(" ");

        getServer().playerDiscardCard(getNickname(), mots[1], mots[2]);
    }

    /* Send */

    public void sendConnected(String nickname, boolean canStartGame)
    {
        threadConnexion.send("@CONNECTED " + nickname + " " + (canStartGame ? 1 : 0));
    }

    public void sendInfo(String infoMessage)
    {
        threadConnexion.send("@INFO " + infoMessage);
    }

    public void sendError(String errorMessage)
    {
        threadConnexion.send("@ERROR " + errorMessage);
    }

    public void sendPlayerList(Map<String, Integer> playerAndCards)
    {
        StringBuilder message = new StringBuilder("@PLAYER_LIST ");
        for (Map.Entry<String, Integer> player : playerAndCards.entrySet())
            message.append(" (").append(player.getKey()).append(";").append(player.getValue()).append(")");

        threadConnexion.send(message.toString());
    }

    public void sendPlayerHand(ArrayList<AbstractMap.SimpleEntry<String, String>> handContent)
    {
        StringBuilder message = new StringBuilder("@HAND ");
        for (AbstractMap.SimpleEntry<String, String> player : handContent)
            message.append(" (").append(player.getKey()).append(";").append(player.getValue()).append(")");

        threadConnexion.send(message.toString());
    }

    public void sendGameStart()
    {
        threadConnexion.send("@GAME_START");
    }

    public void sendTurnStart(String playerName)
    {
        threadConnexion.send("@TURN_START " + playerName);
    }

    public void sendTurnEnd(String playerName)
    {
        threadConnexion.send("@TURN_END " + playerName);
    }

    public void sendDiscardPile(String cardName, String cardColor) { threadConnexion.send("@DISCARD_PILE " + cardName + " " + cardColor); }

    public void sendWinGame()
    {
        threadConnexion.send("@WIN_GAME");
    }

    public void sendLooseGame(String playerName)
    {
        threadConnexion.send("@LOOSE_GAME " + playerName);
    }
}