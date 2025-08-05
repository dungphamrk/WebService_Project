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
import ra.project.model.dto.request.product.ProductRequest;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.dto.response.Pagination;
import ra.project.model.entity.Product;
import ra.project.service.product.ProductService;

import java.time.LocalDateTime;
import java.util.Collections;

@Controller
@RequestMapping("api/products")
public class ProductController {
    @Autowired
    private ProductService productService;

    @GetMapping()
    public ResponseEntity<APIResponse<Product>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> productPage = productService.findAllProducts(pageable);

        Pagination pagination = new Pagination(
                productPage.getNumber(),
                productPage.getSize(),
                productPage.getTotalPages(),
                (int) productPage.getTotalElements()
        );

        DataResponse<Product> dataResponse = new DataResponse<>(
                productPage.getContent(),
                pagination
        );

        APIResponse<Product> response = new APIResponse<>(
                true,
                "Products retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<Product>> getProductById(@PathVariable Integer id) {
        Product product = productService.findProductById(id);

        DataResponse<Product> dataResponse = new DataResponse<>(
                Collections.singletonList(product),
                null
        );

        APIResponse<Product> response = new APIResponse<>(
                true,
                "Products retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @PostMapping()
    public ResponseEntity<APIResponse<Product>> createProduct(@Valid @RequestBody ProductRequest productRequest) {
        Product product = productService.createProduct(productRequest);

        DataResponse<Product> dataResponse = new DataResponse<>(
                Collections.singletonList(product),
                null
        );

        APIResponse<Product> response = new APIResponse<>(
                true,
                "Product created sucessfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Product>> deleteProduct(@PathVariable Integer id) {
        Product product =productService.findProductById(id);
        DataResponse<Product> dataResponse = new DataResponse<>(
                Collections.singletonList(product),
                null
        );

        APIResponse<Product> response = new APIResponse<>(
                true,
                "Product retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/{productId}")
    public ResponseEntity<APIResponse<Product>> updateProduct(
            @Valid @RequestBody ProductRequest productRequest,
            @PathVariable Integer productId) {
        Product updatedUser = productService.updateProduct(productId, productRequest);

        DataResponse<Product> dataResponse = new DataResponse<>(
                Collections.singletonList(updatedUser),
                null
        );

        APIResponse<Product> response = new APIResponse<>(
                true,
                "Product updated successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
