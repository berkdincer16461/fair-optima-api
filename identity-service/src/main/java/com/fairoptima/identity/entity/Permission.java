package com.fairoptima.identity.entity;

import jakarta.persistence.*;

/** Tek bir işlem izni, ör. "reservation:write". JWT'de scope olarak taşınır. */
@Entity
@Table(name = "permissions")
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;

    protected Permission() {}

    public Permission(String name) { this.name = name; }

    public Long getId() { return id; }
    public String getName() { return name; }
}
