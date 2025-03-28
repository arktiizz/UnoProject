package uno.implementation;

import uno.api.IUnoCard;

import java.util.Objects;

public abstract class UnoCardBase implements IUnoCard
{
    private final String id;
    private final String color;

    public UnoCardBase(String id, String color)
    {
        this.id = id;
        this.color = color;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getColor() {
        return color;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UnoCardBase that = (UnoCardBase) o;
        return Objects.equals(id, that.id) && Objects.equals(color, that.color);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, color);
    }
}
