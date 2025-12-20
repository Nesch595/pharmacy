package org.example.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class Sale extends Entityy {
    private Long pharmacistId;
    private Long clientId;
    private LocalDateTime saleDate;

    @Override
    public String toString() {
        return String.format(
                "Sale{id=%d, pharmacistId='%d', clientId='%d', saleDate=%s}",
                getId(), pharmacistId, clientId, saleDate
        );
    }
}
