package by.yachtfactory.service;

import by.yachtfactory.database.YachtDatabase;
import by.yachtfactory.model.Yacht;
import by.yachtfactory.storage.ListYachtStorage;
import by.yachtfactory.storage.MapYachtStorage;
import java.nio.file.Path;
import java.util.List;

public class YachtFactoryService {
    private final ListYachtStorage listStorage;
    private final MapYachtStorage mapStorage;
    private final YachtDatabase database;

    public YachtFactoryService(ListYachtStorage listStorage, MapYachtStorage mapStorage) {
        this.listStorage = listStorage;
        this.mapStorage = mapStorage;
        this.database = YachtDatabase.getInstance();
    }

    public void loadFromText() {
        loadYachts(database.readYachts());
    }

    public void loadFromText(Path path) {
        loadYachts(database.readYachts(path));
    }

    private void loadYachts(List<Yacht> yachts) {
        listStorage.clear();
        mapStorage.clear();
        for (Yacht yacht : yachts) {
            if (mapStorage.get(yacht.getId()) == null) {
                listStorage.add(yacht);
                mapStorage.add(yacht);
            } else {
                database.logError("Повторяющийся ID в TXT: " + yacht.getId());
            }
        }
    }

    public void add(Yacht yacht) {
        listStorage.add(yacht);
        mapStorage.add(yacht);
    }

    public void update(Yacht yacht) {
        listStorage.update(yacht);
        mapStorage.update(yacht);
    }

    public boolean delete(int id) {
        boolean deleted = listStorage.delete(id);
        mapStorage.delete(id);
        return deleted;
    }

    public Yacht get(int id) {
        return mapStorage.get(id);
    }

    public List<Yacht> getYachts() {
        return listStorage.getAll();
    }

    public void replaceAll(List<Yacht> yachts) {
        listStorage.clear();
        mapStorage.clear();
        for (Yacht yacht : yachts) {
            if (mapStorage.get(yacht.getId()) == null) {
                listStorage.add(yacht);
                mapStorage.add(yacht);
            } else {
                database.logError("Повторяющийся ID при импорте: " + yacht.getId());
            }
        }
    }

    public void saveToText() {
        database.writeYachts(listStorage.getAll());
    }

    public void saveToText(Path path) {
        database.writeYachts(listStorage.getAll(), path);
    }
}
