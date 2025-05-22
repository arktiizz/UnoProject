package server.server;

import server.network.PlayerConnection;
import server.network.ThreadAcceptConnexion;
import uno.api.IUnoPlayer;
import uno.api.UnoException;
import uno.implementation.UnoGame;
import uno.implementation.UnoPlayer;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * La classe Serveur ne gère aucune socket. C'est une classe "métier" centrée sur la gestion
 * des utilisateurs connectés. Un utilisateur connecté est représenté par un objet de la
 * class UserConnexion. Les messages sont traités à un haut niveau, qui ne connaît
 * absolument pas le protocole. Les méthodes principales sont 'messagePublic' qui assure
 * la censure éventuelle des mots tabous, et 'messagePrivé' qui ne fait pas de censure.
 *
 * Cette classe est complète. C'est une classe métier dont il faudra s'approprier les principales
 * méthodes pour s'en servir depuis UserConnexion.
 */
public class Server
{
    private int port;
    private LinkedHashMap<PlayerConnection, IUnoPlayer> playerConnectionList = new LinkedHashMap<>();

    private UnoGame game;

    public Server(int port)
    {
        this.port = port;

        // Init
        game = UnoGame.getInstance();

        // Start accept connexion
        new ThreadAcceptConnexion(this);
    }

    public int getPort() {
        return port;
    }

    public int size() {
        return playerConnectionList.size();
    }

    public void connectPlayer(PlayerConnection player) throws ServerException
    {
        if (player == null)
            throw new ServerException("Null connection");

        sendInfoToEveryone(player.getNickname() + "c'est join à la partie");

        // TODO: Create uno player from an abstract factory
        playerConnectionList.putLast(player, new UnoPlayer());
    }

    public void disconnectPlayer(PlayerConnection player) throws ServerException
    {
        if (player == null)
            throw new ServerException("Null connection");

        playerConnectionList.remove(player);
    }

    /**
     * Il est parfois nécessaire que le serveur recherche la connexion correspondant à un pseudo donné. C'est
     * par exemple le cas lorsque que l'émetteur envoie un message privé. Il donne le pseudo du destinataire
     * mais ne sait pas s'il existe ou s'il est encore connecté. C'est le serveur qui le sait grâce à la méthode get.
     * @param pseudo Recherche un utilisateur avec ce pseudo
     * @return L'objet UserConnexion correspondant à ce pseudo
     * @throws ServerException Si personne ne correspond à ce pseudo
     */
    public PlayerConnection getPlayerConnectionFromNickname(String pseudo) throws ServerException
    {
        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
        {
            if (pseudo.equals(player.getKey().getNickname()))
                return player.getKey();
        }

        throw new ServerException("Player  " + pseudo + " doesn't exist");
    }

    public IUnoPlayer getUnoPlayerFromNickname(String pseudo) throws ServerException
    {
        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
        {
            if (pseudo.equals(player.getKey().getNickname()))
                return player.getValue();
        }

        throw new ServerException("Player  " + pseudo + " doesn't exist");
    }

    public void sendInfoToEveryone(String info)
    {
        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
            player.getKey().sendInfo(info);
    }

    public void sendInfo(String playerDestinationNickname, String infoMessage)
    {
        try
        {
            getPlayerConnectionFromNickname(playerDestinationNickname).sendInfo(infoMessage);
        }
        catch(Exception e)
        {
            System.out.println(e.getMessage());
        }
    }

    public void sendError(String playerDestinationNickname, String errorMessage)
    {
        try
        {
            getPlayerConnectionFromNickname(playerDestinationNickname).sendError(errorMessage);
        }
        catch(Exception e)
        {
            System.out.println(e.getMessage());
        }
    }

    // ******* Partie "métier" *****

    public void startGame(String startCallerNickname)
    {
        // TODO: Check if the caller is the first player

        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
            game.addPlayer(player.getValue());

        try
        {
            game.startGame(playerConnectionList.entrySet().iterator().next().getValue());
            sendPlayerListToAll();
        }
        catch (UnoException e)
        {

        }

    }

    private void sendPlayerListToAll()
    {
        LinkedHashMap<String, Integer> playerList = new LinkedHashMap<>();

        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
            playerList.put(player.getKey().getNickname(), player.getValue().getPlayerHand().getHand().size());

        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
            player.getKey().sendPlayerList(playerList);
    }
}
