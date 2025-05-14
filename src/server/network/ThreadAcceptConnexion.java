package server.network;

import server.server.Server;
import server.server.ServerException;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ThreadAcceptConnexion extends Thread
{
    private Server serveur;
    private ServerSocket serverSocket;

    public ThreadAcceptConnexion(Server serveur)
    {
        this.serveur = serveur;
        try {
            this.serverSocket = new ServerSocket(serveur.getPort());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        start();
    }

    @Override
    public void run()
    {
        try
        {
            while(true)
            {
                Socket socket = serverSocket.accept();
                System.out.println("Connexion !");
                PlayerConnection connexion = new PlayerConnection(socket, serveur);
                serveur.connectPlayer(connexion);
            }
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
        catch (ServerException e)
        {
            throw new RuntimeException(e);
        }
    }
}
