package vn.iotstar.Controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

	// Mục 5: trang home lấy dữ liệu bằng GraphQL + AJAX
	@GetMapping({ "/", "/home" })
	public String home() {
		return "home";
	}

	// Mục 4: AJAX + RESTful API
	@GetMapping("/admin/category")
	public String categoryAjax() {
		return "admin/category";
	}

	@GetMapping("/admin/product")
	public String productAjax() {
		return "admin/product";
	}

	// Mục 5: AJAX + GraphQL (CRUD, tìm kiếm, phân trang)
	@GetMapping("/graphql/category")
	public String categoryGql() {
		return "graphql/category";
	}

	@GetMapping("/graphql/product")
	public String productGql() {
		return "graphql/product";
	}
}
