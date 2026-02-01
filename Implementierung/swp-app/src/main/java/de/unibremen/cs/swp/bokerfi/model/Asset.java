package de.unibremen.cs.swp.bokerfi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@jakarta.persistence.Table(name = "assets")
public class Asset extends DBEntity {

    private String name;

    @jakarta.persistence.Column(unique = true)
    private String inventoryNumber;

    private java.time.LocalDate purchaseDate;

    private java.time.LocalDate warrantyEnd;

    @jakarta.persistence.Column(name = "asset_condition")
    private String condition;

    @jakarta.persistence.OneToMany(mappedBy = "asset", cascade = jakarta.persistence.CascadeType.ALL)
    private java.util.List<AssetAttribute> attributes;

    @ManyToOne
    private AssetType assetType;

    @ManyToOne
    private Location location;

    @Enumerated(EnumType.STRING)
    private AssetStatus status;

    @ManyToOne
    private Person assignee;
}
