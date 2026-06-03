package org.botnicholas.projects.rediscrud.services;

import lombok.RequiredArgsConstructor;
import org.botnicholas.projects.rediscrud.services.model.Car;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.*;

@Service
@RequiredArgsConstructor
//This is crud repository, thus we don't need the TTL (it's useful for caching). However here I used it to test it.
public class ManualCarService {
    private final ObjectMapper mapper;
    private final RedisTemplate<String, String> template;

    public List<Car> findAll() {
        List<Car> cars = new ArrayList<>();

        //slow. We can have a separate set of keys named "cars" or "car", for instance... This way we will read this set, instead of all the entries...
//        Set<String> keys = Optional.ofNullable(template.keys("car:*")).orElse(Collections.emptySet());
        Set<String> keys = Optional.ofNullable(template.opsForSet().members("cars")).orElse(Collections.emptySet()); // can be null. In this case we need empty set.
        for (String key : keys) {
            String json = template.opsForValue().get("car:" + key);

            if (json == null) {
                template.opsForSet().remove("cars", key); // cleaning stale index
                continue;
            }
            cars.add(mapper.readValue(json, Car.class));
        }

        return cars;
    }

    public Car findById(final UUID id) {
        return Optional.ofNullable(template.opsForValue().get("car:" + id)).map(c -> mapper.readValue(c, Car.class)).orElseThrow(() -> new RuntimeException("Car not found"));
    }

    public Car saveCar(final Car car) {
        car.setId(UUID.randomUUID());
        template.opsForValue().set("car:" + car.getId(), mapper.writeValueAsString(car), Duration.ofMinutes(10));
        template.opsForSet().add("cars", car.getId().toString());
        return car;
    }

    public Car updateCar(final UUID id, final Car car) {
        Car storedCar = Optional.ofNullable(template.opsForValue().get("car:" + id)).map(c -> mapper.readValue(c, Car.class)).orElseThrow(() -> new RuntimeException("Car not found"));

        if (car.getName() != null) {
            storedCar.setName(car.getName());
        }

        if (car.getYear() != null) {
            storedCar.setYear(car.getYear());
        }

        template.opsForValue().set("car:" + id, mapper.writeValueAsString(storedCar), Duration.ofMinutes(10));
        return storedCar;
    }

    public Car replaceCar(final UUID id, final Car car) {
        Optional.ofNullable(template.opsForValue().get("car:" + id)).map(c -> mapper.readValue(c, Car.class)).orElseThrow(() -> new RuntimeException("Car  not found"));

        car.setId(id);

        template.opsForValue().set("car:" + id, mapper.writeValueAsString(car), Duration.ofMinutes(10));
        return car;
    }

    public void deleteCarById(final UUID id) {
        template.delete("car:" + id);
        template.opsForSet().remove("cars", id.toString());
    }
}
