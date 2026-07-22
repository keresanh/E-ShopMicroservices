package eshopProduct.productService.service;

import eshopProduct.productService.dao.CategoryDao;
import eshopProduct.productService.dao.ProductDao;
import eshopProduct.productService.exeption.ShopNotFoundException;
import eshopProduct.productService.exeption.ValidationException;
import eshopProduct.productService.model.Category;
import eshopProduct.productService.model.Product;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Service for managing product categories and their hierarchy.
 * Handles CRUD operations, tree structures (subcategories),
 * linking products, and cache management.
 */
@Service
public class CategoryService {
    private final CategoryDao categoryDao;
    private final ProductDao productDao;


    public CategoryService(CategoryDao categoryDao, ProductDao productDao) {
        this.categoryDao = categoryDao;
        this.productDao = productDao;
    }

    /**
     * Helper method to ensure a category exists in the database.
     */
    private Category requireCategory(Integer categoryId) {
        final Category c = categoryDao.find(categoryId);
        if (c == null) throw ShopNotFoundException.create("category not found: ", categoryId);
        return c;
    }

    /**
     * Helper method to ensure a product exists in the database.
     */
    private Product requireProduct(Integer productId) {
        final Product p = productDao.find(productId);
        if (p == null) throw ShopNotFoundException.create("product not found: ", productId);
        return p;
    }

    /**
     * Finds a category by its ID.
     *
     * @param id the unique identifier of the category
     * @return the found Category entity, or null if not found
     */
    @Cacheable(value = "category", key = "#id")
    @Transactional(readOnly = true)
    public Category findCategoryById(Integer id) {
        return categoryDao.find(id);
    }

    /**
     * Returns a list of all existing categories.
     *
     * @return list of all Category entities
     */
    @Cacheable(value = "categories")
    @Transactional(readOnly = true)
    public List<Category> findAllCategories() {
        return categoryDao.findAll();
    }

    /**
     * Links a product to a category.
     * Since the relationship is Many-to-Many, it updates both sides.
     *
     * @param productId ID of the product to link
     * @param categoryId ID of the target category
     */
    @CacheEvict(value = {"categories", "category", "products", "product"}, allEntries = true)
    @Transactional
    public void addProductToCategory(Integer productId, Integer categoryId) {
        final Category category = requireCategory(categoryId);
        final Product product = requireProduct(productId);

        if (category.getProducts().contains(product)) {
            return;
        }

        category.getProducts().add(product);
        product.getCategories().add(category);

        productDao.update(product);
        categoryDao.update(category);
    }

    /**
     * Unlinks a product from a specific category.
     *
     * @param productId ID of the product to unlink
     * @param categoryId ID of the category from which the product will be removed
     */
    @CacheEvict(value = {"categories", "category", "products", "product"}, allEntries = true)
    @Transactional
    public void removeProductFromCategory(Integer productId, Integer categoryId) {
        final Category category = requireCategory(categoryId);
        final Product product = requireProduct(productId);

        if (!category.getProducts().remove(product)) return;

        product.getCategories().remove(category);

        productDao.update(product);
        categoryDao.update(category);
    }

    /**
     * Organizes categories into a tree structure.
     * @param categoryId The ID of the parent category.
     * @param childCategoryId The ID of the category to be placed under the parent.
     */
    @CacheEvict(value = {"categories", "category"}, allEntries = true)
    @Transactional
    public void moveCategoryToSubcategory(Integer categoryId, Integer childCategoryId) {
        final Category parentCategory = requireCategory(categoryId);
        final Category childCategory  = requireCategory(childCategoryId);

        if (parentCategory.equals(childCategory)) {
            throw new ValidationException("category cannot be parent of itself");
        }

        Category current = parentCategory;
        while (current != null) {
            if (current.equals(childCategory)) {
                throw new ValidationException("parent is a descendant of child");
            }
            current = current.getParentCategory();
        }

        if (Objects.equals(childCategory.getParentCategory(), parentCategory)) {
            return;
        }

        final Category oldParent = childCategory.getParentCategory();
        if (oldParent != null) {
            if (oldParent.getSubCategories() != null) {
                oldParent.getSubCategories().remove(childCategory);
            }
            categoryDao.update(oldParent);
        }

        childCategory.setParentCategory(parentCategory);

        if (parentCategory.getSubCategories() == null) {
            parentCategory.setSubCategories(new HashSet<>());
        }

        parentCategory.getSubCategories().add(childCategory);
        categoryDao.update(parentCategory);

        categoryDao.update(childCategory);
    }

    /**
     * Recursively lists all products in a category and all its subcategories.
     * @param categoryId Root category to start the search from.
     * @return Set of all products found in the hierarchy.
     */
    @Cacheable(value = "categories", key = "'listProducts:' + #categoryId")
    @Transactional(readOnly = true) //we must not change the list of products during listing
    public Set<Product> listProducts(Integer categoryId) {
        final Category root = requireCategory(categoryId);
        final Set<Product> products = new HashSet<>();

        if (root.getProducts() != null) {
            products.addAll(root.getProducts());
        }

        // if category has a Subcategory we are visiting each of them
        if (root.getSubCategories() != null) {
            for (Category sub : root.getSubCategories()) {
                //adding products from Subcategory
                products.addAll(listProducts(sub.getId()));
            }
        }

        return products;
    }

    /**
     * Creates and persists a new category.
     *
     * @param category the category entity to create
     * @return the created and persisted Category entity
     */
    @CacheEvict(value = {"categories", "category"}, allEntries = true)
    @Transactional
    public Category createCategory(Category category) {
        if (category == null) {
            throw new ValidationException("Category must not be null");
        }

        if (category.getName() == null || category.getName().isBlank()) {
            throw new ValidationException("category name must not be empty");
        }

        categoryDao.persist(category);
        return category;
    }

    /**
     * Updates an existing category's information (name and hierarchy).
     *
     * @param updated the category data wrapper containing the updated information and ID
     */
    @CacheEvict(value = {"categories", "category"}, allEntries = true)
    @Transactional
    public void editCategory(Category updated) {
        if (updated == null || updated.getId() == null) {
            throw new ValidationException("Update data must include an ID");
        }

        if (updated.getName() == null || updated.getName().isBlank()) {
            throw new ValidationException("category name must not be empty");
        }

        Category existing = requireCategory(updated.getId());

        existing.setName(updated.getName());

        categoryDao.update(existing);
    }

    /**
     * Deletes a category from the system.
     */
    @CacheEvict(value = {"categories", "category"}, allEntries = true)
    @Transactional
    public void removeCategory(Integer categoryId) {
        Category category = requireCategory(categoryId);
        categoryDao.delete(category);
    }
}
