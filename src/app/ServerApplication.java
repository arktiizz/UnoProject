package app;

import server.Server;
import uno.api.IUnoPlayerFactory;
import uno.implementation.UnoGame;
import uno.implementation.UnoPlayerFactory;


public class ServerApplication
{
    public static void main(String[] args)
    {
        IUnoPlayerFactory playerFactory = new UnoPlayerFactory();

        new Server(4567, playerFactory, UnoGame.getInstance());

        while (true) { /* Infinity loop (async game running) */ }
    }
}
