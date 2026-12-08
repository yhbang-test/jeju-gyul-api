package com.jejugyul.jeju_gyul_api.product;

import com.jejugyul.jeju_gyul_api.product.dto.ProductResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getProducts() {
        return productRepository.findAllWithOptions().stream()
                .map(ProductResponse::from)
                .toList();
    }
}