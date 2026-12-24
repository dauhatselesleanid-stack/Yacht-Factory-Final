package by.yachtfactory.model;

import java.util.Date;

public class Yacht extends AbstractEntity {
    private String name;
    private String type;
    private String hullMaterial;
    private double length;
    private double width;
    private double enginePower;
    private double maxSpeed;
    private Date productionDate;
    private double price;

    public Yacht() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getHullMaterial() {
        return hullMaterial;
    }

    public void setHullMaterial(String hullMaterial) {
        this.hullMaterial = hullMaterial;
    }

    public double getLength() {
        return length;
    }

    public void setLength(double length) {
        this.length = length;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public double getEnginePower() {
        return enginePower;
    }

    public void setEnginePower(double enginePower) {
        this.enginePower = enginePower;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public void setMaxSpeed(double maxSpeed) {
        this.maxSpeed = maxSpeed;
    }

    public Date getProductionDate() {
        return productionDate;
    }

    public void setProductionDate(Date productionDate) {
        this.productionDate = productionDate;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return 
                "\n" + "ID " + getId() + "\n" +
                " Название " + name + "\n" +
                " Тип " + type + "\n" +
                " Материал " + hullMaterial + "\n" +
                " Длина " + length + "\n" +
                " Ширина " + width + "\n" +
                " Мощность " + enginePower + "\n" +
                " Максимальная скорость " + maxSpeed + "\n" +
                " Дата изгтовления " + productionDate + "\n" +
                " Цена " + price;
    }
}