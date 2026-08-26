package com.novaxis.lab.domain.repository;

import com.novaxis.lab.domain.model.DomainEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DomainRepository extends JpaRepository<DomainEntity, Long> {

    Optional<DomainEntity> findByName(String name);
}
