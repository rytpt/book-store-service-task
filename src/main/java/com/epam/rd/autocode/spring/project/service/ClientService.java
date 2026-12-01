package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.Set;

public interface

ClientService {

    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    List<ClientDTO> getAllClients();

    ClientDTO getClientByEmail(String email);

    ClientDTO updateClientByEmail(String email, ClientDTO client);

    void deleteClientByEmail(String email);

    ClientDTO addClient(ClientDTO client);

    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    void blockClient(String email);

    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    void unblockClient(String email);

    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    Set<String> getBlockedEmails();
}
