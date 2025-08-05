package ra.project.service.product;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ra.project.model.dto.request.product.ProductRequest;
import ra.project.model.entity.Product;
import ra.project.repository.CategoryRepository;
import ra.project.repository.ProductRepository;

import java.time.LocalDate;
import java.util.NoSuchElementException;

@Service
public class ProductServiceImp implements ProductService {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;
    @Override
    public Page<Product> findAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    @Override
    public Product createProduct(ProductRequest product) {

        Product newProduct = Product.builder()
                .name(product.getName())
                .description(product.getDescription())
                .category(categoryRepository.findCategoryById(product.getCategoryId()))
                .price(product.getPrice())
                .stock(product.getStock())
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();
        return productRepository.save(newProduct);
    }

    @Override
    public Product updateProduct(Integer productId, ProductRequest productRequest) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));
        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setUpdatedAt(LocalDate.now());
        product.setPrice(productRequest.getPrice());
        product.setStock(productRequest.getStock());
        product.setCategory(categoryRepository.findCategoryById(productRequest.getCategoryId()));
        return productRepository.save(product);
    }

    @Override
    public Boolean deleteProduct(Integer productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));
        if (product.getCartItems().isEmpty() && product.getOrderItems().isEmpty()) {
            productRepository.delete(product);
            return true;
        }else {
            return false;
        }

    }

    @Override
    public Product findProductById(Integer id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));
    }
}
