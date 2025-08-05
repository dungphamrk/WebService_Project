package ra.project.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import ra.project.model.dto.request.category.CategoryRequest;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.dto.response.Pagination;
import ra.project.model.entity.Category;
import ra.project.model.entity.User;
import ra.project.service.category.CategoryService;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("api/categories")
public class CategoryController {
    @Autowired
    private CategoryService categoryService;
    
    @GetMapping()
    public ResponseEntity<APIResponse<Category>> getAllCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Category> categoryPage = categoryService.findAllCategories(pageable);

        Pagination pagination = new Pagination(
                categoryPage.getNumber(),
                categoryPage.getSize(),
                categoryPage.getTotalPages(),
                (int) categoryPage.getTotalElements()
        );

        DataResponse<Category> dataResponse = new DataResponse<>(
                categoryPage.getContent(),
                pagination
        );

        APIResponse<Category> response = new APIResponse<>(
                true,
                "categories retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    @PostMapping()
    public ResponseEntity<APIResponse<Category>> createCategory(@Valid @RequestBody CategoryRequest categoryRequest) {
        Category category = categoryService.createCategory(categoryRequest);

        DataResponse<Category> dataResponse = new DataResponse<>(
                Collections.singletonList(category),
                null
        );

        APIResponse<Category> response = new APIResponse<>(
                true,
                "category created sucessfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Category>> deleteCategory(@PathVariable Integer id) {
        Category category =categoryService.findCategoryById(id);
        APIResponse<Category> response;
        if (categoryService.deleteCategory(id)){
            response = new APIResponse<>(
                    true,
                    "Category deleted successfully",
                    null,
                    Collections.emptyList(),
                    LocalDateTime.now()
            );
            return new ResponseEntity<>(response, HttpStatus.OK);
        }else {
            response = new APIResponse<>(
                    false,
                    "Category can't be deleted",
                    null,
                    Collections.emptyList(),
                    LocalDateTime.now()
            );
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<Category>> updateCategory(
            @Valid @RequestBody CategoryRequest categoryRequest,
            @PathVariable Integer id) {
        Category updatedUser = categoryService.updateCategory(id, categoryRequest);

        DataResponse<Category> dataResponse = new DataResponse<>(
                Collections.singletonList(updatedUser),
                null
        );

        APIResponse<Category> response = new APIResponse<>(
                true,
                "Category updated successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
