package by.yachtfactory.builder;

import by.yachtfactory.model.Yacht;
import java.util.Date;

public class YachtDirector {
    private final YachtBuilder builder;

    public YachtDirector(YachtBuilder builder) {
        this.builder = builder;
    }

    public Yacht createYacht(int id, String name, String type, String hullMaterial,
                             double length, double width, double enginePower,
                             double maxSpeed, Date productionDate, double price) {
        return builder.id(id)
                .name(name)
                .type(type)
                .hullMaterial(hullMaterial)
                .length(length)
                .width(width)
                .enginePower(enginePower)
                .maxSpeed(maxSpeed)
                .productionDate(productionDate)
                .price(price)
                .build();
    }
}
