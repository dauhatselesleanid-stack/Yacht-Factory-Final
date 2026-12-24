package by.yachtfactory.builder;

import by.yachtfactory.model.Yacht;
import java.util.Date;

public abstract class YachtBuilder {
    public abstract YachtBuilder id(int id);

    public abstract YachtBuilder name(String name);

    public abstract YachtBuilder type(String type);

    public abstract YachtBuilder hullMaterial(String hullMaterial);

    public abstract YachtBuilder length(double length);

    public abstract YachtBuilder width(double width);

    public abstract YachtBuilder enginePower(double enginePower);

    public abstract YachtBuilder maxSpeed(double maxSpeed);

    public abstract YachtBuilder productionDate(Date productionDate);

    public abstract YachtBuilder price(double price);

    public abstract Yacht build();
}
