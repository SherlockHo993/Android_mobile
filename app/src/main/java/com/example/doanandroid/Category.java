package com.example.doanandroid;

public class Category {
    private String id;
    private String name;
    private String icon;
    private int order;

    public Category() {
    }

    public Category(String id, String name, String icon, int order) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.order = order;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }
}
