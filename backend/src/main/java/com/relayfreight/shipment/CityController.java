package com.relayfreight.shipment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cities")
public class CityController {
    @GetMapping
    public ResponseEntity<?> list() {
        return ResponseEntity.ok(CityCoordinates.allCities());
    }
}
