package uno.api;

public interface IUnoCard
{
    // Card "name"
    String getCardName();

    // Use a string because game can be extended with additional colors
    String getCardColor();
}
