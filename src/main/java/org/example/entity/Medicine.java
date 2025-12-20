package org.example.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class Medicine extends Entityy {
    private String name;
    private String description;
    private String activeSubstance;
    private String form;
    private boolean requiresPrescription;
    private Long createdByUserId;
    private Long updatedByUserId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Override
    public String toString() {
        return String.format(
                "Medicine{id=%d, name='%s', description='%s', activeSubstance=%s, form=%s, requiresPrescription=%s, " +
                        "createdByUserId=%d, updatedByUserId=%d,createdAt=%s, updatedAt=%s}",
                getId(), name, description, activeSubstance, form, requiresPrescription,
                createdByUserId,updatedByUserId, createdAt, updatedAt
        );
    }
}
