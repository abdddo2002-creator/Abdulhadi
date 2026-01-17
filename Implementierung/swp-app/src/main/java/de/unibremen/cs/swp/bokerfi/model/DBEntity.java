package de.unibremen.cs.swp.bokerfi.model;

import io.hypersistence.tsid.TSID;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.EqualsAndHashCode;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class DBEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    protected Long id; // Interner Primärschlüssel für das DBMS

    @EqualsAndHashCode.Include
    @Column(nullable = false, unique = true)
    protected Long uuid = TSID.Factory.getTsid().toLong(); // Eindeutige ID für Java/Logik

    @Version
    protected Long version;  // Versionsnummer für Optimistic Locking
}