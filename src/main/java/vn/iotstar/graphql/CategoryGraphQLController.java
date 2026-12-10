package vn.iotstar.graphql;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;

import vn.iotstar.entity.Category;
import vn.iotstar.model.CategoryModel;
import vn.iotstar.service.ICategoryService;

@Controller
public class CategoryGraphQLController {

	private final ICategoryService categoryService;

	public CategoryGraphQLController(ICategoryService categoryService) {
		this.categoryService = categoryService;
	}

	@QueryMapping
	public List<Category> categories() {
		return categoryService.findAll();
	}

	@QueryMapping
	public Category categoryById(@Argument Long id) {
		return categoryService.findById(id).orElse(null);
	}

	@QueryMapping
	public List<Category> categoriesByName(@Argument String name) {
		return categoryService.findByCategoryNameContaining(name);
	}

	@QueryMapping
	public Page<Category> categoriesPage(@Argument String name, @Argument int page, @Argument int size) {
		return categoryService.findByCategoryNameContaining(name == null ? "" : name,
				PageRequest.of(page, size, Sort.by("categoryId").descending()));
	}

	@MutationMapping
	public Category createCategory(@Argument CategoryModel category) {
		if (categoryService.findByCategoryName(category.getCategoryName()).isPresent()) {
			throw new IllegalArgumentException("Category đã tồn tại trong hệ thống");
		}
		Category c = new Category();
		c.setCategoryName(category.getCategoryName());
		c.setIcon(category.getIcon());
		return categoryService.save(c);
	}

	@MutationMapping
	public Category updateCategory(@Argument CategoryModel category) {
		Category c = categoryService.findById(category.getCategoryId())
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category"));
		c.setCategoryName(category.getCategoryName());
		if (StringUtils.hasText(category.getIcon())) {
			c.setIcon(category.getIcon());
		}
		return categoryService.save(c);
	}

	@MutationMapping
	public Category deleteCategoryById(@Argument Long id) {
		Category c = categoryService.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category"));
		categoryService.delete(c);
		return c;
	}
}
