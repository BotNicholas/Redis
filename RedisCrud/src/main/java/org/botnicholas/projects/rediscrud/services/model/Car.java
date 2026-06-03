package org.botnicholas.projects.rediscrud.services.model;

import lombok.*;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Car {
    private UUID id;
    private String name;
    private Integer year;
}
