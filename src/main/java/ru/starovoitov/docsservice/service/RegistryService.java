package ru.starovoitov.docsservice.service;

import org.springframework.stereotype.Service;
import ru.starovoitov.docsservice.enums.DocumentStatus;
import ru.starovoitov.docsservice.model.registry.ApprovalsRegistryEntity;
import ru.starovoitov.docsservice.repository.registry.ApprovalRegistryRepository;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class RegistryService {

    private final ApprovalRegistryRepository registryRepository;

    public RegistryService(ApprovalRegistryRepository registryRepository) {
        this.registryRepository = registryRepository;
    }

    public boolean registerApproval(Long documentId) {
        Optional<ApprovalsRegistryEntity> existing = registryRepository.findByDocumentId(documentId);
        if (existing.isPresent()) {
            return false;
        }

        ApprovalsRegistryEntity reg = new ApprovalsRegistryEntity();
        reg.setDocumentId(documentId);
        reg.setStatus(DocumentStatus.APPROVED.toString());
        reg.setRegisteredAt(LocalDateTime.now());
        try {
            registryRepository.save(reg);
            return true;
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
    }
}
