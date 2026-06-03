package org.botnicholas.projects.rediscache.services;

import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import org.botnicholas.projects.rediscache.config.CachingProps;
import org.botnicholas.projects.rediscache.repository.model.Car;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

//We can create multiple RedisTemplate-s for different objects like this:
/**
 * @Bean
 * public RedisTemplate<String, Car> carRedisTemplate(RedisConnectionFactory factory) {
 *     return redisTemplate(factory, Car.class);
 * }
 *
 * @Bean
 * public RedisTemplate<String, User> userRedisTemplate(RedisConnectionFactory factory) {
 *     return redisTemplate(factory, User.class);
 * }
 *
 * private <T> RedisTemplate<String, T> redisTemplate(
 *         RedisConnectionFactory factory,
 *         Class<T> type
 * ) {
 *     RedisTemplate<String, T> template = new RedisTemplate<>();
 *
 *     template.setConnectionFactory(factory);
 *     template.setKeySerializer(new StringRedisSerializer());
 *     template.setValueSerializer(new JacksonJsonRedisSerializer<>(type));
 *
 *     template.setHashKeySerializer(new StringRedisSerializer());
 *     template.setHashValueSerializer(new JacksonJsonRedisSerializer<>(type));
 *
 *     template.afterPropertiesSet();
 *
 *     return template;
 * }
 */
// And then inject needed redis templates by @Qualifier("beanName")

// But this can become inconvenient when we have many types. Instead we can have one generic RedisTemplate<String, String> and just handle serialization manually.
//This is the most controllable approach.
@Service
@RequiredArgsConstructor
public class CarsRedisCacheService {
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper mapper;
    private final CachingProps props;

    private static final String AREA = "m-cars";
    private static final String LIST_AREA = "m-cars-all";
    private static final String LIST_AREA_KEY = "SimpleKey";
    private static final String KEY_FORMAT = "%s::%s";

    private static String getKey(final UUID id) {
        return KEY_FORMAT.formatted(AREA, id);
    }

    private static String getListKey() {
        return KEY_FORMAT.formatted(LIST_AREA, LIST_AREA_KEY);
    }

    public void saveList(final List<Car> cars) {
        redisTemplate.opsForValue().set(getListKey(), mapper.writeValueAsString(cars), Duration.ofMinutes(props.getTtl()));
    }

    public List<Car> getList() {
        String json = redisTemplate.opsForValue().get(getListKey());
        if (StringUtils.isBlank(json)) {
            return null;
        }
        return mapper.readValue(json, new TypeReference<List<Car>>() {});
    }

    public boolean deleteList() {
        return redisTemplate.delete(getListKey());
    }

    public void save(final Car car) {
        redisTemplate.opsForValue().set(getKey(car.getId()), mapper.writeValueAsString(car), Duration.ofMinutes(props.getTtl()));
    }

    public Car get(final UUID id) {
        String json = redisTemplate.opsForValue().get(getKey(id));
        if (StringUtils.isBlank(json)) {
            return null;
        }
        return mapper.readValue(json, Car.class);
    }

    public boolean delete(final UUID id) {
        return redisTemplate.delete(getKey(id));
    }
}
