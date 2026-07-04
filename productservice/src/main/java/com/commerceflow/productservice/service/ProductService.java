package com.commerceflow.productservice.service;

import com.commerceflow.productservice.model.Product;
import com.commerceflow.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    
    @CacheEvict(value="products", allEntries=true)
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    @Cacheable(value="products")
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    @Cacheable(value="product" ,key="#id")
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    @CacheEvict(value={"products","product"},allEntries=true)
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
    
   @CacheEvict(value= {"products","product"},allEntries=true)
    public Product updateProduct(Long id, Product updatedProduct) {
        return productRepository.findById(id).map(product -> {
            product.setName(updatedProduct.getName());
            product.setDescription(updatedProduct.getDescription());
            product.setPrice(updatedProduct.getPrice());
            product.setStock(updatedProduct.getStock());
            return productRepository.save(product);
        }).orElseThrow(() -> new RuntimeException("Product not found"));
    }
}