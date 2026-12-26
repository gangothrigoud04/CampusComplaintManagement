package com.campus.complaints;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class ComplaintCategoryAdminService {

    private final ComplaintCategoryRepository categoryRepository;
    private final AuditService auditService;

    public ComplaintCategoryAdminService(ComplaintCategoryRepository categoryRepository, AuditService auditService) {
        this.categoryRepository = categoryRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<CategoryRecord> list() {
        return categoryRepository.findAllByOrderByNameAsc().stream()
                .map(CategoryRecord::from)
                .toList();
    }

    @Transactional
    public CategoryRecord create(AuthRequests.CreateCategoryRequest request, AuthenticatedUser actor) {
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A complaint category with this name already exists.");
        }
        ComplaintCategory category = categoryRepository.saveAndFlush(
                new ComplaintCategory(name, request.description() == null ? null : request.description().trim()));
        auditService.record(actor, "CATEGORY_CREATED", "COMPLAINT_CATEGORY", category.getId().toString(),
                category.getName(), null, null, "Created complaint category " + category.getName() + ".",
                null, categoryState(category));
        return CategoryRecord.from(category);
    }

    @Transactional
    public CategoryRecord update(long categoryId, AuthRequests.UpdateCategoryRequest request, AuthenticatedUser actor) {
        ComplaintCategory category = findCategory(categoryId);
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, categoryId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A complaint category with this name already exists.");
        }
        Map<String, ?> before = categoryState(category);
        category.update(name, request.description() == null ? null : request.description().trim());
        auditService.record(actor, "CATEGORY_UPDATED", "COMPLAINT_CATEGORY", category.getId().toString(),
                category.getName(), null, null, "Updated complaint category " + category.getName() + ".",
                before, categoryState(category));
        return CategoryRecord.from(category);
    }

    @Transactional
    public void deactivate(long categoryId, AuthenticatedUser actor) {
        ComplaintCategory category = findCategory(categoryId);
        boolean wasActive = category.isActive();
        category.deactivate();
        if (wasActive) {
            auditService.record(actor, "CATEGORY_DEACTIVATED", "COMPLAINT_CATEGORY", category.getId().toString(),
                    category.getName(), null, null, "Deactivated complaint category " + category.getName() + ".",
                    Map.of("active", true), Map.of("active", false));
        }
    }

    @Transactional
    public CategoryRecord activate(long categoryId, AuthenticatedUser actor) {
        ComplaintCategory category = findCategory(categoryId);
        boolean wasActive = category.isActive();
        category.activate();
        if (!wasActive) {
            auditService.record(actor, "CATEGORY_ACTIVATED", "COMPLAINT_CATEGORY", category.getId().toString(),
                    category.getName(), null, null, "Reactivated complaint category " + category.getName() + ".",
                    Map.of("active", false), Map.of("active", true));
        }
        return CategoryRecord.from(category);
    }

    private Map<String, ?> categoryState(ComplaintCategory category) {
        return Map.of("name", category.getName(),
                "description", category.getDescription() == null ? "" : category.getDescription(),
                "active", category.isActive());
    }

    private ComplaintCategory findCategory(long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Complaint category not found."));
    }

    public record CategoryRecord(Long id, String name, String description, boolean active) {
        static CategoryRecord from(ComplaintCategory category) {
            return new CategoryRecord(
                    category.getId(), category.getName(), category.getDescription(), category.isActive());
        }
    }
}
