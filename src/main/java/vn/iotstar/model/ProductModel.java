package vn.iotstar.model;

import lombok.Data;

// dùng làm @Argument cho GraphQL (ProductInput)
@Data
public class ProductModel {
	private Long productId;
	private String productName;
	private Integer quantity;
	private Double unitPrice;
	private String images;
	private String description;
	private Double discount;
	private Integer status;
	private Long categoryId;
}
