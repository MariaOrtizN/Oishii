package com.oishii.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

/**
 * Contrato base para repositorios de Spring Data JPA con soporte de borrado lógico.
 *
 * <p>TODO: restringir {@code <T extends EntidadBase>} cuando se fusione la entidad
 * base del modelo.</p>
 *
 * @param <T> tipo de entidad gestionada
 */
@NoRepositoryBean
public interface GenericDAO<T> extends JpaRepository<T, Long> {

    /**
     * Recupera las entidades activas según el borrado lógico.
     *
     * @return lista de entidades activas
     */
    List<T> findByActivoTrue();

    /**
     * Marca una entidad como inactiva sin eliminar su registro físico.
     *
     * @param id identificador de la entidad
     */
    void desactivar(Long id);
}
