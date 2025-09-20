package com.example.project2.service;

import com.example.project2.entity.Category;
import com.example.project2.repository.CategoryRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    @PostConstruct // автозапуск при старте приложения
    public void initDefaultCategories() {
        if (categoryRepository.count() == 0) {
            categoryRepository.save(new Category("Клавиатуры"));
            categoryRepository.save(new Category("Мыши"));
            categoryRepository.save(new Category("Наушники"));
            categoryRepository.save(new Category("Коврики"));
            categoryRepository.save(new Category("Геймпады"));
            // Добавьте нужные категории
        }
    }
}
