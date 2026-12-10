package vn.iotstar.graphql;

import java.util.Date;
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
import vn.iotstar.entity.Product;
import vn.iotstar.model.ProductModel;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;

@Controller
public class ProductGraphQLController {

	private final IProductService productService;
	private final ICategoryService categoryService;

	public ProductGraphQLController(IProductService productService, ICategoryService categoryService) {
		this.productService = productService;
		this.categoryService = categoryService;
	}

	@QueryMapping
	public List<Product> products() {
		return productService.findAll();
	}

	@QueryMapping
	public Product productById(@Argument Long id) {
		return productService.findById(id).orElse(null);
	}

	@QueryMapping
	public List<Product> productsByPriceAsc() {
		return productService.findAllByPriceAsc();
	}

	@QueryMapping
	public List<Product> productsByCategoryId(@Argument Long categoryId) {
		return productService.findByCategoryId(categoryId);
	}

	@QueryMapping
	public Page<Product> productsPage(@Argument String name, @Argument int page, @Argument int size) {
		return productService.findByProductNameContaining(name,
				PageRequest.of(page, size, Sort.by("productId").descending()));
	}

	@MutationMapping
	public Product createProduct(@Argument ProductModel product) {
		Product p = new Product();
		p.setCreateDate(new Date());
		return productService.save(apply(p, product));
	}

	@MutationMapping
	public Product updateProduct(@Argument ProductModel product) {
		Product p = productService.findById(product.getProductId())
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Product"));
		return productService.save(apply(p, product));
	}

	@MutationMapping
	public Product deleteProductById(@Argument Long id) {
		Product p = productService.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Product"));
		productService.delete(p);
		return p;
	}

	private Product apply(Product p, ProductModel m) {
		Category c = categoryService.findById(m.getCategoryId())
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category"));
		p.setProductName(m.getProductName());
		p.setQuantity(m.getQuantity() == null ? 0 : m.getQuantity());
		p.setUnitPrice(m.getUnitPrice() == null ? 0 : m.getUnitPrice());
		p.setDescription(m.getDescription());
		p.setDiscount(m.getDiscount() == null ? 0 : m.getDiscount());
		p.setStatus((short) (m.getStatus() == null ? 1 : m.getStatus()));
		if (StringUtils.hasText(m.getImages())) {
			p.setImages(m.getImages());
		}
		p.setCategory(c);
		return p;
	}
}
