package org.botnicholas.projects.rediscache.config;

import lombok.RequiredArgsConstructor;
import org.botnicholas.projects.rediscache.repository.model.Car;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Map;

// This one is needed for Automatic caching.
// For manual caching you use redis template => this is useless there.
@RequiredArgsConstructor
@Configuration
public class RedisCacheConfig {
    private final CachingProps props;

    //By default Redis serializes objects with standard Java Serialization API => Object must implement Serializable and will be stored as bytearray.
    //Instead we can use Jackson serialisation and this way object will be stored as json string.
//    @Bean
//    public RedisCacheConfiguration cacheConfiguration(final ObjectMapper mapper) {
//        return RedisCacheConfiguration.defaultCacheConfig()
//                .serializeValuesWith(
//                        RedisSerializationContext.SerializationPair.fromSerializer(new GenericJacksonJsonRedisSerializer(mapper))
//                );
//    }
    //However this will allow wringing objects as json, but reading them will be as LinkedHashMap.
    //This happens because Jackson doesn't know what type to deserialise to.
    //If we want to have correct deserialization logic we need custom serialisation logic for each type, tied to cacheName (objects logical area) ("cars", "users" etc.)
    //Since we can have multiple caching objects we need to have a manager, that will choose configuration by the cachingName (logical area):
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory factory) {
//        We can try to create a generic json serializer, but during the deserialization process it will return us LinkedHashMap. We can use enableUnsafeDefaultTyping but in production this is not good.
//        The best approach is to have configurations for each class...
//        GenericJacksonJsonRedisSerializer serializer =
//                GenericJacksonJsonRedisSerializer.builder()
//                        .enableUnsafeDefaultTyping() // this is not a good idea, because it will store type in value
//                        .enableSpringCacheNullValueSupport()
//                        .build();
//
//        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
//                .serializeKeysWith(
//                        RedisSerializationContext.SerializationPair
//                                .fromSerializer(new StringRedisSerializer())
//                )
//                .serializeValuesWith(
//                        RedisSerializationContext.SerializationPair
//                                .fromSerializer(serializer)
//                )
//                .entryTtl(Duration.ofMinutes(props.getTtl()))
//                .disableCachingNullValues();

        // Instead of using enableUnsafeDefaultTyping we can create configs for needed classes like this:
        RedisCacheConfiguration carsConfiguration = configFor(Car.class);
        //Add new configurations here...

        //Add new configurations for corresponding namespaces here...
        Map<String, RedisCacheConfiguration> configMap = Map.ofEntries(
                Map.entry("cars", carsConfiguration)
        );

        return RedisCacheManager.builder(factory)
                .cacheDefaults(configFor(Object.class))
                .withInitialCacheConfigurations(configMap)
                .build();
    }

    private <T> RedisCacheConfiguration configFor(final Class<T> type) {
        return RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(
                                new StringRedisSerializer()
                        )
                )
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(
                                new JacksonJsonRedisSerializer<T>(type)
                        )
                )
                .entryTtl(Duration.ofMinutes(props.getTtl()))
                .disableCachingNullValues();
    }
}
