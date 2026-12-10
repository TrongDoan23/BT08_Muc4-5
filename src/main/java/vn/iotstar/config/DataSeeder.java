package vn.iotstar.config;

import java.util.Date;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

// dữ liệu mẫu khi bảng còn trống
@Configuration
public class DataSeeder {
	@Bean
	CommandLineRunner seed(CategoryRepository cr, ProductRepository pr) {
		return args -> {
			if (cr.count() > 0) return;
			Category a = new Category(null, "Quần áo nam", null, null);
			Category b = new Category(null, "Quần áo nữ", null, null);
			Category c = new Category(null, "Phụ kiện", null, null);
			cr.save(a); cr.save(b); cr.save(c);
			add(pr, "Áo thun nam basic", 50, 150000, 0, a);
			add(pr, "Quần jean nam", 30, 350000, 10, a);
			add(pr, "Váy hoa nữ", 20, 280000, 5, b);
			add(pr, "Áo sơ mi nữ", 40, 220000, 0, b);
			add(pr, "Nón lưỡi trai", 100, 90000, 0, c);
			add(pr, "Thắt lưng da", 25, 180000, 15, c);
		};
	}

	private void add(ProductRepository pr, String name, int qty, double price, double discount, Category cat) {
		Product p = new Product();
		p.setProductName(name);
		p.setQuantity(qty);
		p.setUnitPrice(price);
		p.setDescription("Sản phẩm " + name);
		p.setDiscount(discount);
		p.setStatus((short) 1);
		p.setCreateDate(new Date());
		p.setCategory(cat);
		pr.save(p);
	}
}
