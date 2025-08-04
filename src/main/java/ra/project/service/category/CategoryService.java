package ra.project.service.category;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ra.project.model.dto.request.category.CategoryRequest;
import ra.project.model.entity.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryService {
    Page<Category> findAllCategories(Pageable pageable);
    Category createCategory(CategoryRequest category);
    Category updateCategory(Integer categoryId, CategoryRequest category);
    Boolean deleteCategory(Integer categoryId);
   Category findCategoryById(Integer id);
}
