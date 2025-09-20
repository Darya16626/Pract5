package com.example.project2.service;

import com.example.project2.entity.Category;
import java.util.List;

public interface CategoryService {
    List<Category> getAllCategories();
    void initDefaultCategories(); // для заполнения дефолтных категорий
}
