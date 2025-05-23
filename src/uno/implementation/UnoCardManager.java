package uno.implementation;

import uno.api.IUnoCard;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;

public class UnoCardManager
{
    // Pioche du uno
    private final LinkedList<IUnoCard> DrawPile;

    // Pile de defausse (pile du jeu)
    private final LinkedList<IUnoCard> DiscardPile;

    /* INIT */

    // Default constructor
    public UnoCardManager()
    {
        DrawPile = new LinkedList<>();
        DiscardPile = new LinkedList<>();
    }

    // Add a playable card to the game
    public void addCard(IUnoCard card)
    {
        DrawPile.add(card);
    }

    /* GAME FLOW */

    public IUnoCard drawCard()
    {
        if (DrawPile.isEmpty())
        {
            // The last discarded card can't be recycled
            if (DiscardPile.size() <= 1)
                return null;
            recycleDiscardPile();
        }

        return DrawPile.removeLast();
    }

    public LinkedList<IUnoCard> drawCards(int numCardsToDraw)
    {
        LinkedList<IUnoCard> cards = new LinkedList<>();
        for (int i = 0; i < numCardsToDraw; i++)
        {
            IUnoCard card = drawCard();
            if (card == null)
                return cards;
            cards.add(card);
        }

        return cards;
    }

    public void reset()
    {
        if (DiscardPile.isEmpty())
            return;

        DrawPile.addAll(DiscardPile);
        DiscardPile.clear();
        shuffleDrawPile();
    }

    private void recycleDiscardPile()
    {
        if (DiscardPile.isEmpty())
            return;

        IUnoCard lastDiscardedCard = DiscardPile.getLast();

        DiscardPile.remove(lastDiscardedCard);

        DrawPile.addAll(DiscardPile);

        DiscardPile.clear();

        DiscardPile.add(lastDiscardedCard);

        shuffleDrawPile();
    }

    public void shuffleDrawPile()
    {
        Collections.shuffle(DrawPile);
    }

    public IUnoCard getLastDiscardedCard()
    {
        if (DiscardPile.isEmpty())
            return null;
        return DiscardPile.getLast();
    }

    public void discardCard(IUnoCard card)
    {
        DiscardPile.addLast(card);
    }

    public LinkedList<IUnoCard> getDiscardPile() {
        return DiscardPile;
    }

    public LinkedList<IUnoCard> getDrawPile() {
        return DrawPile;
    }
}
