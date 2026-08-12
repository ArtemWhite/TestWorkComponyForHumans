package org.example.entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record BirthDay (LocalDate birthDate) implements Serializable {
    public long getAge()
    {
        return ChronoUnit.YEARS.between(birthDate, LocalDate.now());
    }
}
