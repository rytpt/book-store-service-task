package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.BlockedClient;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.BlockedClientRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.impl.ClientServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock ClientRepository clientRepository;
    @Mock BlockedClientRepository blockedClientRepository;
    @Mock OrderRepository orderRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Spy ModelMapper modelMapper = new ModelMapper();
    @InjectMocks ClientServiceImpl service;

    private Client client(String email, String password) {
        Client c = new Client();
        c.setEmail(email);
        c.setName("Test");
        c.setPassword(password);
        c.setBalance(new BigDecimal("100.00"));
        return c;
    }

    private ClientDTO dto(String email, String password) {
        return new ClientDTO(email, password, "Test", new BigDecimal("100.00"));
    }

    @Test
    void addClient_encodesPasswordAndDefaultsBalance() {
        when(clientRepository.existsByEmail("a@a.com")).thenReturn(false);
        when(passwordEncoder.encode("Pass1234")).thenReturn("HASH");
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        ClientDTO input = dto("a@a.com", "Pass1234");
        input.setBalance(null);

        ClientDTO result = service.addClient(input);

        assertEquals("HASH", result.getPassword());
        assertEquals(BigDecimal.ZERO, result.getBalance());
    }

    @Test
    void addClient_duplicate_throws() {
        when(clientRepository.existsByEmail("a@a.com")).thenReturn(true);

        assertThrows(AlreadyExistException.class, () -> service.addClient(dto("a@a.com", "Pass1234")));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void addClient_keepsGivenBalance() {
        when(clientRepository.existsByEmail("a@a.com")).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("HASH");
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(new BigDecimal("100.00"), service.addClient(dto("a@a.com", "Pass1234")).getBalance());
    }

    @Test
    void getClientByEmail_notFound_throws() {
        when(clientRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.getClientByEmail("x@x.com"));
    }

    @Test
    void getAllClients_returnsList() {
        when(clientRepository.findAll()).thenReturn(List.of(client("a@a.com", "H1"), client("b@b.com", "H2")));

        assertEquals(2, service.getAllClients().size());
    }

    @Test
    void updateClient_blankPassword_keepsOldHash() {
        when(clientRepository.findByEmail("a@a.com")).thenReturn(Optional.of(client("a@a.com", "OLD")));
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        service.updateClientByEmail("a@a.com", dto("a@a.com", ""));

        ArgumentCaptor<Client> captor = ArgumentCaptor.forClass(Client.class);
        verify(clientRepository).save(captor.capture());
        assertEquals("OLD", captor.getValue().getPassword());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void updateClient_newPassword_isEncoded() {
        when(clientRepository.findByEmail("a@a.com")).thenReturn(Optional.of(client("a@a.com", "OLD")));
        when(passwordEncoder.encode("NewPass123")).thenReturn("NEWHASH");
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        service.updateClientByEmail("a@a.com", dto("a@a.com", "NewPass123"));

        ArgumentCaptor<Client> captor = ArgumentCaptor.forClass(Client.class);
        verify(clientRepository).save(captor.capture());
        assertEquals("NEWHASH", captor.getValue().getPassword());
    }

    @Test
    void updateClient_changeEmailToExisting_throws() {
        when(clientRepository.findByEmail("a@a.com")).thenReturn(Optional.of(client("a@a.com", "OLD")));
        when(clientRepository.existsByEmail("b@b.com")).thenReturn(true);

        assertThrows(AlreadyExistException.class,
                () -> service.updateClientByEmail("a@a.com", dto("b@b.com", "")));
    }

    @Test
    void updateClient_nullPassword_keepsOldHash() {
        when(clientRepository.findByEmail("a@a.com")).thenReturn(Optional.of(client("a@a.com", "OLD")));
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        service.updateClientByEmail("a@a.com", dto("a@a.com", null));

        ArgumentCaptor<Client> captor = ArgumentCaptor.forClass(Client.class);
        verify(clientRepository).save(captor.capture());
        assertEquals("OLD", captor.getValue().getPassword());
    }

    @Test
    void updateClient_changeEmailToFree_succeeds() {
        when(clientRepository.findByEmail("a@a.com")).thenReturn(Optional.of(client("a@a.com", "OLD")));
        when(clientRepository.existsByEmail("b@b.com")).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals("b@b.com", service.updateClientByEmail("a@a.com", dto("b@b.com", "")).getEmail());
    }

    @Test
    void blockClient_createsRecord() {
        when(clientRepository.findByEmail("a@a.com")).thenReturn(Optional.of(client("a@a.com", "H")));
        when(blockedClientRepository.existsByClientEmail("a@a.com")).thenReturn(false);

        service.blockClient("a@a.com");

        verify(blockedClientRepository).save(any(BlockedClient.class));
    }

    @Test
    void blockClient_alreadyBlocked_doesNothing() {
        when(clientRepository.findByEmail("a@a.com")).thenReturn(Optional.of(client("a@a.com", "H")));
        when(blockedClientRepository.existsByClientEmail("a@a.com")).thenReturn(true);

        service.blockClient("a@a.com");

        verify(blockedClientRepository, never()).save(any());
    }

    @Test
    void unblockClient_removesRecord() {
        when(clientRepository.findByEmail("a@a.com")).thenReturn(Optional.of(client("a@a.com", "H")));

        service.unblockClient("a@a.com");

        verify(blockedClientRepository).deleteByClientEmail("a@a.com");
    }

    @Test
    void getBlockedEmails_returnsSet() {
        when(blockedClientRepository.findAllBlockedEmails()).thenReturn(List.of("a@a.com", "b@b.com"));

        assertEquals(Set.of("a@a.com", "b@b.com"), service.getBlockedEmails());
    }

    @Test
    void deleteClient_removesDependenciesBeforeClient() {
        when(clientRepository.findByEmail("a@a.com")).thenReturn(Optional.of(client("a@a.com", "H")));
        when(orderRepository.findAllByClientEmail("a@a.com")).thenReturn(List.of());

        service.deleteClientByEmail("a@a.com");

        InOrder inOrder = inOrder(orderRepository, blockedClientRepository, clientRepository);
        inOrder.verify(orderRepository).deleteAll(anyList());
        inOrder.verify(blockedClientRepository).deleteByClientEmail("a@a.com");
        inOrder.verify(clientRepository).deleteByEmail("a@a.com");
    }

    @Test
    void deleteClient_notFound_throws() {
        when(clientRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.deleteClientByEmail("x@x.com"));
        verify(clientRepository, never()).deleteByEmail(any());
    }
}