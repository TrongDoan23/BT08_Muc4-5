package vn.iotstar.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import vn.iotstar.entity.Product;

public interface IProductService {
	List<Product> findAll();

	// product giá từ thấp đến cao
	List<Product> findAllByPriceAsc();

	// product của 1 category (giá từ thấp đến cao)
	List<Product> findByCategoryId(Long categoryId);

	Page<Product> findByProductNameContaining(String name, Pageable pageable);

	Optional<Product> findById(Long id);

	Optional<Product> findByProductName(String name);

	Optional<Product> findByCreateDate(Date createAt);

	<S extends Product> S save(S entity);

	void delete(Product entity);

	long count();
}
