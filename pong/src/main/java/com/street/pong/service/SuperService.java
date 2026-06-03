package com.street.pong.service;

import com.street.pong.exception.RegistroNaoEncontradoException;
import com.street.pong.model.UuidEntity;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.io.Serializable;


@Transactional
@RequiredArgsConstructor
public abstract class SuperService<T extends UuidEntity, I extends Serializable, R extends JpaRepository<T, I>> {

    protected final R repository;

    public T save(T entidade) {
        return repository.save(entidade);
    }

    public T findById(I id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Registro não encontrado"));
    }

    public void delete(T entidade) {
        repository.delete(entidade);
    }
}

