package de.unibremen.cs.swp.bokerfi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Location extends DBEntity {

    @Column(unique = true)
    private String name;
    @Column(nullable = false, unique = true)
    private String code;

    public String getCode() {
        return code;
    }
}
