package com.ashokit.usermanagementsystem.repository;

import com.ashokit.usermanagementsystem.entity.Counsellor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface CounsellorRepository extends JpaRepository<Counsellor, Long> {

    Optional<Counsellor> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    long countByStatusIgnoreCase(String status);

    long countByRoleIgnoreCase(String role);

    long countByCreatedAtAfter(LocalDateTime date);

    @Query("SELECT c FROM Counsellor c WHERE "
            + "(:search IS NULL OR :search = '' "
            + " OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) "
            + " OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%')) "
            + " OR c.phone LIKE CONCAT('%', :search, '%')) "
            + "AND (:status IS NULL OR :status = '' OR UPPER(c.status) = UPPER(:status)) "
            + "AND (:role IS NULL OR :role = '' OR UPPER(c.role) = UPPER(:role))")
    Page<Counsellor> search(@Param("search") String search,
                            @Param("status") String status,
                            @Param("role") String role,
                            Pageable pageable);
}
