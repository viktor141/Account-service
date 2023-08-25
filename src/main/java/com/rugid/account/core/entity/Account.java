package com.rugid.account.core.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.Hibernate;
import org.hibernate.annotations.BatchSize;
import org.springframework.lang.Nullable;

import java.net.URL;
import java.util.Date;
import java.util.Objects;

@Getter
@Setter

@NoArgsConstructor
@AllArgsConstructor
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Builder
@BatchSize(size = 20)
public class Account extends AbstractEntity<Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    protected String phoneNumber;
    protected String name, surname;
    @Enumerated(EnumType.STRING)
    protected Status status;
    @Nullable
    protected String email;
    @Nullable
    protected String about;
    @Nullable
    protected URL profilePicture;
    @Temporal(TemporalType.TIMESTAMP)
    protected Date dateOfBirth;


    public Account(Long id, String phoneNumber) {
        this.id = id;
        this.phoneNumber = phoneNumber;
    }

    public Account(String phoneNumber, String name, Status status) {
        this.phoneNumber = phoneNumber;
        this.name = name;
        this.status = status;
    }

    public Account(String phoneNumber, Status status) {
        this.phoneNumber = phoneNumber;
        this.status = status;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Account account = (Account) o;
        return getId() != null && Objects.equals(getId(), account.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}