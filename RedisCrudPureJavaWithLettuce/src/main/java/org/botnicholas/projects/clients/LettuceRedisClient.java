package org.botnicholas.projects.clients;

import io.lettuce.core.*;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.sync.RedisCommands;

import java.time.Duration;
import java.util.*;

public class LettuceRedisClient {
    private static final String KEYS_KEY = "redis-crud:keys";
    private final RedisClient client;
    private final Duration ttl;
    private StatefulRedisConnection<String, String> connection;
    private RedisCommands<String, String> commands;

    public LettuceRedisClient(final String username, final String password, final String host, final int port, final Duration ttl) {
        RedisURI uri = RedisURI.builder()
                .withHost(host)
                .withPort(port)
                .withAuthentication(username, password)
                .build();
        this.client = RedisClient.create(uri);
        this.ttl = ttl;
    }

    // CREATE/UPDATE
    public String save(final String key,
                       final String value) {
        String result = commands().set(key, value, SetArgs.Builder.ex(ttl));
        //OR
//        String result = commands().set(key, value);
//        commands().expire(key, ttl);
        commands().sadd(KEYS_KEY, key);
        return result;
    }

    // GET
    public String read(final String key) {
        return commands().get(key);
    }

    // GET ALL for domain
    public Map<String, String> readAll() {
        // This is slow, since it reads all the records
//        Map<String, String> result = new HashMap<>();
//
//        List<String> keys = Objects.requireNonNull(commands, "Connection is not opened!").keys("*");
//        for(String key : keys) {
//            result.put(key, Objects.requireNonNull(commands, "Connection is not opened!").get(key));
//        }
//
//        return result;

        // This one is better
//        Map<String, String> result = new HashMap<>();
//
//        KeyScanCursor<String> cursor = Objects.requireNonNull(commands, "Connection is not opened!").scan();
//        List<String> keys = cursor.getKeys();
//
//        for(String key : keys) {
//            result.put(key, Objects.requireNonNull(commands, "Connection is not opened!").get(key));
//        }
//
//        return result;

        // This one is the best
        Map<String, String> result = new HashMap<>();

        Set<String> keys = commands().smembers(KEYS_KEY);

        for(String key : keys) {
            String value = commands().get(key);

            if(value == null) {
                commands().srem(KEYS_KEY, key); //removing the key if the ttl expired
                continue;
            }

            result.put(key, value);
        }

        return result;
    }

    // EXISTS
    public boolean exists(final String key) {
        return commands().exists(key) > 0;
    }

    // DELETE
    public Long delete(final String key) {
        Long result = commands().del(key);
        commands().srem(KEYS_KEY, key);
        return result;
    }

    private RedisCommands<String, String> commands() {
        return Objects.requireNonNull(commands, "Connection is not opened!");
    }

    public void openConnection() {
        if (connection != null && connection.isOpen()) {
            return;
        }

        this.connection = client.connect();
        this.commands  = connection.sync();
    }

    public void shutdown() {
        if (this.connection != null) {
            this.connection.close();
        }
        this.client.shutdown();
    }
}
