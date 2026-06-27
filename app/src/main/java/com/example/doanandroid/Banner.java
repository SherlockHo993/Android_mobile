package com.example.doanandroid;

public class Banner {
    private String id;
    private String title;
    private String subtitle;
    private String image;
    private String actionText;
    private String actionUrl;
    private String backgroundColor;
    private int order;
    private boolean isActive;

    public Banner() {
    }

    public Banner(String id, String title, String subtitle, String image, String actionText, String actionUrl, String backgroundColor, int order, boolean isActive) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.image = image;
        this.actionText = actionText;
        this.actionUrl = actionUrl;
        this.backgroundColor = backgroundColor;
        this.order = order;
        this.isActive = isActive;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getActionText() {
        return actionText;
    }

    public void setActionText(String actionText) {
        this.actionText = actionText;
    }

    public String getActionUrl() {
        return actionUrl;
    }

    public void setActionUrl(String actionUrl) {
        this.actionUrl = actionUrl;
    }

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public boolean isIsActive() {
        return isActive;
    }

    public void setIsActive(boolean isActive) {
        this.isActive = isActive;
    }
}
