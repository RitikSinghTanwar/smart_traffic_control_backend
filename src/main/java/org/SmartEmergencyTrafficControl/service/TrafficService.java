package org.SmartEmergencyTrafficControl.service;

import org.SmartEmergencyTrafficControl.model.Location;
import org.SmartEmergencyTrafficControl.model.SignalStatus;
import org.SmartEmergencyTrafficControl.model.TrafficLight;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TrafficService {

    private final List<TrafficLight> trafficLights = new ArrayList<>();
    private double thresholdDistanceMeters = 500.0; // Updated default to 500m as per requirements
    
    // Store the previous distance of the ambulance to each traffic light to determine direction
    private final Map<String, Double> previousDistances = new HashMap<>();

    public TrafficService() {
        // Initialize with the 10 specific traffic lights as per requirements
        addLight("1", "Traffic Light 1", 30.271591, 77.048158);
        addLight("2", "Traffic Light 2", 30.283862, 77.011309);
        addLight("3", "Traffic Light 3", 30.291569, 76.992308);
        addLight("4", "Traffic Light 4", 30.300504, 76.968724);
        addLight("5", "Traffic Light 5", 30.309300, 76.945782);
        addLight("6", "Traffic Light 6", 30.322277, 76.915564);
        addLight("7", "Traffic Light 7", 30.338161, 76.859195);
        addLight("8", "Traffic Light 8", 30.343690, 76.842566);
        addLight("9", "Traffic Light 9", 30.357726, 76.801523);
        addLight("10", "Traffic Light 10", 30.384731, 76.786134);
    }

    private void addLight(String id, String name, double lat, double lon) {
        trafficLights.add(new TrafficLight(id, name, new Location(lat, lon), SignalStatus.RED));
    }

    public void updateAmbulanceLocation(Location ambulanceLocation) {
        for (TrafficLight light : trafficLights) {
            double currentDistance = calculateDistance(ambulanceLocation, light.getLocation());
            Double prevDistance = previousDistances.getOrDefault(light.getId(), Double.MAX_VALUE);

            // Logic as per requirements:
            // If distance <= 500 meters -> Set traffic light status to GREEN
            // If distance > 500 meters -> Set traffic light status to RED
            
            // We also keep the "Approaching" logic to ensure it doesn't flicker, 
            // but the core requirement is strictly distance-based.
            // However, to prevent it from turning RED immediately as we pass (while still within 500m but moving away),
            // the requirement says "turn RED after it passes".
            // "After it passes" usually implies > 500m away OR moving away significantly.
            
            // Let's stick to the simpler requirement first:
            // "When ambulance approaches (within 300-500m) ... turn RED after it passes."
            
            if (currentDistance <= thresholdDistanceMeters) {
                // Within range
                
                // Optional: Add direction check if you want strict "approaching only" logic.
                // But the prompt says "When ambulance is within 500m: Traffic light turns GREEN".
                // It also says "After ambulance passes (>500m away): Traffic light turns back to RED".
                // So strictly speaking, if it's within 500m, it should be GREEN.
                
                if (light.getStatus() != SignalStatus.GREEN) {
                    light.setStatus(SignalStatus.GREEN);
                    System.out.println("Emergency! Ambulance within range of " + light.getName() + ". Distance: " + currentDistance + "m -> GREEN");
                }
            } else {
                // Outside range (> 500m)
                if (light.getStatus() == SignalStatus.GREEN) {
                    light.setStatus(SignalStatus.RED);
                    System.out.println("Ambulance passed/far from " + light.getName() + ". Distance: " + currentDistance + "m -> RED");
                }
            }

            // Update previous distance (kept for potential future use or debugging)
            previousDistances.put(light.getId(), currentDistance);
        }
    }

    public SignalStatus getSignalStatus() {
        return trafficLights.isEmpty() ? SignalStatus.RED : trafficLights.get(0).getStatus();
    }

    public List<TrafficLight> getAllTrafficLights() {
        return trafficLights;
    }

    public TrafficLight addTrafficLight(TrafficLight light) {
        if (light.getId() == null) {
            light.setId(UUID.randomUUID().toString());
        }
        if (light.getStatus() == null) {
            light.setStatus(SignalStatus.RED);
        }
        trafficLights.add(light);
        return light;
    }

    public void setTrafficDensity(String density) {
        if ("HIGH".equalsIgnoreCase(density)) {
            this.thresholdDistanceMeters = 500.0;
            System.out.println("Traffic Density set to HIGH. Threshold: 500m");
        } else {
            this.thresholdDistanceMeters = 300.0;
            System.out.println("Traffic Density set to LOW/NORMAL. Threshold: 300m");
        }
    }

    private double calculateDistance(Location loc1, Location loc2) {
        final int R = 6371; 
        double latDistance = Math.toRadians(loc2.getLatitude() - loc1.getLatitude());
        double lonDistance = Math.toRadians(loc2.getLongitude() - loc1.getLongitude());
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(loc1.getLatitude())) * Math.cos(Math.toRadians(loc2.getLatitude()))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c * 1000;
    }
}