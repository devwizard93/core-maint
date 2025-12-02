package com.mycompany.coremaint.controller;

import com.mycompany.coremaint.dto.ApiResponse;
import com.mycompany.coremaint.model.Category;
import com.mycompany.coremaint.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    // Crear nueva categoría
    @PostMapping
    public ResponseEntity<Category> createCategory(@RequestBody Category category) {
        // Limpia espacios en blanco y normaliza el nombre
        category.setName(category.getName().trim());

        Category savedCategory = categoryService.createCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCategory);
    }


    // Listar todas las categorías
    @GetMapping
    public ResponseEntity<ApiResponse<List<Category>>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        ApiResponse<List<Category>> response = new ApiResponse<>();

        if (categories.isEmpty()) {
            response.setData(Collections.emptyList());
            response.setMessage("No hay categorías registradas");
        } else {
            response.setData(categories);
            response.setMessage("Categorías encontradas");
        }

        return ResponseEntity.ok(response);
    }

    // Buscar una categoría por ID
    @GetMapping("/{id}")
    public ResponseEntity<Category> findCategoryById(@PathVariable Long id) {
        Category categoria = categoryService.findCategoryById(id);
        return (categoria != null)
                ? ResponseEntity.ok(categoria)
                : ResponseEntity.notFound().build();
    }

    // Eliminar una categoría por ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategoryById(@PathVariable Long id) {
        categoryService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Actualizar una categoría por ID
    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategoryById(@PathVariable Long id, @RequestBody Category category) {
        Category updateCategory = categoryService.findCategoryById(id);
        return (updateCategory != null)
                ? ResponseEntity.ok(updateCategory)
                : ResponseEntity.notFound().build();
    }
}
