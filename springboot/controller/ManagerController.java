package com.example.springboot.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.stereotype.Controller;
import com.example.springboot.repository.ManagerRepository;
import com.example.springboot.repository.RoleRepository;
import com.example.springboot.service.ManagerService;
import com.example.springboot.factory.ManagerFactory;
import com.example.springboot.model.Manager;
import java.util.Date;
import java.util.Optional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.context.annotation.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.example.springboot.model.Role;
import com.example.springboot.model.RoleName;

@Controller
public class ManagerController {

    private ManagerService managerService;

    private ManagerRepository managerRepository;

    private RoleRepository roleRepository;

    @Lazy
    @Autowired
    private PasswordEncoder passwordEncoder;

    // Dependency Injection
    public ManagerController(ManagerRepository managerRepository, PasswordEncoder passwordEncoder,
            RoleRepository roleRepository, ManagerService managerService) {
        this.managerRepository = managerRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.managerService = managerService;
    }

    @GetMapping("/manager")
    public String index(Model model, @RequestParam(defaultValue = "0") int archived) {
        model.addAttribute("managers",
                0 == archived ? this.managerService.getActiveManagers() : this.managerService.getArchivedManagers());

        return "manager/list";
    }

    @GetMapping("/manager/{id}")
    public String show(@PathVariable Long id, Model model) {
        Manager manager = this.managerRepository.findById(id).orElse(null);

        model.addAttribute("manager", manager);

        return "manager/view";
    }

    @PostMapping("/manager/{id}/edit")
    public String updateItem(@PathVariable Long id, @ModelAttribute Manager manager) {
        manager.setUpdatedAt();

        manager.setArchivedAt(this.managerRepository.findById(id).orElse(null).getArchivedAt());

        this.managerRepository.save(manager);

        return "redirect:/manager/" + id;
    }

    @GetMapping("/manager/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Manager manager = this.managerRepository.findById(id).orElse(null);

        model.addAttribute("manager", manager);

        return "manager/edit";
    }

    @GetMapping("/manager-create")
    public String showForm(Model model) {
        model.addAttribute("manager", new ManagerFactory().getInstance());

        return "manager/create";
    }

    @PostMapping("/manager-create")
    public String submitForm(Model model, @ModelAttribute Manager manager) {
        manager.setPassword(this.passwordEncoder.encode(manager.getPassword()));

        Optional<Role> role = this.roleRepository.findByName(RoleName.ROLE_MANAGER);

        manager.setRole(role.get());

        this.managerRepository.save(manager);

        return "redirect:/manager";
    }

    @GetMapping("/manager/{id}/archive")
    public String archiveItem(@PathVariable Long id) {
        Manager manager = this.managerRepository.findById(id).orElse(null);

        manager.setArchivedAt(new Date());
        manager.setUpdatedAt();

        this.managerRepository.save(manager);

        return "redirect:/manager";
    }

    @GetMapping("/manager/{id}/unarchive")
    public String unarchiveItem(@PathVariable Long id) {
        Manager manager = this.managerRepository.findById(id).orElse(null);

        manager.setArchivedAt(null);
        manager.setUpdatedAt();

        this.managerRepository.save(manager);

        return "redirect:/manager";
    }
}