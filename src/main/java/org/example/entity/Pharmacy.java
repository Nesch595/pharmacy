package org.example.entity;

public class Pharmacy extends Entity{
    private String name;
    private String address;

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return String.format(
                "Pharmacy{id=%d, name='%s', address='%s'}",
                getId(), name, address
        );
    }
}
