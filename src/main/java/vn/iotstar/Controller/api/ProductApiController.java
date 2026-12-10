package vn.iotstar.Controller.api;

import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.tags.Tag;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;
import vn.iotstar.service.IStorageService;

@Tag(name = "Product API", description = "CRUD Product")
@RestController
@RequestMapping(path = "/api/product")
public class ProductApiController {

	@Autowired
	IProductService productService;
	@Autowired
	ICategoryService categoryService;
	@Autowired
	IStorageService storageService;

	@GetMapping
	public ResponseEntity<?> getAllProduct() {
		return new ResponseEntity<Response>(new Response(true, "Thành công", productService.findAll()),
				HttpStatus.OK);
	}

	@PostMapping(path = "/getProduct")
	public ResponseEntity<?> getProduct(@Validated @RequestParam("id") Long id) {
		Optional<Product> p = productService.findById(id);
		if (p.isPresent()) {
			return new ResponseEntity<Response>(new Response(true, "Thành công", p.get()), HttpStatus.OK);
		}
		return new ResponseEntity<Response>(new Response(false, "Không tìm thấy Product", null),
				HttpStatus.NOT_FOUND);
	}

	@PostMapping(path = "/addProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> addProduct(@Validated @RequestParam("productName") String productName,
			@RequestParam(value = "imageFile", required = false) MultipartFile productImages,
			@Validated @RequestParam("unitPrice") Double productPrice,
			@Validated @RequestParam("discount") Double promotionalPrice,
			@Validated @RequestParam("description") String productDescription,
			@Validated @RequestParam("categoryId") Long categoryId,
			@Validated @RequestParam("quantity") Integer quantity,
			@Validated @RequestParam("status") Short status) {

		Optional<Product> optProduct = productService.findByProductName(productName);
		if (optProduct.isPresent()) {
			return new ResponseEntity<Response>(
					new Response(false, "Sản phẩm này đã tồn tại trong hệ thống", optProduct.get()),
					HttpStatus.BAD_REQUEST);
		}
		Optional<Category> cate = categoryService.findById(categoryId);
		if (cate.isEmpty()) {
			return new ResponseEntity<Response>(new Response(false, "Không tìm thấy Category", null),
					HttpStatus.BAD_REQUEST);
		}
		Product product = new Product();
		product.setCreateDate(new Date());
		fill(product, productName, productImages, productPrice, promotionalPrice, productDescription, cate.get(),
				quantity, status);
		productService.save(product);
		return new ResponseEntity<Response>(new Response(true, "Thêm thành công", product), HttpStatus.OK);
	}

	@PutMapping(path = "/updateProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> updateProduct(@Validated @RequestParam("productId") Long productId,
			@Validated @RequestParam("productName") String productName,
			@RequestParam(value = "imageFile", required = false) MultipartFile productImages,
			@Validated @RequestParam("unitPrice") Double productPrice,
			@Validated @RequestParam("discount") Double promotionalPrice,
			@Validated @RequestParam("description") String productDescription,
			@Validated @RequestParam("categoryId") Long categoryId,
			@Validated @RequestParam("quantity") Integer quantity,
			@Validated @RequestParam("status") Short status) {

		Optional<Product> optProduct = productService.findById(productId);
		Optional<Category> cate = categoryService.findById(categoryId);
		if (optProduct.isEmpty() || cate.isEmpty()) {
			return new ResponseEntity<Response>(new Response(false, "Không tìm thấy Product hoặc Category", null),
					HttpStatus.BAD_REQUEST);
		}
		Product product = optProduct.get();
		fill(product, productName, productImages, productPrice, promotionalPrice, productDescription, cate.get(),
				quantity, status);
		productService.save(product);
		return new ResponseEntity<Response>(new Response(true, "Cập nhật thành công", product), HttpStatus.OK);
	}

	@DeleteMapping(path = "/deleteProduct")
	public ResponseEntity<?> deleteProduct(@Validated @RequestParam("productId") Long productId) {
		Optional<Product> optProduct = productService.findById(productId);
		if (optProduct.isEmpty()) {
			return new ResponseEntity<Response>(new Response(false, "Không tìm thấy Product", null),
					HttpStatus.BAD_REQUEST);
		}
		productService.delete(optProduct.get());
		return new ResponseEntity<Response>(new Response(true, "Xóa thành công", optProduct.get()), HttpStatus.OK);
	}

	private void fill(Product p, String name, MultipartFile image, Double price, Double discount, String desc,
			Category cate, Integer quantity, Short status) {
		// kiểm tra tồn tại file, lưu file
		if (image != null && !image.isEmpty()) {
			String uuString = UUID.randomUUID().toString();
			p.setImages(storageService.getSorageFilename(image, uuString));
			storageService.store(image, p.getImages());
		}
		p.setProductName(name);
		p.setUnitPrice(price);
		p.setDiscount(discount);
		p.setDescription(desc);
		p.setQuantity(quantity);
		p.setStatus(status);
		p.setCategory(cate);
	}
}
