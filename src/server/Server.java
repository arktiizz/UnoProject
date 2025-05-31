package server;

import server.connection.ThreadAcceptConnection;
import uno.api.*;
import uno.implementation.UnoGame;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class Server
{
    private final int port;
    private final LinkedHashMap<PlayerConnection, IUnoPlayer> playerConnectionList = new LinkedHashMap<>();

    private final UnoGame game;

    public final IUnoPlayerFactory playerFactory;

    private static final int initialCardCount = 1;

    public Server(int port, IUnoPlayerFactory playerFactory, IUnoGame gameObject)
    {
        this.port = port;
        this.playerFactory = playerFactory;

        // Init
        game = UnoGame.getInstance();

        // Start accept connexion
        new ThreadAcceptConnection(this);
    }

    public int getPort() {
        return port;
    }

    public void connectPlayer(PlayerConnection player) throws ServerException
    {
        if (player == null)
            return;

        if (game.isGameRunning())
            return;

        for (Map.Entry<PlayerConnection, IUnoPlayer> playerToCheck : playerConnectionList.entrySet())
        {
            if (player.getNickname().equals(playerToCheck.getKey().getNickname()))
                return;
        }

        sendInfoToEveryone(player.getNickname() + "c'est join à la partie");

        playerConnectionList.put(player, playerFactory.CreatePlayer());

        player.sendConnected(player.getNickname(), true); // TODO: Change this to only let the first player start

        sendPlayerListToAll();
    }

    // TODO: Disconnect the player, on socket lost connection
    public void disconnectPlayer(PlayerConnection player) throws ServerException
    {
        if (player == null)
            throw new ServerException("Null connection");

        game.removePlayer(playerConnectionList.get(player));

        playerConnectionList.remove(player);

        sendPlayerListToAll();
        checkForCurrentTurnPlayerChange();

        sendPlayerListToAll();
    }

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

    public String lastCurrentTurnPlayerName = "";

    private void sendGameStartToEveryone()
    {
        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
            player.getKey().sendGameStart();
    }

    public void startGame(String startCallerNickname)
    {
        // TODO: Check if the caller is the first player

        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
            game.addPlayer(player.getValue());

        try
        {
            Map.Entry<PlayerConnection, IUnoPlayer> pair = playerConnectionList.entrySet().iterator().next();
            for (int i = 0; i < initialCardCount; i++)
            {
                for (IUnoPlayer unoPlayer : game.getPlayers())
                    game.drawCard(unoPlayer);
            }

            game.startGame(pair.getValue());
            sendPlayerListToAll();
            sendGameStartToEveryone();
            checkForCurrentTurnPlayerChange();
            sendPlayerHandToEveryone();
        }
        catch (IllegalStateException e)
        {
            sendError(startCallerNickname, e.getMessage());
        }
        catch (ServerException e) {}
        catch (UnoException e) {}
    }


    private void sendDiscardPileToAll()
    {
        IUnoCard lastDiscardedCard = game.getLastDiscardedCard();

        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
            player.getKey().sendDiscardPile(lastDiscardedCard.getCardName(), lastDiscardedCard.getCardColor());
    }
    private void sendPlayerListToAll()
    {
        LinkedHashMap<String, Integer> playerList = new LinkedHashMap<>();

        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
            playerList.put(player.getKey().getNickname(), player.getValue().getPlayerHand().getHand().size());

        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
            player.getKey().sendPlayerList(playerList);
    }

    private void sendPlayerHand(String playerNickname)
    {
        ArrayList<AbstractMap.SimpleEntry<String, String>> hand = new ArrayList<>();

        try
        {
            for (IUnoCard card : getUnoPlayerFromNickname(playerNickname).getPlayerHand().getHand())
                hand.add(new AbstractMap.SimpleEntry<>(card.getCardName(), card.getCardColor()));

            getPlayerConnectionFromNickname(playerNickname).sendPlayerHand(hand);
        }
        catch (ServerException e)
        {
            sendError(playerNickname, "Une erreur du serveur est survenu.");
        }
    }

    public void sendPlayerHandToEveryone()
    {
        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
            sendPlayerHand(player.getKey().getNickname());
    }
    private String getCurrentTurnPlayerNickname()
    {
        IUnoPlayer curPlayer = game.getCurrentTurnPlayer();

        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
        {
            if (player.getValue().equals(curPlayer))
                return player.getKey().getNickname();
        }

        return "";
    }

    private void sendTurnStartToEveryone(String playerName)
    {
        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
            player.getKey().sendTurnStart(playerName);
    }
    private void sendTurnEndToEveryone(String playerName)
    {
        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
            player.getKey().sendTurnEnd(playerName);
    }

    private void sendPlayerWinToAll(String winnerNickname)
    {
        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
        {
            if (player.getKey().getNickname().equals(winnerNickname))
                player.getKey().sendWinGame();
            else
                player.getKey().sendLooseGame(winnerNickname);
        }
    }

    private void checkForCurrentTurnPlayerChange() throws ServerException
    {
        String curPlayer = getCurrentTurnPlayerNickname();
        if (lastCurrentTurnPlayerName.equals(curPlayer))
            return;

        if (!lastCurrentTurnPlayerName.isEmpty())
        {
            sendTurnEndToEveryone(lastCurrentTurnPlayerName);
        }

        if (!game.isGameRunning())
        {
            IUnoPlayer winner = game.getWinner();

            if (winner == null)
                throw new ServerException("Game winner is null");

            // Get the winner nickname and send notify
            for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
            {
                if (player.getValue().equals(winner))
                {
                    sendPlayerWinToAll(player.getKey().getNickname());
                    break;
                }
            }
        }

        lastCurrentTurnPlayerName = curPlayer;
        sendTurnStartToEveryone(curPlayer);
        sendPlayerHand(curPlayer);
    }

    private void OnIllegalMoveException(String playerNickname, String errorMessage)
    {
        sendError(playerNickname, errorMessage);
        sendPlayerHand(playerNickname);
        try
        {
            checkForCurrentTurnPlayerChange();
        }
        catch (ServerException e)
        {

        }
    }

    public void playerDiscardCard(String playerNickname, String cardName, String cardColor)
    {
        try
        {
            IUnoPlayer player = getUnoPlayerFromNickname(playerNickname);
            for (IUnoCard playerCard : player.getPlayerHand().getHand())
            {
                if (playerCard.getCardColor().equals(cardColor) && playerCard.getCardName().equals(cardName))
                {
                    // Process the action
                    game.playerDiscardCard(player, playerCard);
                    sendPlayerHand(playerNickname);
                    checkForCurrentTurnPlayerChange();
                    sendDiscardPileToAll();
                    return;
                }
            }

            // N'engage pas de punition car cette erreur relèvera souvent d'un problème de l'app client
            sendError(playerNickname, "Vous ne possedez pas cette carte");
        }
        catch(IllegalMoveException e)
        {
            OnIllegalMoveException(playerNickname, e.getMessage());
        }
        catch(ServerException e)
        {
            sendError(playerNickname, "Une erreur du serveur est survenu.");
        }
    }

    public void playerDrawCard(String playerNickname)
    {
        try
        {
            game.playerDrawCard(getUnoPlayerFromNickname(playerNickname));
            sendPlayerHand(lastCurrentTurnPlayerName);
            checkForCurrentTurnPlayerChange();
        }
        catch(IllegalMoveException e)
        {
            OnIllegalMoveException(playerNickname, e.getMessage());
        }
        catch(ServerException e)
        {
            sendError(playerNickname, "Une erreur du serveur est survenu.");
        }
    }

    public void endPlayerTurn(String playerNickname)
    {
        try
        {
            game.playerEndTurn(getUnoPlayerFromNickname(playerNickname));
            checkForCurrentTurnPlayerChange();
        }
        catch(IllegalMoveException e)
        {
            OnIllegalMoveException(playerNickname, e.getMessage());
        }
        catch(ServerException e)
        {
            sendError(playerNickname, "Une erreur du serveur est survenu.");
        }
    }

    public void playerSayUno(String playerNickname)
    {
        try
        {
            game.playerSayUno(getUnoPlayerFromNickname(playerNickname));
            checkForCurrentTurnPlayerChange();
        }
        catch(IllegalMoveException e)
        {
            OnIllegalMoveException(playerNickname, e.getMessage());
        }
        catch(ServerException e)
        {
            sendError(playerNickname, "Une erreur du serveur est survenu.");
        }
    }
}
