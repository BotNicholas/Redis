package org.botnicholas.projects.rediscrud.controllers;

import lombok.RequiredArgsConstructor;
import org.botnicholas.projects.rediscrud.repositories.entity.UserEntity;
import org.botnicholas.projects.rediscrud.services.ManualCarService;
import org.botnicholas.projects.rediscrud.services.UserService;
import org.botnicholas.projects.rediscrud.services.model.Car;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/template")
@RequiredArgsConstructor
public class TemplateController {
    private final ManualCarService carService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Car>> getAllCars() {
        return ResponseEntity.ok(carService.findAll());
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Car> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(carService.findById(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Car> saveNewCar(@RequestBody Car car) {
        return ResponseEntity.ok(carService.saveCar(car));
    }

    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Car> updateCar(@PathVariable UUID id,
                                         @RequestBody Car car) {
        return ResponseEntity.ok(carService.updateCar(id, car));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Car> replaceCar(@PathVariable UUID id,
                                          @RequestBody Car car) {
        return ResponseEntity.ok(carService.replaceCar(id, car));
    }

    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deleteCar(@PathVariable UUID id) {
        carService.deleteCarById(id);
        return ResponseEntity.noContent().build();
    }
}
