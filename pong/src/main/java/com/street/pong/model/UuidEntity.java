package com.street.pong.model;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
import java.util.UUID;

@NoArgsConstructor
@MappedSuperclass
@Getter
public abstract class UuidEntity {

    @Id
    @JdbcTypeCode(Types.CHAR)
    @Column(name = "uuid", updatable = false, nullable = false, length = 36)
    private UUID uuid;

    @PrePersist
    private void gerarUuid() {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }
    }
}
