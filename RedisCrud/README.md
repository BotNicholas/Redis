# What is it about?

In this project I tried out Spring & Redis for CRUD operations with both:
* Spring Data variant (Entity (Redis Hash structure) and Repository)
* RedisTemplate for manual control

In redis we can store values as:
1. String
   key -> JSON/object bytes
```java
redisTemplate.opsForValue().set("user:123", userDto);
UserDto user = (UserDto) redisTemplate.opsForValue().get("user:123"); 
```
2. Hash
   key -> field/value map
```java
    redisTemplate.opsForHash().put("user:123", "email", "a@b.com");
Object email = redisTemplate.opsForHash().get("user:123", "email");
```
3. List
   key -> ordered list
```java
redisTemplate.opsForList().rightPush("user:123:notifications", notification);
```
4. Set
   key -> unique values
```java
redisTemplate.opsForSet().add("user:123:roles", "ADMIN", "USER");
```
5. Sorted Set
   key -> value + score
```java
redisTemplate.opsForZSet().add("leaderboard", "user123", 1500);
```
6. Stream
   key -> append-only events
```java
redisTemplate.opsForStream().add("events", Map.of("type", "USER_CREATED"));
```

---
We can save values to redis via RedisTemplate (manual and controllable way), RedisRepository + @RedisHash, Spring Cache