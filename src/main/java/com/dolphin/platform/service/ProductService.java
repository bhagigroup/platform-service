package com.dolphin.platform.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.dolphin.platform.dto.AttributeDTO;
import com.dolphin.platform.dto.CategoryDto;
import com.dolphin.platform.dto.FilterDto;
import com.dolphin.platform.dto.SubcategoryDto;
import com.dolphin.platform.model.Address;
import com.dolphin.platform.model.Attachment;
import com.dolphin.platform.model.Banners;
import com.dolphin.platform.model.Category;
import com.dolphin.platform.model.Product;
import com.dolphin.platform.model.SmallBanners;
import com.dolphin.platform.model.SubCategory;
import com.dolphin.platform.model.Variant;
import com.dolphin.platform.model.VariantAttributes;
import com.dolphin.platform.repository.AddressRepository;
import com.dolphin.platform.repository.AttachmentRepository;
import com.dolphin.platform.repository.AttributeRepository;
import com.dolphin.platform.repository.BannersRepository;
import com.dolphin.platform.repository.CategoryRepository;
import com.dolphin.platform.repository.ProductRepository;
import com.dolphin.platform.repository.SmallBannersRepository;
import com.dolphin.platform.repository.SubCategoryRepository;
import com.dolphin.platform.repository.VariantRepository;
import com.dolphin.platform.utility.AWSUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {
	private final ProductRepository productRepository;
	private final CategoryRepository categoryRepository;
	private final SubCategoryRepository subCategoryRepository;
	private final AttachmentRepository attachmentRepository;
	private final BannersRepository bannerRepository;
	private final SmallBannersRepository smallBannerRepository;
	private final VariantRepository variantRepository;
	private final AttributeRepository attributeRepository;
	private final AWSUtil awsUtil;
	private final MongoTemplate mongoTemplate;
	private final AddressRepository addressRepository;
	public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
	
	public List<Product> getProductsWithFilter(FilterDto filter) {
		log.info("Filter object...{}", filter);
		Query query = new Query();
        List<Criteria> criteriaList = new ArrayList<>();
        if (filter.getName() != null && !filter.getName().isEmpty()) {
        	log.info("hello_name");
            criteriaList.add(Criteria.where("Name").is(filter.getName()));
        }
        if (filter.getCategoryId() != null && !filter.getCategoryId().isEmpty()) {
        	log.info("hello_cat1");
            criteriaList.add(Criteria.where("categoryId").is(filter.getCategoryId()));
        }
        if (filter.getSubCategoryId() != null && !filter.getSubCategoryId().isEmpty()) {
        	log.info("hello_cat2");
            criteriaList.add(Criteria.where("subCategoryId").is(filter.getSubCategoryId()));
        }
        if (filter.getIsPopular() != null) {
            criteriaList.add(Criteria.where("isPopular").is(filter.getIsPopular()));
        }

        if (filter.getIsBestSeller() != null) {
            criteriaList.add(Criteria.where("isBestSeller").is(filter.getIsBestSeller()));
        }
        if (!criteriaList.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(criteriaList.toArray(new Criteria[0])));
        }
        log.info("query...{}", query);
        return mongoTemplate.find(query, Product.class);
    }

    public Product getProductById(String id) {
        return productRepository.findById(id).orElse(null);
    }

    public Product createProduct(Product product) {
    	
        return productRepository.save(product);
    }

    public Product updateProductDetails(String id, Product incomingProduct) {
        Product existing = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found"));

        if (incomingProduct.getName() != null)
            existing.setName(incomingProduct.getName());

        if (incomingProduct.getDescription() != null)
            existing.setDescription(incomingProduct.getDescription());

        if (incomingProduct.getCategoryId() != null)
            existing.setCategoryId(incomingProduct.getCategoryId());

        if (incomingProduct.getSubCategoryId() != null)
            existing.setSubCategoryId(incomingProduct.getSubCategoryId());

        if (incomingProduct.getPrice() != null)
            existing.setPrice(incomingProduct.getPrice());
        
        if (incomingProduct.getMrp() != null)
            existing.setMrp(incomingProduct.getMrp());

        if (incomingProduct.getIsPopular() != null)
            existing.setIsPopular(incomingProduct.getIsPopular());

        if (incomingProduct.getIsBestSeller() != null)
            existing.setIsBestSeller(incomingProduct.getIsBestSeller());

        if (incomingProduct.getDeliveryTime() != null)
            existing.setDeliveryTime(incomingProduct.getDeliveryTime());
        return productRepository.save(existing);
    }
    
    public void deleteProductWithChildren(String id) {
    	log.info("id...{}",id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Delete attachments
        if (product.getAttachments() != null && !product.getAttachments().isEmpty()) {
            List<String> attachmentIds = product.getAttachments().stream()
                    .map(Attachment::getId)
                    .collect(Collectors.toList());
            attachmentRepository.deleteAllById(attachmentIds);
        }

        // Delete variants
        if (product.getVariants() != null && !product.getVariants().isEmpty()) {
            List<String> variantIds = product.getVariants().stream()
                    .map(Variant::getId)
                    .collect(Collectors.toList());
            variantRepository.deleteAllById(variantIds);
        }

        // Delete product
        productRepository.deleteById(id);
    }

    public Attachment uploadFile(MultipartFile file, String productId) {
    	try {
    		log.info("inside upload.....");
    		Map<String, String> response = awsUtil.uploadFile(file);
        	Attachment attachment = Attachment.builder().fileName(response.get("File Name")).fileUrl(response.get("File Url")).build();
        	Attachment savedAttachment = attachmentRepository.save(attachment);
        	Product product = productRepository.findById(productId).get();
        	List<Attachment> productAttachmets = product.getAttachments();
        	if(productAttachmets != null) {
        		productAttachmets.add(savedAttachment);
            	product.setAttachments(productAttachmets);
            	productRepository.save(product);
        	}else {
        		productAttachmets = new ArrayList<>();
        		productAttachmets.add(savedAttachment);
        		product.setAttachments(productAttachmets);
        		productRepository.save(product);
        	}
        	return savedAttachment;
    	} catch (Exception e) {
    		log.info(e.getMessage());
    		return null;
    	}
    }
    
    public Attachment catImageUpload(MultipartFile file, String categoryId) {
    	try {
    		Map<String, String> response = awsUtil.uploadFile(file);
        	Attachment attachment = Attachment.builder().fileName(response.get("File Name")).fileUrl(response.get("File Url")).build();
        	Attachment savedAttachment = attachmentRepository.save(attachment);
        	Category category = categoryRepository.findById(categoryId).get();
        	category.setImage(savedAttachment);
        	categoryRepository.save(category);
        	return savedAttachment;
    	} catch (Exception e) {
    		log.error(e.getMessage());
    		return null;
    	}
    }
    
    public Attachment subCatImageUpload(MultipartFile file, String subCategoryId) {
    	try {
    		Map<String, String> response = awsUtil.uploadFile(file);
        	Attachment attachment = Attachment.builder().fileName(response.get("File Name")).fileUrl(response.get("File Url")).build();
        	Attachment savedAttachment = attachmentRepository.save(attachment);
        	SubCategory subCategory = subCategoryRepository.findById(subCategoryId).get();
        	subCategory.setImage(savedAttachment);
        	subCategoryRepository.save(subCategory);
        	return savedAttachment;
    	} catch (Exception e) {
    		log.error(e.getMessage());
    		return null;
    	}
    }
    
    public Category createCategory(Category product) {
        return categoryRepository.save(product);
    }
    
    public SubCategory createSubCategory(SubCategory product) {
        return subCategoryRepository.save(product);
    }
    
    public List<CategoryDto> getAllCategories() {
    	List<Category> categories = categoryRepository.findAll();
    	return categories.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());   
    }
    public List<Category> getCategories() {
    	List<Category> categories = categoryRepository.findAll();
    	return categories;
    }
    
    public List<SubCategory> getSubCategories(String id) {
    	List<SubCategory> subcategoryDtos = subCategoryRepository.findByCategoryId(id);
    	return subcategoryDtos;
    }
    
    private CategoryDto mapToDto(Category category) {
        List<SubcategoryDto> subcategoryDtos = subCategoryRepository.findByCategoryId(category.getId()).stream()
            .map(subcategory -> new SubcategoryDto(
                subcategory.getId(),
                subcategory.getName()))
            .collect(Collectors.toList());
        return new CategoryDto(category.getId(), category.getName(), category.getImage(), subcategoryDtos);
    }
    
    public Banners saveBanner(Banners banner) {
    	return bannerRepository.save(banner);
    }
    
    public Address saveAddress(Address address) {
    	return addressRepository.save(address);
    }
    
    public SmallBanners saveSmallBanner(SmallBanners banner) {
    	return smallBannerRepository.save(banner);
    }
    
    public Attachment bannerImageUpload(MultipartFile file, String bannerId) {
    	try {
    		log.info("Helloo..."+ bannerId);
    		Map<String, String> response = awsUtil.uploadFile(file);
        	Attachment attachment = Attachment.builder().fileName(response.get("File Name")).fileUrl(response.get("File Url")).build();
        	Attachment savedAttachment = attachmentRepository.save(attachment);
        	Banners banner = bannerRepository.findById(bannerId).get();
        	log.info("Helloo...");
        	banner.setImage(savedAttachment);
        	bannerRepository.save(banner);
        	return savedAttachment;
    	} catch (Exception e) {
    		log.error(e.getMessage());
    		return null;
    	}
    }
    
    public Attachment smallBannerUpload(MultipartFile file, String bannerId) {
    	try {
    		log.info("Helloo..."+ bannerId);
    		Map<String, String> response = awsUtil.uploadFile(file);
        	Attachment attachment = Attachment.builder().fileName(response.get("File Name")).fileUrl(response.get("File Url")).build();
        	Attachment savedAttachment = attachmentRepository.save(attachment);
        	SmallBanners banner = smallBannerRepository.findById(bannerId).get();
        	log.info("Helloo...");
        	banner.setImage(savedAttachment);
        	smallBannerRepository.save(banner);
        	return savedAttachment;
    	} catch (Exception e) {
    		log.error(e.getMessage());
    		return null;
    	}
    }
    
//    public Product saveAttachment(Attachment attachment) {
//    	Attachment savedAttachment = attachmentRepository.save(attachment);
//    	Product product = productRepository.findById(attachment.getProductId()).get();
//    	List<Attachment> productAttachmets = product.getAttachments();
//    	productAttachmets.add(savedAttachment);
//    	product.setAttachments(productAttachmets);
//    	return product;
//    }
    
    public Variant saveVariant(Variant variant, String productId) {
    	try {
            Variant savedVariant = variantRepository.save(variant);
            List<AttributeDTO> attributes = variant.getAttributes();
            if (attributes != null) {
                attributes.forEach(attribute -> attribute.setVariantId(savedVariant.getId()));
                savedVariant.setAttributes(attributes);
            }
            Product product = productRepository.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));
            List<Variant> productVariants = product.getVariants();
            
            if (productVariants == null) {
                productVariants = new ArrayList<>();
            }
            productVariants.add(savedVariant);
            product.setVariants(productVariants);
            productRepository.save(product);

            return savedVariant;
        } catch (Exception e) {
            log.error("Error saving variant: {}", e.getMessage());
            return null;
        }
    }
    
    public Variant updateVariant(Variant updatedVariant, String variantId, String productId) {
        try {
            Variant existingVariant = variantRepository.findById(variantId)
                    .orElseThrow(() -> new RuntimeException("Variant not found"));

            existingVariant.setName(updatedVariant.getName());
            existingVariant.setSku(updatedVariant.getSku());
            existingVariant.setMrp(updatedVariant.getMrp());
            existingVariant.setDiscountedPrice(updatedVariant.getDiscountedPrice());
            existingVariant.setDescription(updatedVariant.getDescription());
            existingVariant.setSpecifications(updatedVariant.getSpecifications());
            existingVariant.setInventory(updatedVariant.getInventory());
            existingVariant.setAttachments(updatedVariant.getAttachments());
            existingVariant.setAttributes(updatedVariant.getAttributes());

            Variant savedVariant = variantRepository.save(existingVariant);

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            product.getVariants().replaceAll(v ->
                    v.getId().equals(variantId) ? savedVariant : v
            );

            productRepository.save(product);

            return savedVariant;

        } catch (Exception e) {
            log.error("Error updating variant: {}", e.getMessage());
            return null;
        }
    }
    
    public void deleteVariant(String productId, String variantId) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));

        List<Variant> variants = product.getVariants();
        variants.removeIf(v -> v.getId().equals(variantId));
        product.setVariants(variants);
        productRepository.save(product);

        variantRepository.deleteById(variantId);
    }
    
    public VariantAttributes saveAttribute(VariantAttributes attribute) {
        return attributeRepository.save(attribute);
    }
    
    public List<SubCategory> getAllSubCategories() {
    	List<SubCategory> categories = subCategoryRepository.findAll();
    	return categories;
    }
    
    public List<VariantAttributes> getAttributes() {
    	List<VariantAttributes> categories = attributeRepository.findAll();
    	return categories;
    }
    
    public List<Banners> getBanners() {
    	List<Banners> banners = bannerRepository.findAll();
    	return banners;
    }
    
    public List<SmallBanners> getSmallBanners() {
    	List<SmallBanners> banners = smallBannerRepository.findAll();
    	return banners;
    }
    
    public List<Address> getAddresses(String userId) {
    	List<Address> addresses = addressRepository.findByUserId(userId);
    	return addresses;
    }
    
    public void deleteWithChildren(String type, String id, String parentId) {

        switch (type.toLowerCase()) {

            case "product":
                deleteProductWithChildren(id);
                break;

            case "image":
                deleteImageWithCleanup(parentId, id);
                break;

            case "category":
                categoryRepository.deleteById(id);
                break;

            case "subcategory":
                subCategoryRepository.deleteById(id);
                break;

            case "variant":
                variantRepository.deleteById(id);
                break;

            case "banner":
                bannerRepository.deleteById(id);
                break;

            case "smallbanner":
                smallBannerRepository.deleteById(id);
                break;

            default:
                throw new RuntimeException("Invalid delete type");
        }
    }

    public void deleteImageWithCleanup(String parentId, String attachmentId) {

        if (parentId == null) {
            throw new RuntimeException("ParentId required for image delete");
        }

        // 1️⃣ Try Product
        Optional<Product> productOpt = productRepository.findById(parentId);
        if (productOpt.isPresent()) {
            deleteProductImage(productOpt.get(), attachmentId);
            return;
        }

        // 2️⃣ Try SubCategory
        Optional<SubCategory> subCatOpt = subCategoryRepository.findById(parentId);
        if (subCatOpt.isPresent()) {
            deleteSubCategoryImage(subCatOpt.get(), attachmentId);
            return;
        }

        // 3️⃣ Try Category
        Optional<Category> catOpt = categoryRepository.findById(parentId);
        if (catOpt.isPresent()) {
            deleteCategoryImage(catOpt.get(), attachmentId);
            return;
        }

        // 4️⃣ Try Variant
        Optional<Variant> variantOpt = variantRepository.findById(parentId);
        if (variantOpt.isPresent()) {
            deleteVariantImage(variantOpt.get(), attachmentId);
            return;
        }

        // 5️⃣ Try Banner
        Optional<Banners> bannerOpt = bannerRepository.findById(parentId);
        if (bannerOpt.isPresent()) {
            deleteBannerImage(bannerOpt.get(), attachmentId);
            return;
        }

         // 6️⃣ Try SmallBanner
        Optional<SmallBanners> smallBannerOpt = smallBannerRepository.findById(parentId);
        if (smallBannerOpt.isPresent()) {
            deleteSmallBannerImage(smallBannerOpt.get(), attachmentId);
            return;
        }


        throw new RuntimeException("Parent entity not found");
    }

    private void deleteProductImage(Product product, String attachmentId) {

        Attachment attachment = product.getAttachments().stream()
                .filter(att -> att.getId().toString().equals(attachmentId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Attachment not found"));

        awsUtil.deleteFile(attachment.getFileName());
        attachmentRepository.deleteById(attachmentId);

        product.getAttachments()
                .removeIf(att -> att.getId().toString().equals(attachmentId));

        productRepository.save(product);
    }

    private void deleteSubCategoryImage(SubCategory subCategory, String attachmentId) {

        Attachment image = subCategory.getImage();

        if (image == null || !image.getId().toString().equals(attachmentId)) {
            throw new RuntimeException("Image not found");
        }

        awsUtil.deleteFile(image.getFileName());
        attachmentRepository.deleteById(attachmentId);

        subCategory.setImage(null);
        subCategoryRepository.save(subCategory);
    }

  private void deleteVariantImage(Variant variant, String attachmentId) {

      // 1️⃣ Remove from Variant collection
      variant.getAttachments()
              .removeIf(att -> att.getId().equals(attachmentId));

      variantRepository.save(variant);

      // 2️⃣ Remove from Product embedded variant
      Product product = productRepository.findByVariantsId(variant.getId());

      if (product != null && product.getVariants() != null) {

          for (Variant v : product.getVariants()) {
              if (v.getId().equals(variant.getId())) {

                  if (v.getAttachments() != null) {
                      v.getAttachments()
                              .removeIf(att -> att.getId().equals(attachmentId));
                  }

                  break;
              }
          }

          productRepository.save(product);
      }

      // 3️⃣ Delete from attachment collection
      attachmentRepository.deleteById(attachmentId);
  }
    private void deleteBannerImage(Banners banner, String attachmentId) {

        Attachment image = banner.getImage();

        if (image == null || !image.getId().toString().equals(attachmentId)) {
            throw new RuntimeException("Banner image not found");
        }

        // Delete from AWS
        awsUtil.deleteFile(image.getFileName());

        // Delete from DB
        attachmentRepository.deleteById(attachmentId);

        // Remove relation
        banner.setImage(null);

        bannerRepository.save(banner);
    }
    private void deleteSmallBannerImage(SmallBanners banner, String attachmentId) {

        Attachment image = banner.getImage();

        if (image == null || !image.getId().toString().equals(attachmentId)) {
            throw new RuntimeException("Small banner image not found");
        }

        // Delete from AWS
        awsUtil.deleteFile(image.getFileName());

        // Delete from DB
        attachmentRepository.deleteById(attachmentId);

        // Remove relation
        banner.setImage(null);

        smallBannerRepository.save(banner);
    }


    private void deleteCategoryImage(Category category, String attachmentId) {

        Attachment image = category.getImage();

        if (image == null) {
            throw new RuntimeException("No image found in this category");
        }

        if (!image.getId().toString().equals(attachmentId)) {
            throw new RuntimeException("Image not found in this category");
        }

        // 1️⃣ Delete from AWS S3
        awsUtil.deleteFile(image.getFileName());

        // 2️⃣ Delete from attachment collection
        attachmentRepository.deleteById(attachmentId);

        // 3️⃣ Remove image from category
        category.setImage(null);

        // 4️⃣ Save updated category
        categoryRepository.save(category);
    }

    // 🔥 UPDATE BANNER
    public Banners updateBanner(String id, Banners updatedBanner) {

        Banners existing = bannerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Banner not found"));

        if (updatedBanner.getName() != null)
            existing.setName(updatedBanner.getName());

        if (updatedBanner.getDescription() != null)
            existing.setDescription(updatedBanner.getDescription());

        return bannerRepository.save(existing);
    }

    // 🔥 DELETE BANNER
    public void deleteBanner(String id) {

        Banners banner = bannerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Banner not found"));

        if (banner.getImage() != null) {

            Attachment image = banner.getImage();

            // Delete from AWS
            awsUtil.deleteFile(image.getFileName());

            // Delete from attachment collection
            attachmentRepository.deleteById(image.getId());
        }

        bannerRepository.deleteById(id);
    }

    // 🔥 UPDATE SMALL BANNER
    public SmallBanners updateSmallBanner(String id, SmallBanners updatedBanner) {

        SmallBanners existing = smallBannerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Small banner not found"));

        if (updatedBanner.getName() != null)
            existing.setName(updatedBanner.getName());

        if (updatedBanner.getDescription() != null)
            existing.setDescription(updatedBanner.getDescription());

        return smallBannerRepository.save(existing);
    }
    // 🔥 DELETE SMALL BANNER
    public void deleteSmallBanner(String id) {

        SmallBanners banner = smallBannerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Small banner not found"));

        if (banner.getImage() != null) {

            Attachment image = banner.getImage();

            // Delete from AWS
            awsUtil.deleteFile(image.getFileName());

            // Delete from attachment collection
            attachmentRepository.deleteById(image.getId());
        }

        smallBannerRepository.deleteById(id);
    }

	public Attachment variantImageUpload(MultipartFile file, String variantId) {
	    try {
	
	        Map<String, String> response = awsUtil.uploadFile(file);
	
	        Attachment attachment = Attachment.builder()
	                .fileName(response.get("File Name"))
	                .fileUrl(response.get("File Url"))
	                .build();
	
	        Attachment savedAttachment = attachmentRepository.save(attachment);
	
	        // 1️⃣ Update Variant Collection
	        Variant variant = variantRepository.findById(variantId)
	                .orElseThrow(() -> new RuntimeException("Variant not found"));
	
	        if (variant.getAttachments() == null) {
	            variant.setAttachments(new ArrayList<>());
	        }
	
	        variant.getAttachments().add(savedAttachment);
	        variantRepository.save(variant);
	
	        // 2️⃣ Update Embedded Variant Inside Product
	        Product product = productRepository.findByVariantsId(variantId);
	
	        if (product != null && product.getVariants() != null) {
	
	            for (Variant v : product.getVariants()) {
	                if (v.getId().equals(variantId)) {
	
	                    if (v.getAttachments() == null) {
	                        v.setAttachments(new ArrayList<>());
	                    }
	
	                    v.getAttachments().add(savedAttachment);
	                    break;
	                }
	            }
	
	            productRepository.save(product);
	        }
	
	        return savedAttachment;
	
	    } catch (Exception e) {
	        log.error("Variant image upload failed: " + e.getMessage());
	        return null;
	    }
	  }
	
	public String deleteSubCatById(String id) {

	    return subCategoryRepository.findById(id)
	            .map(subCategory -> {
	                subCategoryRepository.delete(subCategory);
	                return "SubCategory deleted successfully";
	            })
	            .orElseThrow(() -> new RuntimeException("SubCategory not found with id: " + id));
	}
}
