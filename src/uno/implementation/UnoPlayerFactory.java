package uno.implementation;

import uno.api.IUnoPlayer;
import uno.api.IUnoPlayerFactory;

public class UnoPlayerFactory implements IUnoPlayerFactory
{
    @Override
    public IUnoPlayer CreatePlayer() {
        return new UnoPlayer();
    }
}
