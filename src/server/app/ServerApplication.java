package server.app;

import server.server.Server;
import uno.api.IUnoPlayer;
import uno.api.IllegalMoveException;
import uno.implementation.UnoGame;
import uno.implementation.UnoPlayer;

import java.util.Scanner;


public class ServerApplication
{
    public static void main(String[] args)
    {
        Server server = new Server(4567);

        while (true) {}
/*
        Scanner scanner = new Scanner(System.in);

        IUnoPlayer player1 = new UnoPlayer();
        IUnoPlayer player2 = new UnoPlayer();

        UnoGame game = UnoGame.getInstance();
        game.addPlayer(player1);
        game.addPlayer(player2);

        game.setPlayerDrawCardHandler((player, card) -> {
            System.out.println("Player draw card : " + card);
        });

        game.setOnPlayerTurnBeginHandler(player -> {
            try
            {
                do
                {
                    if (game.getLastDiscardedCard() != null)
                        System.out.println("Last placed card : " + game.getLastDiscardedCard());
                    System.out.println("Player cards : " + player.getPlayerHand().getHand());
                    System.out.println("Enter 1 to discard card, 2 to draw card or 3 to end turn");
                    int input = scanner.nextInt();

                    switch (input)
                    {
                        case 1:
                            System.out.println("Enter the card index (from 1 to " + player.getPlayerHand().getHand().size() + ")");
                            int idx = scanner.nextInt();
                            if (idx > 0 && idx <= player.getPlayerHand().getHand().size())
                                player.discardCard(player.getPlayerHand().getHand().get(idx - 1));
                            else
                                System.out.println("Invalid card index");
                            break;
                        case 2:
                            player.drawCard();
                            break;
                        case 3:
                            player.endTurn();
                            break;
                        default:
                            System.out.println("Invalid action");
                    }
                } while (player.equals(game.getCurrentTurnPlayer()));
            }
            catch (IllegalMoveException e)
            {
                System.out.println("Illegal move : " + e.getMessage());
            }
        });

        game.setOnPlayerTurnEndHandler(player -> {
            System.out.println("Player turn end");
        });

        game.setOnPlayerWinHandler(player -> {
            System.out.println("Player wins!");
        });

        for (int i = 0; i < 7; i++)
        {
            game.drawCard(player1);
            game.drawCard(player2);
        }

        game.startGame(player1);
        */

    }
}
