package com.recoia.catalog.service;

import com.recoia.catalog.dto.CategoryRequest;
import com.recoia.catalog.dto.CategoryResponse;
import com.recoia.catalog.entity.Category;
import com.recoia.catalog.repository.CategoryRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    // Ajouter une catégorie
    public CategoryResponse createCategory(CategoryRequest request) {

        if (categoryRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException(
                "Cette catégorie existe déjà."
            );
        }

        Category category = Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();

        Category savedCategory = categoryRepository.save(category);

        return mapToResponse(savedCategory);
    }

    // Récupérer toutes les catégories
    public List<CategoryResponse> getAllCategories() {

        return categoryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Rechercher une catégorie par son ID
    public CategoryResponse getCategoryById(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                    "Catégorie introuvable."
                ));

        return mapToResponse(category);
    }

    // Modifier une catégorie
    public CategoryResponse updateCategory(
            Long id, CategoryRequest request) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                    "Catégorie introuvable."
                ));

        if (!category.getName().equals(request.getName())
                && categoryRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException(
                "Cette catégorie existe déjà."
            );
        }

        category.setName(request.getName());
        category.setDescription(request.getDescription());

        Category updatedCategory = categoryRepository.save(category);

        return mapToResponse(updatedCategory);
    }

    // Supprimer une catégorie
    public void deleteCategory(Long id) {

        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("Catégorie introuvable.");
        }

        categoryRepository.deleteById(id);
    }

    // Transformer une Entity en DTO Response
    // Elle transforme une entité Category en objet CategoryResponse
    private CategoryResponse mapToResponse(Category category) {

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .build();
    }
}
