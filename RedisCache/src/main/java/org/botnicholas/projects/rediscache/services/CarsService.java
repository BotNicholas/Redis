package org.botnicholas.projects.rediscache.services;

import lombok.RequiredArgsConstructor;
import org.botnicholas.projects.rediscache.repository.CarsRepository;
import org.botnicholas.projects.rediscache.repository.model.Car;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CarsService {
    /**
     * @Cacheable
     * Retrieves data from cache if present.
     * Otherwise executes the method and caches the result.
     * If the value is present in the cache, the method is skipped.
     *
     * @CachePut
     * Always executes the method and stores/updates its result in the cache.
     *
     * @CacheEvict
     * Removes value(s) from the cache.
     *
     * @Caching
     * Allows combining multiple cache operations
     * (@Cacheable, @CachePut, @CacheEvict)
     * on a single method.
     */

    private final CarsRepository repository;

    // We should cache it only if it's "dictionary" - data that's changed rarely.
    // Like this
//    @Cacheable(value = "cars-all")
    // But if we do this way we need to clean up the list on save/update/delete
    // Also be careful - since this is a separate area configuration for cars wont be applied here.
    // Since we have .cacheDefaults(configFor(Object.class)) in our manager this object will be deserialized to ArrayList of LinkedHashMap. This will work, because Java verifies only the List type, but not the generic type. If you disable it you will have an error, because default JdkSerializationRedisSerializer will be used (it requires all the objects to implement Serializable...
    // You have to add separate configuration for cars-all to deserialize it correctly...
    // Also you need a separate wrapper for this, because it's not that easy to create a configuration for List<Car>...
    //
    // In Redis we will have JSON array like this[{"id":"404b4c7f-eecf-48f7-9e05-634d5ff60932","name":"Car III","year":2022}, ...] under cars-all::SimpleKey record.
    public List<Car> getAllCars() {
        return repository.findAll();
    }

    // This one should be cached
    //this cars is a logical area. Keys will be generated in this area like cars::12345
    //also this will be used to find redis config from the config manager
    @Cacheable(value = "cars", key = "#id") // This will generate a key like this cars::12345
    public Car getById(final UUID id) {
        return repository.findById(id);
    }

    //This is save endpoint, and usually it's not cached.
    //However you can cache the data like this
    @CachePut(value = "cars", key = "#result.id")
    //This is useful for getById endpoint - here we set this value in cache, and next time get by id is executed it's got from the cache
    // IF YOU USED caching ON GET ALL ENDPOINT YOU NEED TO CLEAN IT LIKE THIS:
//    @Caching(
//            put = {
//                    @CachePut(value = "cars", key = "#result.id") // in case you want to update cache after save. It cam be skipped
//            },
//            evict = {
//                    @CacheEvict(value = "cars-all", allEntries = true) // this one is needed.
//            }
//    )
    //PLEASE NOTE THAT IF YOU'RE USING @Caching YOU HAVE TO REMOVE THE @CachePut annotation, since its logic is specified in @Caching.
    public Car save(final Car car) {
        return repository.save(car);
    }

    //This one should update the cached value or store it in cache
    // IF YOU USED caching ON GET ALL ENDPOINT YOU NEED TO CLEAN IT LIKE IN CASE OF save METHOD!!
    @CachePut(value = "cars", key = "#result.id"/*"#id"*/)
    public Car update(final UUID id, final Car car){
        Car storedCar = repository.findById(id);

        if (car.getName() != null) {
            storedCar.setName(car.getName());
        }

        if (car.getYear() != null) {
            storedCar.setYear(car.getYear());
        }

        return repository.update(id, storedCar);
    }

    //This one should update the cached value or store it in cache as well
    // IF YOU USED caching ON GET ALL ENDPOINT YOU NEED TO CLEAN IT LIKE IN CASE OF save METHOD!!
    @CachePut(value = "cars", key = "#result.id"/*"#id"*/)
    public Car replace(final UUID id, final Car car){
        return repository.update(id, car);
    }

    //This should remove the value from cache
    // IF YOU USED caching ON GET ALL ENDPOINT YOU NEED TO CLEAN IT LIKE IN CASE OF save METHOD!!
    @CacheEvict(value = "cars", key = "#id")
    public Car delete(final UUID id) {
        Car car = repository.findById(id);
        repository.deleteById(car.getId());
        return car;
    }
}
