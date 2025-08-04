package ra.project.service.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ra.project.model.dto.request.product.ProductRequest;
import ra.project.model.entity.Product;

public interface ProductService {
    Page<Product> findAllProducts(Pageable pageable);
    Product createProduct(ProductRequest product);
    Product updateProduct(Integer productId, ProductRequest product);
    Boolean deleteProduct(Integer productId);
    Product findProductById(Integer id);
}
