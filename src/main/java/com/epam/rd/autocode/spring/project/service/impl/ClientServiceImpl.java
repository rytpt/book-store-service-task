package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.BlockedClient;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.BlockedClientRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final BlockedClientRepository blockedClientRepository;
    private final OrderRepository orderRepository;


    @Override
    @Transactional(readOnly = true)
    public List<ClientDTO> getAllClients() {
        return clientRepository.findAll().stream()
                .map(client -> modelMapper.map(client, ClientDTO.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClientDTO getClientByEmail(String email) {
        return modelMapper.map(findOrThrow(email), ClientDTO.class);
    }

    @Override
    public ClientDTO updateClientByEmail(String email, ClientDTO dto) {
        Client client = findOrThrow(email);
        if (!email.equals(dto.getEmail()) && clientRepository.existsByEmail(dto.getEmail())) {
            throw new AlreadyExistException("Client already exists: " + dto.getEmail());
        }
        String oldPassword = client.getPassword();
        modelMapper.map(dto, client);
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            client.setPassword(oldPassword);
        } else {
            client.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        log.debug("Updating client {}", email);
        return modelMapper.map(clientRepository.save(client), ClientDTO.class);
    }

    @Override
    public void deleteClientByEmail(String email) {
        findOrThrow(email);
        orderRepository.deleteAll(orderRepository.findAllByClientEmail(email));
        blockedClientRepository.deleteByClientEmail(email);
        clientRepository.deleteByEmail(email);
        log.info("Client deleted: {}", email);
    }

    @Override
    public ClientDTO addClient(ClientDTO dto) {
        if (clientRepository.existsByEmail(dto.getEmail())) {
            throw new AlreadyExistException("Client already exists: " + dto.getEmail());
        }
        Client client = modelMapper.map(dto, Client.class);
        client.setPassword(passwordEncoder.encode(dto.getPassword()));
        if (client.getBalance() == null) {
            client.setBalance(BigDecimal.ZERO);
        }
        Client saved = clientRepository.save(client);
        log.info("Client registered: {}", saved.getEmail());
        return modelMapper.map(saved, ClientDTO.class);
    }

    @Override
    public void blockClient(String email) {
        Client client = findOrThrow(email);
        if (!blockedClientRepository.existsByClientEmail(email)) {
            BlockedClient blocked = new BlockedClient();
            blocked.setClient(client);
            blockedClientRepository.save(blocked);
            log.info("Client blocked: {}", email);
        }
    }

    @Override
    public void unblockClient(String email) {
        findOrThrow(email);
        blockedClientRepository.deleteByClientEmail(email);
        log.info("Client unblocked: {}", email);
    }

    @Override
    @Transactional(readOnly = true)
    public Set<String> getBlockedEmails() {
        return new HashSet<>(blockedClientRepository.findAllBlockedEmails());
    }

    private Client findOrThrow(String email) {
        return clientRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client not found: " + email));
    }
}
