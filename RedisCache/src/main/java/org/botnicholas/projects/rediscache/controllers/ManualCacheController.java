package org.botnicholas.projects.rediscache.controllers;

import lombok.RequiredArgsConstructor;
import org.botnicholas.projects.rediscache.repository.model.Car;
import org.botnicholas.projects.rediscache.services.CarsService;
import org.botnicholas.projects.rediscache.services.ManualCarsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/manual/caching")
public class ManualCacheController {
    private final ManualCarsService carsService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Car>> getAll() {
        return ResponseEntity.ok(carsService.getAllCars());
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Car> getAll(@PathVariable final UUID id) {
        return ResponseEntity.ok(carsService.getById(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Car> saveCar(@RequestBody final Car car) {
        return ResponseEntity.status(HttpStatus.CREATED).body(carsService.save(car));
    }

    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Car> updateCar(@PathVariable final UUID id,
                                       @RequestBody final Car car) {
        return ResponseEntity.ok(carsService.update(id, car));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Car> replaceCar(@PathVariable final UUID id,
                                          @RequestBody final Car car) {
        return ResponseEntity.ok(carsService.replace(id, car));
    }

    @DeleteMapping(value = "/{id}")
    public ResponseEntity<Void> delete(@PathVariable final UUID id) {
        carsService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
