package vn.iotstar.Controller.api;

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
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IStorageService;

@Tag(name = "Category API", description = "CRUD Category")
@RestController
@RequestMapping(path = "/api/category")
public class CategoryAPIController {

	@Autowired
	private ICategoryService categoryService;

	@Autowired
	private IStorageService storageService;

	// trả về mảng JSON để $.getJSON dùng trực tiếp: json[i].categoryId ...
	@GetMapping
	public ResponseEntity<?> getAllCategory() {
		return ResponseEntity.ok().body(categoryService.findAll());
	}

	@PostMapping(path = "/getCategory")
	public ResponseEntity<?> getCategory(@Validated @RequestParam("id") Long id) {
		Optional<Category> category = categoryService.findById(id);
		if (category.isPresent()) {
			return new ResponseEntity<Response>(new Response(true, "Thành công", category.get()), HttpStatus.OK);
		}
		return new ResponseEntity<Response>(new Response(false, "Thất bại", null), HttpStatus.NOT_FOUND);
	}

	@PostMapping(path = "/addCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> addCategory(@Validated @RequestParam("categoryName") String categoryName,
			@RequestParam(value = "icon", required = false) MultipartFile icon) {
		Optional<Category> optCategory = categoryService.findByCategoryName(categoryName);
		if (optCategory.isPresent()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Category đã tồn tại trong hệ thống");
		}
		Category category = new Category();
		// kiểm tra tồn tại file, lưu file
		if (icon != null && !icon.isEmpty()) {
			String uuString = UUID.randomUUID().toString();
			category.setIcon(storageService.getSorageFilename(icon, uuString));
			storageService.store(icon, category.getIcon());
		}
		category.setCategoryName(categoryName);
		categoryService.save(category);
		return new ResponseEntity<Response>(new Response(true, "Thêm thành công", category), HttpStatus.OK);
	}

	@PutMapping(path = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> updateCategory(@Validated @RequestParam("categoryId") Long categoryId,
			@Validated @RequestParam("categoryName") String categoryName,
			@RequestParam(value = "icon", required = false) MultipartFile icon) {
		Optional<Category> optCategory = categoryService.findById(categoryId);
		if (optCategory.isEmpty()) {
			return new ResponseEntity<Response>(new Response(false, "Không tìm thấy Category", null),
					HttpStatus.BAD_REQUEST);
		}
		Category category = optCategory.get();
		if (icon != null && !icon.isEmpty()) {
			String uuString = UUID.randomUUID().toString();
			category.setIcon(storageService.getSorageFilename(icon, uuString));
			storageService.store(icon, category.getIcon());
		}
		category.setCategoryName(categoryName);
		categoryService.save(category);
		return new ResponseEntity<Response>(new Response(true, "Cập nhật thành công", category), HttpStatus.OK);
	}

	@DeleteMapping(path = "/deleteCategory")
	public ResponseEntity<?> deleteCategory(@Validated @RequestParam("categoryId") Long categoryId) {
		Optional<Category> optCategory = categoryService.findById(categoryId);
		if (optCategory.isEmpty()) {
			return new ResponseEntity<Response>(new Response(false, "Không tìm thấy Category", null),
					HttpStatus.BAD_REQUEST);
		}
		categoryService.delete(optCategory.get());
		return ResponseEntity.ok().body(optCategory.get());
	}
}
