package de.unibremen.cs.swp.bokerfi.model;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class AssetType extends DBEntity {

    private String name;
}
