package com.dolphin.platform.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.dolphin.platform.dto.CategoryDto;
import com.dolphin.platform.dto.FilterDto;
import com.dolphin.platform.model.Address;
import com.dolphin.platform.model.Attachment;
import com.dolphin.platform.model.Banners;
import com.dolphin.platform.model.Category;
import com.dolphin.platform.model.Product;
import com.dolphin.platform.model.SmallBanners;
import com.dolphin.platform.model.SubCategory;
import com.dolphin.platform.model.Variant;
import com.dolphin.platform.model.VariantAttributes;
import com.dolphin.platform.service.ProductService;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/product")
@Slf4j
@CrossOrigin(origins = {"http://localhost", "http://localhost:3001", "http://localhost:3001", "http://bhagifoods.com", "https://theseafoodmart.com", "http://49.207.5.51", "https://bhagifoods.com"})
public class ProductController {

    private final ProductService productService;

    @GetMapping("all-products")
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }
    
    @PostMapping("products-by-filter")
    public List<Product> getProductsWithFilter(@RequestBody FilterDto filter) {
    	log.info("filter");
        return productService.getProductsWithFilter(filter);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable String id) {
        Product product = productService.getProductById(id);
        return product != null ? ResponseEntity.ok(product) : ResponseEntity.notFound().build();
    }

    @PostMapping("/create-product")
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        Product createdProduct = productService.createProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }

    @PatchMapping("/update-product/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable String id,
            @RequestBody Product product) {
    	log.info("product update....");
        product.setId(id);

        Product updated = productService.updateProductDetails(id, product);
        return updated != null
                ? ResponseEntity.ok(updated)
                : ResponseEntity.notFound().build();
    }
    
    

    @DeleteMapping("/delete-product/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable String id) {
    	log.info("id...{}",id);
        productService.deleteProductWithChildren(id);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/delete-sub-cat/{id}")
    public ResponseEntity<Void> deleteSubCategory(@PathVariable String id) {
    	log.info("id...{}",id);
        productService.deleteSubCatById(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/upload")
    public ResponseEntity<Attachment> uploadFile(@RequestParam("file") MultipartFile file, @RequestParam("productId") String productId) {
        try {
        	log.info("hello...");
        	Attachment response = productService.uploadFile(file, productId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }
    
	/*
	 * public ResponseEntity<Product> saveAttachment(@RequestBody Attachment
	 * attachment){ Product createdProduct =
	 * productService.saveAttachment(attachment); return
	 * ResponseEntity.status(HttpStatus.OK).body(createdProduct); }
	 */
    
    @PostMapping("/create-category")
    public ResponseEntity<Category> createCategory(@RequestBody Category category) {
        Category createdCategory = productService.createCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
    }
    
    @PostMapping("/create-sub-category")
    public ResponseEntity<SubCategory> createSubCategory(@RequestBody SubCategory subCategory) {
        SubCategory createdSubCategory = productService.createSubCategory(subCategory);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdSubCategory);
    }
    
    @GetMapping("all-categories")
    public ResponseEntity<List<CategoryDto>> getAllCategories() {
        return ResponseEntity.status(HttpStatus.OK).body(productService.getAllCategories());
    }

    @GetMapping("get-categories")
    public ResponseEntity<List<Category>> getCategories() {
        return ResponseEntity.status(HttpStatus.OK).body(productService.getCategories());
    }
    
    @GetMapping("get-sub-categories")
    public ResponseEntity<List<SubCategory>> getAllSubCategories() {
        return ResponseEntity.status(HttpStatus.OK).body(productService.getAllSubCategories());
    }
    
    @GetMapping("get-sub-categories/{id}")
    public ResponseEntity<List<SubCategory>> getSubCategories(@PathVariable String id) {
        return ResponseEntity.status(HttpStatus.OK).body(productService.getSubCategories(id));
    }
    
    @PostMapping("/save-banner")
    public ResponseEntity<Banners> createBanner(@RequestBody Banners banner) {
        return ResponseEntity.status(HttpStatus.OK).body(productService.saveBanner(banner));
    }
    
    @PostMapping("/save-small-banner")
    public ResponseEntity<SmallBanners> createSmallBanner(@RequestBody SmallBanners banner) {
        return ResponseEntity.status(HttpStatus.OK).body(productService.saveSmallBanner(banner));
    }
    
    @PostMapping("/cat-image-upload")
    public ResponseEntity<Attachment> categoryImageUpload(@RequestParam("file") MultipartFile file, @RequestParam("categoryId") String categoryId) {
        try {
        	Attachment response = productService.catImageUpload(file, categoryId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }
    @PostMapping("/subcat-image-upload")
    public ResponseEntity<Attachment> subCategoryImageUpload(@RequestParam("file") MultipartFile file, @RequestParam("categoryId") String subCategoryId) {
        try {
        	Attachment response = productService.subCatImageUpload(file, subCategoryId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }
    @PostMapping("/banner-image-upload")
    public ResponseEntity<Attachment> bannerImageUpload(@RequestParam("file") MultipartFile file, @RequestParam("bannerId") String bannerId) {
        try {
        	Attachment response = productService.bannerImageUpload(file, bannerId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }
    
    @PostMapping("/small-banner-upload")
    public ResponseEntity<Attachment> smallBannerUpload(@RequestParam("file") MultipartFile file, @RequestParam("categoryId") String bannerId) {
        try {
        	Attachment response = productService.smallBannerUpload(file, bannerId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }
    
    @PostMapping("/save-variant/{productId}")
    public ResponseEntity<Variant> saveVariant(@RequestBody Variant variant, @PathVariable String productId) {
        try {
        	log.info("productId...{}", productId);
        	Variant response = productService.saveVariant(variant, productId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }
    
    @PatchMapping("/update-variant/{variantId}/{productId}")
    public ResponseEntity<Variant> updateVariant(
            @RequestBody Variant updatedVariant,
            @PathVariable String variantId,
            @PathVariable String productId) {
        try {
            Variant response = productService.updateVariant(updatedVariant, variantId, productId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error updating variant: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    @DeleteMapping("/delete-variant/{productId}/{variantId}")
    public ResponseEntity<?> deleteVariant(@PathVariable String productId, @PathVariable String variantId) {
        try {
            productService.deleteVariant(productId, variantId);
            return ResponseEntity.ok("Variant deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting variant");
        }
    }
    
    @PostMapping("/save-attribute")
    public ResponseEntity<VariantAttributes> createAttribute(@RequestBody VariantAttributes attribute) {
    	VariantAttributes createdAttribute = productService.saveAttribute(attribute);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAttribute);
    }
    
    @GetMapping("get-attributes")
    public ResponseEntity<List<VariantAttributes>> getAttributes() {
        return ResponseEntity.status(HttpStatus.OK).body(productService.getAttributes());
    }
    
    @GetMapping("get-banners")
    public ResponseEntity<List<Banners>> getBanners() {
        return ResponseEntity.status(HttpStatus.OK).body(productService.getBanners());
    }
    
    @GetMapping("get-small-banners")
    public ResponseEntity<List<SmallBanners>> getSmallBanners() {
        return ResponseEntity.status(HttpStatus.OK).body(productService.getSmallBanners());
    }
    
    @PostMapping("/save-address")
    public ResponseEntity<Address> saveAddress(@RequestBody Address address) {
        return ResponseEntity.status(HttpStatus.OK).body(productService.saveAddress(address));
    }
    
    @GetMapping("get-addresses/{userId}")
    public ResponseEntity<List<Address>> getAddresses(@PathVariable String userId) {
        return ResponseEntity.status(HttpStatus.OK).body(productService.getAddresses(userId));
    }
    
	/*
	 * @GetMapping("get-banners/{userId}") public ResponseEntity<List<A>>
	 * getAddress(@PathVariable String productId) { return
	 * ResponseEntity.status(HttpStatus.OK).body(productService.getBanners()); }
	 */
    
    @DeleteMapping("/delete/{type}")
    public ResponseEntity<?> deleteEntity(
            @PathVariable String type,
            @RequestParam String id,
            @RequestParam(required = false) String parentId) {

        try {
            productService.deleteWithChildren(type, id, parentId);
            return ResponseEntity.ok(type + " deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting " + type + ": " + e.getMessage());
        }
    } 
    
    @PostMapping("/variant-image-upload")
    public ResponseEntity<Attachment> variantImageUpload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("variantId") String variantId) {

        try {
            Attachment response = productService.variantImageUpload(file, variantId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }
    
    @PutMapping("/update-banner/{id}")
    public ResponseEntity<Banners> updateBanner(
            @PathVariable String id,
            @RequestBody Banners banner) {

        return ResponseEntity.ok(productService.updateBanner(id, banner));
    }
    @DeleteMapping("/delete/banner/{id}")
    public ResponseEntity<String> deleteBanner(@PathVariable String id) {

        productService.deleteBanner(id);
        return ResponseEntity.ok("Banner deleted successfully");
    }

    @PutMapping("/update-small-banner/{id}")
    public ResponseEntity<SmallBanners> updateSmallBanner(
            @PathVariable String id,
            @RequestBody SmallBanners banner) {

        return ResponseEntity.ok(productService.updateSmallBanner(id, banner));
    }
    
	@DeleteMapping("/delete/small-banner/{id}")
	public ResponseEntity<String> deleteSmallBanner(@PathVariable String id) {
	
	    productService.deleteSmallBanner(id);
	    return ResponseEntity.ok("Small banner deleted successfully");
	}
}
