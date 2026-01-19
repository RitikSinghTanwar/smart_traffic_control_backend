package org.SmartEmergencyTrafficControl.controller;

import org.SmartEmergencyTrafficControl.model.Location;
import org.SmartEmergencyTrafficControl.model.SignalStatus;
import org.SmartEmergencyTrafficControl.model.TrafficLight;
import org.SmartEmergencyTrafficControl.service.TrafficService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class TrafficController {

    @Autowired
    private TrafficService trafficService;

    // --- Existing APIs ---

    // To update ambulance location:
    @PostMapping("/ambulance/location")
    public void updateAmbulanceLocation(@RequestBody Location location) {
        trafficService.updateAmbulanceLocation(location);
    }

    // To get signal status:
    @GetMapping("/signal/status")
    public SignalStatus getSignalStatus() {
        return trafficService.getSignalStatus();
    }

    // --- New APIs ---

    // Gives the list of traffic lights:
    @GetMapping("/traffic-lights")
    public List<TrafficLight> getAllTrafficLights() {
        return trafficService.getAllTrafficLights();
    }

    // To add new Traffic light:
    @PostMapping("/traffic-lights")
    public TrafficLight addTrafficLight(@RequestBody TrafficLight light) {
        return trafficService.addTrafficLight(light);
    }

    // To set traffic density:
    @PostMapping("/traffic/config")
    public void setTrafficDensity(@RequestBody Map<String, String> config) {
        // Expects JSON: { "density": "HIGH" } or { "density": "LOW" }
        String density = config.get("density");
        trafficService.setTrafficDensity(density);
    }
}