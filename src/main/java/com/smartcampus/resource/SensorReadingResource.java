package com.smartcampus.resource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import com.smartcampus.repository.DataStore;

// Note: No @Path at the class level because this is a sub-resource returned by SensorResource
public class SensorReadingResource {

    private String sensorId;
    private Map<String, Sensor> sensors = DataStore.getInstance().getSensors();
    private Map<String, List<SensorReading>> allReadings = DataStore.getInstance().getReadings();

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSensorReadings() {
        if (!sensors.containsKey(sensorId)) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Sensor not found.\"}")
                    .build();
        }
        
        List<SensorReading> history = allReadings.getOrDefault(sensorId, new ArrayList<>());
        return Response.ok(history).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading reading) {
        if (!sensors.containsKey(sensorId)) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Sensor not found.\"}")
                    .build();
        }
        
        Sensor sensor = sensors.get(sensorId);
        
        // Validation: Sensor must not be in MAINTENANCE or OFFLINE
        // Day 5 will map this to SensorUnavailableException (403 Forbidden)
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus()) || "OFFLINE".equalsIgnoreCase(sensor.getStatus())) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\": \"Sensor is currently unavailable or in maintenance mode.\"}")
                    .build();
        }
        
        // Ensure ID and timestamp exist
        if (reading.getId() == null || reading.getId().trim().isEmpty()) {
            reading.setId(UUID.randomUUID().toString());
        }
        if (reading.getTimestamp() == 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }

        // Side Effect: Update the sensor's currentValue
        sensor.setCurrentValue(reading.getValue());
        
        // Save the reading history
        allReadings.putIfAbsent(sensorId, new ArrayList<>());
        allReadings.get(sensorId).add(reading);
        
        return Response.status(Response.Status.CREATED).entity(reading).build();
    }
}
