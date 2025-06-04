package server;

import java.time.LocalDate;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import java.sql.Date;
import database.DaoUno;

import server.connection.ThreadAcceptConnection;
import uno.api.*;

public class Server
{
    private final int port;
    private final LinkedHashMap<PlayerConnection, IUnoPlayer> playerConnectionList = new LinkedHashMap<>();

    private final IUnoGame game;

    public final IUnoPlayerFactory playerFactory;

    private static final int initialCardCount = 1;

    public Server(int port, IUnoPlayerFactory playerFactory, IUnoGame gameObject)
    {
        this.port = port;
        this.playerFactory = playerFactory;

        // Init
        game = gameObject;

        // Start accept connexion
        new ThreadAcceptConnection(this);
    }

    public int getPort() {
        return port;
    }

    public void connectPlayer(PlayerConnection player, String nickname)
    {
        if (player == null)
            return;

        if (game.isGameRunning())
        {
            sendErrorToPlayerConnection(player, "Impossible de se connecter, le jeu est en cours");
            return;
        }

        for (Map.Entry<PlayerConnection, IUnoPlayer> playerToCheck : playerConnectionList.entrySet())
        {
            if (nickname.equals(playerToCheck.getKey().getNickname()))
            {
                sendErrorToPlayerConnection(player, "Impossible de se connecter, ce nom est déjà utilisé");
                return;
            }
        }

        player.setNickname(nickname);

        sendInfoToEveryone(player.getNickname() + " est arrivé !");

        playerConnectionList.put(player, playerFactory.CreatePlayer());

        player.sendConnected(player.getNickname(), true); // TODO: Change this to only let the first player start

        sendPlayerListToAll();
    }

    public void disconnectPlayer(PlayerConnection player)
    {
        if (player == null)
            return;

        boolean gameWasRunning = game.isGameRunning();

        game.removePlayer(playerConnectionList.get(player));

        playerConnectionList.remove(player);

        sendPlayerListToAll();

        if ((!game.isGameRunning()) && gameWasRunning)
            finishGame();
        else if (game.isGameRunning())
            checkForCurrentTurnPlayerChange();
    }

    public int getPlayerCount()
    {
        if(game.isGameRunning())
            return game.getPlayers().size();

        int counter = 0;
        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
        {
            if (player.getKey() != null && !player.getKey().getNickname().isBlank())
                ++counter;
        }
        return counter;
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

    public void sendError(String playerDestinationNickname, String errorMessage)
    {
        try
        {
            getPlayerConnectionFromNickname(playerDestinationNickname).sendError(errorMessage);
        } catch (ServerException e) { /* Do nothing */ }
    }

    public void sendErrorToPlayerConnection(PlayerConnection playerConnection, String errorMessage)
    {
        playerConnection.sendError(errorMessage);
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

        if (getPlayerCount() < 2)
        {
            sendError(startCallerNickname, "Impossible de lancer la partie, nombre de joueurs insuffisant.");
            return;
        }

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
            sendError(startCallerNickname, "Impossible de lancer la partie");
        }
        catch (UnoException e)
        {
            sendError(startCallerNickname, "Critical server error");
        }
    }


    private void sendDiscardPileToAll()
    {
        IUnoCard lastDiscardedCard = game.getLastDiscardedCard();


        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
        {
            if (lastDiscardedCard == null)
                player.getKey().sendDiscardPile("None", "None");
            else
                player.getKey().sendDiscardPile(lastDiscardedCard.getCardName(), lastDiscardedCard.getCardColor());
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

    private void sendPlayerHand(String playerNickname)
    {
        ArrayList<AbstractMap.SimpleEntry<String, String>> hand = new ArrayList<>();

        try
        {
            for (IUnoCard card : getUnoPlayerFromNickname(playerNickname).getPlayerHand().getHand())
                hand.add(new AbstractMap.SimpleEntry<>(card.getCardName(), card.getCardColor()));

            getPlayerConnectionFromNickname(playerNickname).sendPlayerHand(hand);

            sendPlayerListToAll();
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
        IUnoPlayer curPlayer;

        try
        {
            curPlayer = game.getCurrentTurnPlayer();
        }
        catch(Exception e) { return ""; }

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

    private void checkForCurrentTurnPlayerChange()
    {
        if (!game.isGameRunning())
            finishGame();

        String curPlayer = getCurrentTurnPlayerNickname();
        if (curPlayer == null || curPlayer.isBlank() || lastCurrentTurnPlayerName.equals(curPlayer))
            return;

        if (!lastCurrentTurnPlayerName.isEmpty())
            sendTurnEndToEveryone(lastCurrentTurnPlayerName);

        lastCurrentTurnPlayerName = curPlayer;
        sendTurnStartToEveryone(curPlayer);
        sendPlayerHand(curPlayer);
    }

    private void finishGame()
    {
        registerResult();

        IUnoPlayer winner = game.getWinner();

        // Get the winner nickname and send notify
        for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
        {
            if (player.getValue().equals(winner))
            {
                sendPlayerWinToAll(player.getKey().getNickname());

                reset();

                return;
            }
        }

        sendPlayerWinToAll("Unknown"); // Send empty winner but must notify for game finish

        reset();
    }

    private void reset()
    {
        game.reset();

        sendPlayerListToAll();
        sendDiscardPileToAll();
        sendPlayerHandToEveryone();
        lastCurrentTurnPlayerName = "";
    }

    private void OnIllegalMoveException(String playerNickname, String errorMessage)
    {
        sendError(playerNickname, errorMessage);
        sendPlayerHand(playerNickname);
        checkForCurrentTurnPlayerChange();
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
                    sendDiscardPileToAll();
                    checkForCurrentTurnPlayerChange();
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
        catch(UnoException e)
        {
            System.out.println("Uno except caught : " + e.getMessage());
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
    
    private void registerResult()
    {
        try
        {
            LocalDate date = LocalDate.now();
            DaoUno.connect();

            DaoUno.insertGame(Date.valueOf(date));

            int idGame = DaoUno.getLastGameId();
    
            for (Map.Entry<PlayerConnection, IUnoPlayer> player : playerConnectionList.entrySet())
            {
                String name = player.getKey().getNickname();
    
                DaoUno.insertPlayer(name);
                int idPlayer = DaoUno.getPlayerIdByName(name);
    
                int score = player.getValue().getPlayerHand().getHand().size();

                DaoUno.insertPlayerInGame(idGame, idPlayer);
                DaoUno.updateScoreOfPlayer(idGame, idPlayer, score);
            }
    
        }
        catch (Exception e)
        {
            System.out.println("Erreur dans l'enregistrement en bdd : " + e.getMessage());
        }
    }
    
}
