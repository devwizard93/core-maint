package com.mycompany.coremaint.service.impl;

import com.mycompany.coremaint.exception.CategoryNotFoundException;
import com.mycompany.coremaint.exception.DuplicateNameException;
import com.mycompany.coremaint.model.Category;
import com.mycompany.coremaint.repository.CategoryRepository;
import com.mycompany.coremaint.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private static final Logger logger = LoggerFactory.getLogger(CategoryServiceImpl.class);

    /**
     * Agrega una nueva categoría al repositorio.
     *
     * @param category objeto a guardar.
     * @return la categoría guardada.
     */
    @Override
    public Category createCategory(Category category) {
        // Limpia espacios en blanco, normaliza el nombre y lo crea en minuscula
        String normalized = category.getName().trim().toLowerCase();
        logger.info("normalizando nombre: {}", category.getName());

        if (categoryRepository.existsByNameIgnoreCase(normalized)) {
            throw new DuplicateNameException("La categoría '" + category.getName() + "' ya existe.");
        }

        category.setName(normalized);
        return categoryRepository.save(category);
    }

    /**
     * Retorna todas las categorías. Lanza excepción si no hay ninguna.
     *
     * @return lista de categorías.
     */
    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    /**
     * Busca una categoría por su ID. Lanza excepción si no se encuentra.
     *
     * @param id identificador.
     * @return la categoría encontrada.
     */
    @Override
    public Category findCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    /**
     * Elimina una categoría por su ID. Lanza excepción si no existe.
     *
     * @param id identificador.
     */
    @Override
    public void deleteById(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new CategoryNotFoundException(id);
        }
        categoryRepository.deleteById(id);
    }

    /**
     * Actualiza los datos de una categoría. Lanza excepción si no existe.
     *
     * @param id       identificador.
     * @param category datos nuevos.
     * @return categoría actualizada.
     */
    @Override
    public Category updateCategoryById(Long id, Category category) {
        var updateCat = findCategoryById(id);
        // Validaciones opcionales
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría no puede estar vacío.");
        }

        // Actualizar campos necesarios
        updateCat.setName(category.getName());
        // Si tienes más atributos, actualízalos aquí.

        return categoryRepository.save(updateCat);
    }
}
