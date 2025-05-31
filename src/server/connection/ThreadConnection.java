package server.connection;

import server.PlayerConnection;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ThreadConnection extends Thread
{
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private final PlayerConnection playerConnection;
    private boolean isClosed = false;


    public ThreadConnection(PlayerConnection connexion, Socket socket)
    {
        if (socket == null)
            throw new IllegalArgumentException("Socket is null");

        if (connexion == null)
            throw new IllegalArgumentException("ConnexionUtilisateur is null");

        this.playerConnection = connexion;
        this.socket = socket;

        try
        {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }


    }

    @Override
    public void run()
    {
        try
        {
            String message;
            while (!isClosed && socket.isConnected())
            {
                message = in.readLine();

                if(message == null)
                    throw new IOException("Connection lost (null message string)");

                playerConnection.processRequest(message);
            }
        }
        catch (IOException e)
        {
            /* Do nothing */
        }
        finally
        {
            try
            {
                playerConnection.onConnectionLost();
                socket.close();
            } catch (IOException e) { /* Do nothing */ }
        }
    }

    public void send(String message)
    {
        out.println(message);
    }

    public void close() {
        isClosed = true;
    }
}
