package org.botnicholas.projects.rediscache.repository;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.botnicholas.projects.rediscache.repository.model.Car;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * This is a mock repository with mocked data.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CarsRepository {
    private final ObjectMapper mapper;
    private final ConcurrentHashMap<UUID, Car> carsStorage = new ConcurrentHashMap<>();

    @PostConstruct
    public void postConstruct() {
        log.info("Initializing cars repository with mocked cars data.");
        carsStorage.putAll(Stream.of(
                Car.builder()
                        .id(UUID.randomUUID())
                        .name("Car I")
                        .year(2020)
                        .build(),
                Car.builder()
                        .id(UUID.randomUUID())
                        .name("Car II")
                        .year(2021)
                        .build(),
                Car.builder()
                        .id(UUID.randomUUID())
                        .name("Car III")
                        .year(2022)
                        .build()
        ).collect(Collectors.toMap(Car::getId, Function.identity())));
    }

    public List<Car> findAll() {
        log.info("FindAll method's called... Returning all the cars stored in the repository");
        return carsStorage.values().stream().toList();
    }

    public Car findById(final UUID id) {
        log.info("FindById method's called... Returning car with id {}", id);
        return carsStorage.computeIfAbsent(id, (cId) -> {
            throw new RuntimeException("Car with id " + cId + " wasn't found!");
        });
    }

    public Car save(final Car car) {
        log.info("Save method's called... Saving car {}", mapper.writeValueAsString(car));
        car.setId(UUID.randomUUID());
        carsStorage.put(car.getId(), car);
        return car;
    }

    public Car update(final UUID id, final Car car) {
        log.info("Update method's called... Updating {} car {}", id, mapper.writeValueAsString(car));
        car.setId(id);
        carsStorage.put(id, car);
        return car;
    }

    public void deleteById(final UUID id) {
        log.info("DeleteById method's called... Deleting car with id {}", id);
        carsStorage.remove(id);
    }
}
