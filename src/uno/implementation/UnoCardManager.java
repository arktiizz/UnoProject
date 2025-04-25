package uno.implementation;

import uno.api.IUnoCard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

public class UnoCardManager
{
    // Pioche du uno
    private final ArrayList<IUnoCard> DrawPile;

    // Pile de defausse (pile du jeu)
    private final ArrayList<IUnoCard> DiscardPile;

    /* INIT */

    // Default constructor
    public UnoCardManager()
    {
        DrawPile = new ArrayList<>();
        DiscardPile = new ArrayList<>();
    }

    // Add a playable card to the game
    public void addCard(IUnoCard card)
    {
        DrawPile.addLast(card);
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

    public ArrayList<IUnoCard> drawCards(int numCardsToDraw)
    {
        ArrayList<IUnoCard> cards = new ArrayList<>();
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

    public ArrayList<IUnoCard> getDiscardPile() {
        return DiscardPile;
    }

    public ArrayList<IUnoCard> getDrawPile() {
        return DrawPile;
    }
}
