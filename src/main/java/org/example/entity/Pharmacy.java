package org.example.entity;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Pharmacy extends Entityy {
    private String name;
    private String address;

    @Override
    public String toString() {
        return String.format(
                "Pharmacy{id=%d, name='%s', address='%s'}",
                getId(), name, address
        );
    }
}
