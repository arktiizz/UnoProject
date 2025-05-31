package server.connection;

import server.PlayerConnection;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ThreadConnection extends Thread
{
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private PlayerConnection connexion;
    private boolean fin = false;


    public ThreadConnection(PlayerConnection connexion, Socket socket)
    {
        if (socket == null)
            throw new IllegalArgumentException("Socket is null");

        if (connexion == null)
            throw new IllegalArgumentException("ConnexionUtilisateur is null");

        this.connexion = connexion;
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
        String message;
        while (!fin)
        {
            try
            {
                message = in.readLine();
                connexion.processRequest(message);
            } catch (IOException e)
            {
                throw new RuntimeException(e);
            }
        }
    }

    public void send(String message)
    {
        out.println(message);
    }

    public void fin() {
        fin = true;
    }
}
