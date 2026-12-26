package com.campus.complaints;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
public class ComplaintCategoryAdminController {

    private final ComplaintCategoryAdminService categoryAdminService;

    public ComplaintCategoryAdminController(ComplaintCategoryAdminService categoryAdminService) {
        this.categoryAdminService = categoryAdminService;
    }

    @GetMapping
    public List<ComplaintCategoryAdminService.CategoryRecord> list() {
        return categoryAdminService.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ComplaintCategoryAdminService.CategoryRecord create(
            @Valid @RequestBody AuthRequests.CreateCategoryRequest request,
            @AuthenticationPrincipal AuthenticatedUser principal) {
        return categoryAdminService.create(request, principal);
    }

    @PutMapping("/{categoryId}")
    public ComplaintCategoryAdminService.CategoryRecord update(
            @PathVariable long categoryId,
            @Valid @RequestBody AuthRequests.UpdateCategoryRequest request,
            @AuthenticationPrincipal AuthenticatedUser principal) {
        return categoryAdminService.update(categoryId, request, principal);
    }

    @PatchMapping("/{categoryId}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(
            @PathVariable long categoryId,
            @AuthenticationPrincipal AuthenticatedUser principal) {
        categoryAdminService.deactivate(categoryId, principal);
    }

    @PatchMapping("/{categoryId}/activate")
    public ComplaintCategoryAdminService.CategoryRecord activate(
            @PathVariable long categoryId,
            @AuthenticationPrincipal AuthenticatedUser principal) {
        return categoryAdminService.activate(categoryId, principal);
    }
}
