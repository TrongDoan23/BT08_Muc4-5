package vn.iotstar.model;

import lombok.Data;

// dùng làm @Argument cho GraphQL (CategoryInput)
@Data
public class CategoryModel {
	private Long categoryId;
	private String categoryName;
	private String icon;
}
