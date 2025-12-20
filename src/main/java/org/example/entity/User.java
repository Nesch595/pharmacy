package org.example.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class User extends Entityy {
    private String login;
    private String passwordHash;
    private String fullName;
    private Role role;
    private Long pharmacyId;
    private LocalDateTime createdAt;

    @Override
    public String toString() {
        return String.format(
                "User{id=%d, login='%s', fullName='%s', role=%s, pharmacyId=%d, createdAt=%s}",
                getId(), login, fullName, role, pharmacyId, createdAt
        );
    }
}
