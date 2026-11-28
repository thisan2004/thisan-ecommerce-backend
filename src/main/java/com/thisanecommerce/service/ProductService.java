package com.thisanecommerce.service;

import com.thisanecommerce.dto.ProductRequest;
import com.thisanecommerce.dto.ProductSummaryResponse;
import com.thisanecommerce.entity.Category;
import com.thisanecommerce.entity.Product;
import com.thisanecommerce.exception.BadRequestException;
import com.thisanecommerce.exception.ResourceNotFoundException;
import com.thisanecommerce.repository.CategoryRepository;
import com.thisanecommerce.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public Page<ProductSummaryResponse> getActiveProducts(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(this::toSummaryResponse);
    }

    public ProductSummaryResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return toSummaryResponse(product);
    }

    public ProductSummaryResponse getProductBySlug(String slug) {
        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with slug: " + slug));
        return toSummaryResponse(product);
    }

    @Transactional
    public ProductSummaryResponse createProduct(ProductRequest request) {
        if (productRepository.existsBySlug(request.getSlug())) {
            throw new BadRequestException("Product slug is already in use: " + request.getSlug());
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        BigDecimal originalPrice = request.getBasePrice();
        BigDecimal sellingPrice = (request.getSalePrice() != null && request.getSalePrice().compareTo(BigDecimal.ZERO) > 0)
                ? request.getSalePrice()
                : originalPrice;

        BigDecimal discount = BigDecimal.ZERO;
        if (originalPrice.compareTo(BigDecimal.ZERO) > 0 && sellingPrice.compareTo(originalPrice) < 0) {
            discount = originalPrice.subtract(sellingPrice)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(originalPrice, 2, RoundingMode.HALF_UP);
        }

        Product product = new Product();
        product.setSku("SKU-" + System.currentTimeMillis());
        product.setName(request.getName().trim());
        product.setSlug(request.getSlug().trim().toLowerCase());
        product.setBrand("Generic");
        product.setCategory(category);
        product.setDescription(request.getDescription() != null ? request.getDescription() : request.getShortDescription());
        product.setOriginalPrice(originalPrice);
        product.setSellingPrice(sellingPrice);
        product.setDiscountPercentage(discount);
        product.setStatus(request.isActive() ? "ACTIVE" : "INACTIVE");
        product.setFeatured(request.isFeatured());

        Product saved = productRepository.save(product);
        return toSummaryResponse(saved);
    }

    private ProductSummaryResponse toSummaryResponse(Product product) {
        ProductSummaryResponse res = new ProductSummaryResponse();
        res.setId(product.getId());
        res.setName(product.getName());
        res.setSlug(product.getSlug());
        res.setShortDescription(product.getDescription());
        res.setBasePrice(product.getOriginalPrice());
        res.setSalePrice(product.getSellingPrice());
        res.setActive("ACTIVE".equalsIgnoreCase(product.getStatus()));
        res.setFeatured(product.isFeatured());
        if (product.getCategory() != null) {
            res.setCategoryName(product.getCategory().getName());
        }
        return res;
    }
}