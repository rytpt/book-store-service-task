package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.security.JwtService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import com.epam.rd.autocode.spring.project.view.ProfileClientForm;
import com.epam.rd.autocode.spring.project.view.ProfileEmployeeForm;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/profile")
public class ProfileController {

    private final ClientService clientService;
    private final EmployeeService employeeService;

    @GetMapping
    public String profile(Authentication auth, Model model) {
        if (isCustomer(auth)) {
            ClientDTO c = clientService.getClientByEmail(auth.getName());
            model.addAttribute("form", new ProfileClientForm(c.getName(), null));
            fillClientInfo(model, c);
            return "profile-client";
        }
        EmployeeDTO e = employeeService.getEmployeeByEmail(auth.getName());
        model.addAttribute("form",
                new ProfileEmployeeForm(e.getName(), null, e.getPhone(), e.getBirthDate()));
        model.addAttribute("email", e.getEmail());
        return "profile-employee";
    }

    @PostMapping("/client")
    public String updateClient(Authentication auth,
                               @Valid @ModelAttribute("form") ProfileClientForm form,
                               BindingResult result, Model model) {
        ClientDTO current = clientService.getClientByEmail(auth.getName());
        if (result.hasErrors()) {
            fillClientInfo(model, current);      // email і баланс для показу
            return "profile-client";
        }
        current.setName(form.getName());
        current.setPassword(form.getPassword()); // порожній = лишити старий
        clientService.updateClientByEmail(auth.getName(), current);
        return "redirect:/profile?saved";
    }

    @PostMapping("/employee")
    public String updateEmployee(Authentication auth,
                                 @Valid @ModelAttribute("form") ProfileEmployeeForm form,
                                 BindingResult result, Model model) {
        EmployeeDTO current = employeeService.getEmployeeByEmail(auth.getName());
        if (result.hasErrors()) {
            model.addAttribute("email", current.getEmail());
            return "profile-employee";
        }
        current.setName(form.getName());
        current.setPassword(form.getPassword());
        current.setPhone(form.getPhone());
        current.setBirthDate(form.getBirthDate());
        employeeService.updateEmployeeByEmail(auth.getName(), current);
        return "redirect:/profile?saved";
    }

    @PostMapping("/delete")
    public String deleteAccount(Authentication auth,
                                HttpServletRequest request, HttpServletResponse response) {
        clientService.deleteClientByEmail(auth.getName());
        new SecurityContextLogoutHandler().logout(request, response, auth);

        Cookie cookie = new Cookie(JwtService.COOKIE_NAME, null);
        cookie.setMaxAge(0);
        cookie.setPath("/");
        response.addCookie(cookie);

        return "redirect:/login?logout";
    }

    private void fillClientInfo(Model model, ClientDTO c) {
        model.addAttribute("email", c.getEmail());
        model.addAttribute("balance", c.getBalance());
    }

    private boolean isCustomer(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"));
    }
}
