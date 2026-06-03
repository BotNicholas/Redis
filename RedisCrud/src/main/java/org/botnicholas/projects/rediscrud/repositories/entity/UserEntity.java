package org.botnicholas.projects.rediscrud.repositories.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@RedisHash("user") //Equivalent of @Entity in Spring. This is the most closest by the sense structure. It's similar to a map.
//this value in conjunction with @Id will create a key like this user:123
public class UserEntity {
    @Id
    private String id;
    private String username;
    private String email;
}
