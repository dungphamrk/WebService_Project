package ra.project.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.project.mapper.ProductMapper;
import ra.project.model.dto.request.product.ProductRequest;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.dto.response.Pagination;
import ra.project.model.dto.response.product.ProductResponse;
import ra.project.model.entity.Product;
import ra.project.service.product.ProductService;

import java.time.LocalDateTime;
import java.util.Collections;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    // GET all products
    @GetMapping
    public ResponseEntity<APIResponse<ProductResponse>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ProductResponse> productPage = productService.findAllProducts(pageable)
                .map(ProductMapper::toResponse);

        Pagination pagination = new Pagination(
                productPage.getNumber(),
                productPage.getSize(),
                productPage.getTotalPages(),
                (int) productPage.getTotalElements()
        );

        DataResponse<ProductResponse> dataResponse = new DataResponse<>(
                productPage.getContent(),
                pagination
        );

        APIResponse<ProductResponse> response = new APIResponse<>(
                true,
                "Products retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // GET product by ID
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<ProductResponse>> getProductById(@PathVariable Integer id) {
        Product product = productService.findProductById(id);
        ProductResponse productResponse = ProductMapper.toResponse(product);

        DataResponse<ProductResponse> dataResponse = new DataResponse<>(
                Collections.singletonList(productResponse),
                null
        );

        APIResponse<ProductResponse> response = new APIResponse<>(
                true,
                "Product retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // CREATE product
    @PostMapping
    public ResponseEntity<APIResponse<ProductResponse>> createProduct(
            @Valid @RequestBody ProductRequest productRequest) {

        Product product = productService.createProduct(productRequest);
        ProductResponse productResponse = ProductMapper.toResponse(product);

        DataResponse<ProductResponse> dataResponse = new DataResponse<>(
                Collections.singletonList(productResponse),
                null
        );

        APIResponse<ProductResponse> response = new APIResponse<>(
                true,
                "Product created successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // UPDATE product
    @PutMapping("/{productId}")
    public ResponseEntity<APIResponse<ProductResponse>> updateProduct(
            @PathVariable Integer productId,
            @Valid @RequestBody ProductRequest productRequest) {

        Product updatedProduct = productService.updateProduct(productId, productRequest);
        ProductResponse productResponse = ProductMapper.toResponse(updatedProduct);

        DataResponse<ProductResponse> dataResponse = new DataResponse<>(
                Collections.singletonList(productResponse),
                null
        );

        APIResponse<ProductResponse> response = new APIResponse<>(
                true,
                "Product updated successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // DELETE product
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Void>> deleteProduct(@PathVariable Integer id) {
        productService.deleteProduct(id);

        APIResponse<Void> response = new APIResponse<>(
                true,
                "Product deleted successfully",
                null,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
