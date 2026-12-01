package com.epam.rd.autocode.spring.project.repo;

import com.epam.rd.autocode.spring.project.model.BlockedClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BlockedClientRepository extends JpaRepository<BlockedClient, Long> {
    boolean existsByClientEmail(String email);
    void deleteByClientEmail(String email);

    @Query("select b.client.email from BlockedClient b")
    List<String> findAllBlockedEmails();
}
