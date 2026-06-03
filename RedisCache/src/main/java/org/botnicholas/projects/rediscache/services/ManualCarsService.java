package org.botnicholas.projects.rediscache.services;

import lombok.RequiredArgsConstructor;
import org.botnicholas.projects.rediscache.repository.CarsRepository;
import org.botnicholas.projects.rediscache.repository.model.Car;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ManualCarsService {
    private final CarsRedisCacheService cacheService;
    private final CarsRepository repository;

    public List<Car> getAllCars() {
        //again, if you cache this list you need to delete it in post, update and delete.
        //this is useful only for dictionary data
//        List<Car> cars = cacheService.getList();
//
//        if (cars == null) {
//            cars = repository.findAll();
//            cacheService.saveList(cars);
//        }

        List<Car> cars = repository.findAll();

        return cars;
    }

    public Car getById(final UUID id) {
        Car car = cacheService.get(id);
        if (car == null) {
            car = repository.findById(id);
            cacheService.save(car);
        }
        return car;
    }

    public Car save(final Car car) {
        Car savedCar = repository.save(car);
        //here we need to update the cache
        cacheService.save(savedCar);
        //if you cache the find all result, you need to clean it up like this:
//        cacheService.deleteList();

        return savedCar;
    }

    public Car update(final UUID id, final Car car){
        Car storedCar = repository.findById(id);

        if (car.getName() != null) {
            storedCar.setName(car.getName());
        }

        if (car.getYear() != null) {
            storedCar.setYear(car.getYear());
        }

        storedCar = repository.update(id, storedCar);

        //here we need to update the cache
        cacheService.save(storedCar);
        //if you cache the find all result, you need to clean it up like this:
//        cacheService.deleteList();

        return storedCar;
    }

    public Car replace(final UUID id, final Car car){
        Car storedCar = repository.update(id, car);

        //here we need to update the cache
        cacheService.save(storedCar);
        //if you cache the find all result, you need to clean it up like this:
//        cacheService.deleteList();

        return storedCar;
    }

    public void delete(final UUID id) {
        repository.deleteById(id);

        //here we need to delete the entity from cache...
        cacheService.delete(id);
        //if you cache the find all result, you need to clean it up like this:
//        cacheService.deleteList();
    }
}
