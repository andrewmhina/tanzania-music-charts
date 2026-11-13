package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.Administrator;
import com.tmc.tanzaniamusiccharts.repository.AdministratorRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class AdministratorService {
    private final AdministratorRepository administratorRepository;

    public AdministratorService(AdministratorRepository administratorRepository) {
        this.administratorRepository = administratorRepository;
    }

    // Get all administrators
    public List<Administrator> getAllAdministrators() {
        return administratorRepository.findAll();
    }

    // Get administrator by ID
    public Optional<Administrator> getAdministratorById(Long id) {
        return administratorRepository.findById(id);
    }

    // Get administrator by username
    public Optional<Administrator> getAdministratorByUsername(String username) {
        return administratorRepository.findByUsername(username);
    }

    // Save an administrator
    public Administrator saveAdministrator(Administrator administrator) {
        return administratorRepository.save(administrator);
    }

    // Delete administrator by ID
    public void deleteAdministrator(Long id) {
        administratorRepository.deleteById(id);
    }
}
