package com.street.pong.model.abstract_entities;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
import java.util.UUID;

@NoArgsConstructor
@MappedSuperclass
@Getter
@Setter
public abstract class UuidEntity {

    @Id
    @GeneratedValue
    @JdbcTypeCode(Types.CHAR)
    @Column(name = "uuid", updatable = false, nullable = false, length = 36)
    private UUID uuid;
}