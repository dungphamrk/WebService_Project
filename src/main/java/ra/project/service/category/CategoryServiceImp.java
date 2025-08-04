package ra.project.service.category;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ra.project.model.dto.request.category.CategoryRequest;
import ra.project.model.entity.Category;
import ra.project.model.entity.User;
import ra.project.repository.CategoryRepository;

import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class CategoryServiceImp implements CategoryService {
   @Autowired
   private CategoryRepository categoryRepository;

    @Override
    public Page<Category> findAllCategories(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    @Override
    public Category createCategory(CategoryRequest category) {
        Category newCategory = Category.builder()
                .name(category.getName())
                .description(category.getDescription())
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();
        return categoryRepository.save(newCategory);
    }

    @Override
    public Category updateCategory(Integer categoryId, CategoryRequest categoryRequest) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NoSuchElementException("Category not found"));
        category.setName(categoryRequest.getName());
        category.setDescription(categoryRequest.getDescription());
        category.setUpdatedAt(LocalDate.now());
        return categoryRepository.save(category);
    }

    @Override
    public Boolean deleteCategory(Integer categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NoSuchElementException("Category not found"));
        if (category.getProducts() == null  ) {
            categoryRepository.delete(category);
            return true;
        }else {
            return false;
        }

    }

    @Override
    public Category findCategoryById(Integer id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Category not found"));
    }

}
