package server.connection;

import server.PlayerConnection;
import server.Server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ThreadAcceptConnection extends Thread
{
    private final ServerSocket serverSocket;
    private Server Server;
    public ThreadAcceptConnection(Server Server)
    {
        this.Server = Server;

        try
        {
            this.serverSocket = new ServerSocket(Server.getPort());
        }
        catch (IOException e)
        {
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
                PlayerConnection connexion = new PlayerConnection(socket, Server);
            }
        }
        catch (IOException e)
        {

        }
    }
}
