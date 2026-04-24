package com.smartcampus.model;

public class Sensor {
    private String id;
    private String type;
    private String status;
    private double currentValue;
    private String roomId;

    public Sensor() {
    }

    public Sensor(String id, String type, String status, double currentValue, String roomId) {
        this.id = id;
        this.type = type;
        this.status = status;
        this.currentValue = currentValue;
        this.roomId = roomId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = trimToNull(id);
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = trimToNull(type);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = trimToNull(status);
    }

    public double getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(double currentValue) {
        this.currentValue = currentValue;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = trimToNull(roomId);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
