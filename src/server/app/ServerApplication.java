package server.app;

import uno.api.IUnoCard;
import uno.api.IUnoPlayer;
import uno.implementation.UnoCardManager;
import uno.implementation.UnoGame;
import uno.implementation.UnoNumberCard;
import uno.implementation.UnoPlayer;

import java.util.ArrayList;
import java.util.Scanner;


public class ServerApplication
{
    public static void main(String[] args)
    {
        Scanner scanner = new Scanner(System.in);


        IUnoPlayer player1 = new UnoPlayer();
        IUnoPlayer player2 = new UnoPlayer();
        IUnoPlayer curPlayer;

        UnoGame game = new UnoGame();
        game.addPlayer(player1);
        game.addPlayer(player2);

        game.startGame();

        game.setOnPlayerWinHandler(player -> {
            System.out.println("Player wins!");
        });

        game.setPlayerDrawCardHandler((player, card) -> {
            System.out.println("Player draw card : " + card);
        });

        while (game.isGameRunning())
        {
            curPlayer = game.getCurrentTurnPlayer();

            do
            {
                if(game.getLastDiscardedCard() != null)
                    System.out.println("Last placed card : " + game.getLastDiscardedCard().toString());
                else
                    System.out.println("No discarded card yet");
                System.out.println("Player hand : " + curPlayer.getHand());

                if (!game.getDoesCurrentPlayerDrawnCard())
                    System.out.println("Enter 1 to place a card and 2 to draw a card");
                else
                    System.out.println("Enter 1 to place a card and 2 to skip your turn");

                int choice = scanner.nextInt();

                if (choice == 1)
                {
                    System.out.println("Enter card index to place from " + 1 + " to " + curPlayer.getHand().size());
                    int cardIdx = scanner.nextInt();

                    if (cardIdx <= 0 || cardIdx > curPlayer.getHand().size())
                        System.out.println("Invalid card index " + cardIdx);
                    else
                        game.playerDiscardCard(curPlayer, curPlayer.getHand().get(cardIdx - 1));
                }
                else if (choice == 2 && !game.getDoesCurrentPlayerDrawnCard())
                {
                    game.playerDrawCard(curPlayer);
                }
                else if (choice == 2)
                {
                    game.playerSkipTurn(curPlayer);
                }
                else
                    System.out.println("Invalid action");
            }
            while (game.isGameRunning() && game.getCurrentTurnPlayer() == curPlayer);
        }
    }
}
