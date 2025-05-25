package server.network;

import server.server.Server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ThreadAcceptConnexion extends Thread
{
    private final ServerSocket serverSocket;

    public ThreadAcceptConnexion(Server server)
    {
        try {
            this.serverSocket = new ServerSocket(server.getPort());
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
                serverSocket.accept();
        }
        catch (IOException e)
        {

        }
    }
}
