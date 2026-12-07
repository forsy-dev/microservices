package com.illiakiiko.microservices.repository;

import com.illiakiiko.microservices.entity.Resource;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResourceRepository extends JpaRepository<Resource, Long> {
}
