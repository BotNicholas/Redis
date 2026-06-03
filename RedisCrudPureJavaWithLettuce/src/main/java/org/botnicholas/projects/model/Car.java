package org.botnicholas.projects.model;

import lombok.*;

import java.util.UUID;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Car {
    private UUID id;
    private String name;
    private int year;
}
