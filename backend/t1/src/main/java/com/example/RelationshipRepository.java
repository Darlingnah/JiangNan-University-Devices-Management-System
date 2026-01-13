package com.example;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
public interface RelationshipRepository extends JpaRepository<Relationship, Long>{
    boolean existsByUsername(String username);
    List<Relationship> findByLeaderId(Long id);
}
