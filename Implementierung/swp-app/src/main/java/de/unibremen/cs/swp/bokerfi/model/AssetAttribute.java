package de.unibremen.cs.swp.bokerfi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class AssetAttribute extends DBEntity {

    @jakarta.persistence.Column(name = "attribute_key")
    private String key;

    @jakarta.persistence.Column(name = "attribute_value")
    private String value;

    @ManyToOne
    private Asset asset;
}
