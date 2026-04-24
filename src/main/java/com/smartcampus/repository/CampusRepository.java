package com.smartcampus.repository;

import com.smartcampus.exception.DuplicateResourceException;
import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.exception.ResourceNotFoundException;
import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.exception.SensorUnavailableException;
import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CampusRepository {

    private static final CampusRepository INSTANCE = new CampusRepository();

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final Map<String, Sensor> sensors = new ConcurrentHashMap<>();
    private final Map<String, List<SensorReading>> readingsBySensorId = new ConcurrentHashMap<>();

    private CampusRepository() {
        seedData();
    }

    public static CampusRepository getInstance() {
        return INSTANCE;
    }

    public synchronized List<Room> getAllRooms() {
        List<Room> items = new ArrayList<>();
        for (Room room : rooms.values()) {
            items.add(copyRoom(room));
        }
        items.sort(Comparator.comparing(Room::getId));
        return items;
    }

    public synchronized Room getRoomById(String roomId) {
        Room room = rooms.get(roomId);
        if (room == null) {
            throw new ResourceNotFoundException("Room with ID " + roomId + " was not found.");
        }
        return copyRoom(room);
    }

    public synchronized Room createRoom(Room room) {
        validateRoom(room);

        if (rooms.containsKey(room.getId())) {
            throw new DuplicateResourceException("Room with ID " + room.getId() + " already exists.");
        }

        Room newRoom = new Room(room.getId(), room.getName(), room.getCapacity(), new ArrayList<String>());
        rooms.put(newRoom.getId(), newRoom);
        return copyRoom(newRoom);
    }

    public synchronized void deleteRoom(String roomId) {
        Room existingRoom = rooms.get(roomId);
        if (existingRoom == null) {
            throw new ResourceNotFoundException("Room with ID " + roomId + " was not found.");
        }

        if (existingRoom.getSensorIds() != null && !existingRoom.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException("Room " + roomId + " cannot be deleted because sensors are still assigned to it.");
        }

        rooms.remove(roomId);
    }

    public synchronized List<Sensor> getAllSensors(String typeFilter) {
        List<Sensor> items = new ArrayList<>();
        for (Sensor sensor : sensors.values()) {
            if (typeFilter == null || typeFilter.trim().isEmpty()) {
                items.add(copySensor(sensor));
            } else if (sensor.getType() != null && sensor.getType().equalsIgnoreCase(typeFilter.trim())) {
                items.add(copySensor(sensor));
            }
        }
        items.sort(Comparator.comparing(Sensor::getId));
        return items;
    }

    public synchronized Sensor getSensorById(String sensorId) {
        Sensor sensor = sensors.get(sensorId);
        if (sensor == null) {
            throw new ResourceNotFoundException("Sensor with ID " + sensorId + " was not found.");
        }
        return copySensor(sensor);
    }

    public synchronized Sensor createSensor(Sensor sensor) {
        validateSensor(sensor);

        if (!rooms.containsKey(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException("Cannot create sensor because roomId " + sensor.getRoomId() + " does not exist.");
        }

        if (sensors.containsKey(sensor.getId())) {
            throw new DuplicateResourceException("Sensor with ID " + sensor.getId() + " already exists.");
        }

        Sensor newSensor = new Sensor(
                sensor.getId(),
                sensor.getType(),
                normalizeStatus(sensor.getStatus()),
                sensor.getCurrentValue(),
                sensor.getRoomId()
        );

        sensors.put(newSensor.getId(), newSensor);
        readingsBySensorId.put(newSensor.getId(), new ArrayList<SensorReading>());

        Room room = rooms.get(newSensor.getRoomId());
        room.getSensorIds().add(newSensor.getId());

        return copySensor(newSensor);
    }

    public synchronized List<SensorReading> getSensorReadings(String sensorId) {
        ensureSensorExists(sensorId);
        List<SensorReading> items = readingsBySensorId.get(sensorId);
        if (items == null) {
            return Collections.emptyList();
        }

        List<SensorReading> copies = new ArrayList<>();
        for (SensorReading reading : items) {
            copies.add(copyReading(reading));
        }
        copies.sort(Comparator.comparingLong(SensorReading::getTimestamp));
        return copies;
    }

    public synchronized SensorReading getSensorReadingById(String sensorId, String readingId) {
        ensureSensorExists(sensorId);
        List<SensorReading> items = readingsBySensorId.get(sensorId);
        if (items == null) {
            throw new ResourceNotFoundException("Reading with ID " + readingId + " was not found for sensor " + sensorId + ".");
        }

        for (SensorReading reading : items) {
            if (reading.getId().equals(readingId)) {
                return copyReading(reading);
            }
        }

        throw new ResourceNotFoundException("Reading with ID " + readingId + " was not found for sensor " + sensorId + ".");
    }

    public synchronized SensorReading addSensorReading(String sensorId, SensorReading reading) {
        Sensor sensor = sensors.get(sensorId);
        if (sensor == null) {
            throw new ResourceNotFoundException("Sensor with ID " + sensorId + " was not found.");
        }

        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException("Sensor " + sensorId + " is in MAINTENANCE mode and cannot accept new readings.");
        }

        SensorReading newReading = prepareReading(reading);

        List<SensorReading> history = readingsBySensorId.get(sensorId);
        if (history == null) {
            history = new ArrayList<>();
            readingsBySensorId.put(sensorId, history);
        }

        ensureUniqueReadingId(history, newReading.getId());

        history.add(newReading);
        sensor.setCurrentValue(newReading.getValue());

        return copyReading(newReading);
    }

    public synchronized void triggerUnexpectedFailure() {
        throw new NullPointerException("Simulated failure used to verify the global Throwable mapper.");
    }

    private void ensureUniqueReadingId(List<SensorReading> history, String id) {
        for (SensorReading reading : history) {
            if (reading.getId().equals(id)) {
                throw new DuplicateResourceException("Reading with ID " + id + " already exists for this sensor.");
            }
        }
    }

    private void ensureSensorExists(String sensorId) {
        if (!sensors.containsKey(sensorId)) {
            throw new ResourceNotFoundException("Sensor with ID " + sensorId + " was not found.");
        }
    }

    private SensorReading prepareReading(SensorReading reading) {
        if (reading == null) {
            throw new IllegalArgumentException("Request body is required.");
        }

        String id = reading.getId();
        if (id == null || id.trim().isEmpty()) {
            id = UUID.randomUUID().toString();
        }

        long timestamp = reading.getTimestamp() <= 0 ? System.currentTimeMillis() : reading.getTimestamp();

        return new SensorReading(id.trim(), timestamp, reading.getValue());
    }

    private void validateRoom(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("Request body is required.");
        }
        if (room.getId() == null || room.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("Room id is required.");
        }
        if (room.getName() == null || room.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Room name is required.");
        }
        if (room.getCapacity() < 0) {
            throw new IllegalArgumentException("Room capacity cannot be negative.");
        }
    }

    private void validateSensor(Sensor sensor) {
        if (sensor == null) {
            throw new IllegalArgumentException("Request body is required.");
        }
        if (sensor.getId() == null || sensor.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("Sensor id is required.");
        }
        if (sensor.getType() == null || sensor.getType().trim().isEmpty()) {
            throw new IllegalArgumentException("Sensor type is required.");
        }
        if (sensor.getRoomId() == null || sensor.getRoomId().trim().isEmpty()) {
            throw new IllegalArgumentException("roomId is required.");
        }

        normalizeStatus(sensor.getStatus());
    }

    private String normalizeStatus(String status) {
        String resolvedStatus = (status == null || status.trim().isEmpty()) ? "ACTIVE" : status.trim().toUpperCase();
        if (!"ACTIVE".equals(resolvedStatus) && !"MAINTENANCE".equals(resolvedStatus) && !"OFFLINE".equals(resolvedStatus)) {
            throw new IllegalArgumentException("Sensor status must be ACTIVE, MAINTENANCE, or OFFLINE.");
        }
        return resolvedStatus;
    }

    private Room copyRoom(Room room) {
        return new Room(room.getId(), room.getName(), room.getCapacity(), room.getSensorIds());
    }

    private Sensor copySensor(Sensor sensor) {
        return new Sensor(sensor.getId(), sensor.getType(), sensor.getStatus(), sensor.getCurrentValue(), sensor.getRoomId());
    }

    private SensorReading copyReading(SensorReading reading) {
        return new SensorReading(reading.getId(), reading.getTimestamp(), reading.getValue());
    }

    private void seedData() {
        Room libraryRoom = new Room("LIB-301", "Library Quiet Study", 40);
        Room labRoom = new Room("ENG-102", "Engineering Sensor Lab", 24);
        Room emptyRoom = new Room("HUM-201", "Humanities Seminar Room", 30);

        rooms.put(libraryRoom.getId(), libraryRoom);
        rooms.put(labRoom.getId(), labRoom);
        rooms.put(emptyRoom.getId(), emptyRoom);

        Sensor co2Sensor = new Sensor("CO2-001", "CO2", "ACTIVE", 421.5, libraryRoom.getId());
        Sensor tempSensor = new Sensor("TEMP-001", "Temperature", "MAINTENANCE", 22.4, labRoom.getId());

        sensors.put(co2Sensor.getId(), co2Sensor);
        sensors.put(tempSensor.getId(), tempSensor);

        libraryRoom.getSensorIds().add(co2Sensor.getId());
        labRoom.getSensorIds().add(tempSensor.getId());

        List<SensorReading> co2Readings = new ArrayList<>();
        co2Readings.add(new SensorReading(UUID.randomUUID().toString(), System.currentTimeMillis() - 600000, 418.9));
        co2Readings.add(new SensorReading(UUID.randomUUID().toString(), System.currentTimeMillis() - 300000, 421.5));
        readingsBySensorId.put(co2Sensor.getId(), co2Readings);

        List<SensorReading> tempReadings = new ArrayList<>();
        tempReadings.add(new SensorReading(UUID.randomUUID().toString(), System.currentTimeMillis() - 900000, 22.4));
        readingsBySensorId.put(tempSensor.getId(), tempReadings);
    }
}
