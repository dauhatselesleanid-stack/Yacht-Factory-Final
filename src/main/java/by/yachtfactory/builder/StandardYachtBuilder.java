package by.yachtfactory.builder;

import by.yachtfactory.model.Yacht;
import java.util.Date;

public class StandardYachtBuilder extends YachtBuilder {
    private final Yacht yacht = new Yacht();

    @Override
    public YachtBuilder id(int id) {
        yacht.setId(id);
        return this;
    }

    @Override
    public YachtBuilder name(String name) {
        yacht.setName(name);
        return this;
    }

    @Override
    public YachtBuilder type(String type) {
        yacht.setType(type);
        return this;
    }

    @Override
    public YachtBuilder hullMaterial(String hullMaterial) {
        yacht.setHullMaterial(hullMaterial);
        return this;
    }

    @Override
    public YachtBuilder length(double length) {
        yacht.setLength(length);
        return this;
    }

    @Override
    public YachtBuilder width(double width) {
        yacht.setWidth(width);
        return this;
    }

    @Override
    public YachtBuilder enginePower(double enginePower) {
        yacht.setEnginePower(enginePower);
        return this;
    }

    @Override
    public YachtBuilder maxSpeed(double maxSpeed) {
        yacht.setMaxSpeed(maxSpeed);
        return this;
    }

    @Override
    public YachtBuilder productionDate(Date productionDate) {
        yacht.setProductionDate(productionDate);
        return this;
    }

    @Override
    public YachtBuilder price(double price) {
        yacht.setPrice(price);
        return this;
    }

    @Override
    public Yacht build() {
        return yacht;
    }
}
