package by.yachtfactory.storage;

import by.yachtfactory.model.Yacht;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class MapYachtStorage extends AbstractYachtStorage {
    private final Map<Integer, Yacht> yachts = new TreeMap<>();

    @Override
    public void add(Yacht yacht) {
        if (yachts.containsKey(yacht.getId())) {
            throw new IllegalArgumentException("Яхта с таким ID уже существует");
        }
        yachts.put(yacht.getId(), yacht);
    }

    @Override
    public void update(Yacht yacht) {
        if (!yachts.containsKey(yacht.getId())) {
            throw new IllegalArgumentException("Яхта не найдена");
        }
        yachts.put(yacht.getId(), yacht);
    }

    @Override
    public boolean delete(int id) {
        return yachts.remove(id) != null;
    }

    @Override
    public Yacht get(int id) {
        return yachts.get(id);
    }

    @Override
    public List<Yacht> getAll() {
        return new ArrayList<>(yachts.values());
    }

    @Override
    public void clear() {
        yachts.clear();
    }
}