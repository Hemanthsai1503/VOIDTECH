package com.example.demo.service;

import com.example.demo.entity.Product;
import com.example.demo.entity.ProductImage;
import com.example.demo.repository.ProductImageRepository;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

    // ✅ Directory where images will be stored
    private final String uploadDir = System.getProperty("user.dir") + "/uploads/";

    // ✅ Ensure uploads folder exists
    private void ensureUploadDir() {
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();
    }

    // ✅ Get all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // ✅ Get product by ID
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    // ✅ Get products by category
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    // ✅ Get distinct categories
    public List<String> getAllCategories() {
        return productRepository.findDistinctCategories();
    }

    // ✅ Save New Product with Multiple Images
    public Product saveProductWithImages(Product product, MultipartFile[] images) throws IOException {
        ensureUploadDir();

        Product savedProduct = productRepository.save(product);

        if (images != null) {
            for (MultipartFile file : images) {
                if (file != null && !file.isEmpty()) {
                    String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
                    String filePath = uploadDir + fileName;
                    file.transferTo(new File(filePath));

                    ProductImage img = new ProductImage("/uploads/" + fileName, savedProduct);
                    savedProduct.addImage(img);
                    productImageRepository.save(img);
                }
            }
        }

        // ✅ Save product after adding images
        return productRepository.save(savedProduct);
    }

    // ✅ Update Product & Add New Images Without Removing Existing Ones
    public Product updateProductWithImages(Long id, String name, String description,
                                           double price, int stockQuantity,
                                           String category, MultipartFile[] newImages) throws IOException {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // ✅ Update product fields
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStockQuantity(stockQuantity);
        product.setCategory(category);

        ensureUploadDir();

        // ✅ Add new images (append to existing ones)
        if (newImages != null) {
            for (MultipartFile file : newImages) {
                if (file != null && !file.isEmpty()) {
                    String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
                    String filePath = uploadDir + fileName;
                    file.transferTo(new File(filePath));

                    ProductImage newImg = new ProductImage("/uploads/" + fileName, product);
                    product.addImage(newImg);
                    productImageRepository.save(newImg);
                }
            }
        }

        // ✅ Persist the updated product with all images
        return productRepository.save(product);
    }

    // ✅ Delete Entire Product & Its Images
    public void deleteProductAndImages(Long id) {
        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            // Delete physical image files
            product.getImages().forEach(img -> deleteFile(img.getImageUrl()));
            productRepository.delete(product);
        }
    }

    // ✅ Delete Individual Image (used in edit-product delete link)
    public void deleteImageById(Long imageId) {
        ProductImage img = productImageRepository.findById(imageId).orElse(null);
        if (img != null) {
            deleteFile(img.getImageUrl());
            productImageRepository.delete(img);
        }
    }

    // ✅ Helper: Delete physical file
    private void deleteFile(String imageUrl) {
        File file = new File(uploadDir + imageUrl.replace("/uploads/", ""));
        if (file.exists()) file.delete();
    }
    
    public List<Product> getSimilarProducts(Long productId) {
        Product currentProduct = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // ✅ Fetch products with the same category but exclude the current one
        return productRepository.findByCategoryAndIdNot(currentProduct.getCategory(), productId);
    }
}