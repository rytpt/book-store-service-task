package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("clients", clientService.getAllClients());
        model.addAttribute("blocked", clientService.getBlockedEmails());
        return "clients";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("client", new ClientDTO());
        model.addAttribute("formAction", "/clients/new");
        return "client-form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("client") ClientDTO client,
                         BindingResult result, Model model) {
        if (client.getPassword() == null || client.getPassword().isBlank()) {
            result.rejectValue("password", "validation.password.required", "Password is required");
        }
        if (result.hasErrors()) {
            model.addAttribute("formAction", "/clients/new");
            return "client-form";
        }
        clientService.addClient(client);
        return "redirect:/clients";
    }

    @GetMapping("/edit")
    public String editForm(@RequestParam String email, Model model) {
        ClientDTO client = clientService.getClientByEmail(email);
        client.setPassword(null);
        model.addAttribute("client", client);
        model.addAttribute("formAction", "/clients/edit?oldEmail=" + email);
        return "client-form";
    }

    @PostMapping("/edit")
    public String update(@RequestParam("oldEmail") String oldEmail,
                         @Valid @ModelAttribute("client") ClientDTO client,
                         BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("formAction", "/clients/edit?oldEmail=" + oldEmail);
            return "client-form";
        }
        clientService.updateClientByEmail(oldEmail, client);
        return "redirect:/clients";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam String email) {
        clientService.deleteClientByEmail(email);
        return "redirect:/clients";
    }

    @PostMapping("/block")
    public String block(@RequestParam String email) {
        clientService.blockClient(email);
        return "redirect:/clients";
    }

    @PostMapping("/unblock")
    public String unblock(@RequestParam String email) {
        clientService.unblockClient(email);
        return "redirect:/clients";
    }
}
