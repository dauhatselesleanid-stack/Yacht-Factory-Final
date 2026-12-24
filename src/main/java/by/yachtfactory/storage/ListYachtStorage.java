package by.yachtfactory.storage;

import by.yachtfactory.model.Yacht;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ListYachtStorage extends AbstractYachtStorage {
    private final List<Yacht> yachts = new ArrayList<>();

    @Override
    public void add(Yacht yacht) {
        if (get(yacht.getId()) != null) {
            throw new IllegalArgumentException("Яхта с таким ID уже существует");
        }
        yachts.add(yacht);
    }

    @Override
    public void update(Yacht yacht) {
        for (int i = 0; i < yachts.size(); i++) {
            if (yachts.get(i).getId() == yacht.getId()) {
                yachts.set(i, yacht);
                return;
            }
        }
        throw new IllegalArgumentException("Яхта не найдена");
    }

    @Override
    public boolean delete(int id) {
        Iterator<Yacht> iterator = yachts.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getId() == id) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    @Override
    public Yacht get(int id) {
        for (Yacht yacht : yachts) {
            if (yacht.getId() == id) {
                return yacht;
            }
        }
        return null;
    }

    @Override
    public List<Yacht> getAll() {
        return new ArrayList<>(yachts);
    }

    @Override
    public void clear() {
        yachts.clear();
    }
}