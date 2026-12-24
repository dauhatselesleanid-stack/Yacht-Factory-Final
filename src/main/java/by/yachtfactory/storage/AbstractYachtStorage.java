package by.yachtfactory.storage;

import by.yachtfactory.model.Yacht;
import java.util.List;

public abstract class AbstractYachtStorage {
    public abstract void add(Yacht yacht);

    public abstract void update(Yacht yacht);

    public abstract boolean delete(int id);

    public abstract Yacht get(int id);

    public abstract List<Yacht> getAll();

    public abstract void clear();
}