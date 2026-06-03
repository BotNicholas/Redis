package org.botnicholas.projects;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.botnicholas.projects.clients.LettuceRedisClient;
import org.botnicholas.projects.config.ApplicationProps;
import org.botnicholas.projects.model.Car;

import java.time.Duration;
import java.util.UUID;

public class RedisCrudePureJavaWithLettuceApp {
    public static void main(final String[] args) throws JsonProcessingException {
        ApplicationProps appProps = new ApplicationProps();

        LettuceRedisClient client = new LettuceRedisClient(
                appProps.getAsString("redis.username"),
                appProps.getAsString("redis.password"),
                appProps.getAsString("redis.host"),
                Integer.parseInt(appProps.getAsString("redis.port")),
                Duration.ofMinutes(Long.parseLong(appProps.getAsString("redis.ttl"))));

        client.openConnection();

        System.out.println("READING");
        client.readAll().forEach((k, v) -> System.out.println("%s | %s".formatted(k, v)));

        System.out.println("CREATING STRING");
        client.save("test", "value");

        System.out.println("READING");
        client.readAll().forEach((k, v) -> System.out.println("%s | %s".formatted(k, v)));
        System.out.println(client.read("test"));

        System.out.println("UPDATING");
        client.save("test", "new value");

        System.out.println("READING");
        client.readAll().forEach((k, v) -> System.out.println("%s | %s".formatted(k, v)));
        System.out.println(client.read("test"));

        System.out.println("DELETING");
        client.delete("test");

        System.out.println("READING");
        client.readAll().forEach((k, v) -> System.out.println("%s | %s".formatted(k, v)));
        System.out.println(client.read("test"));

        System.out.println("SAVING INT");
        client.save("int", String.valueOf(10));
        System.out.println("READING INT");
        System.out.println(Integer.parseInt(client.read("int")));

        System.out.println("SAVING DOUBLE");
        client.save("double", String.valueOf(10.11));
        System.out.println("READING DOUBLE");
        System.out.println(Double.parseDouble(client.read("double")));

        System.out.println("SAVING BOOLEAN");
        client.save("boolean", "True");
        System.out.println("READING BOOLEAN");
        System.out.println(Boolean.parseBoolean(client.read("boolean")));

        System.out.println("SAVING OBJECT");
        ObjectMapper mapper = new ObjectMapper();
        Car car = Car.builder()
                .id(UUID.randomUUID())
                .name("test")
                .year(1004)
                .build();
        client.save("car:" + car.getId(), mapper.writeValueAsString(car));
        System.out.println("READING OBJECT");
        Car result = mapper.readValue(client.read("car:" + car.getId()), Car.class);
        System.out.println(result.getId());
        System.out.println(result.getName());
        System.out.println(result.getYear());

        client.shutdown();
    }
}
