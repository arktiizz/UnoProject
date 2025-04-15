package uno.implementation;

import uno.api.IUnoCard;

public class UnoNumberCard extends UnoCardBase
{
    public UnoNumberCard(int number, String color)
    {
        super(String.valueOf(number), color);
    }
}
