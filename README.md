# Shop - AJAX RESTful API + GraphQL (Spring Boot 3.1.5, Java 17, SQL Server, Thymeleaf)

## Chạy
1. SQL Server: `CREATE DATABASE ShopDB;` rồi sửa user/password trong `src/main/resources/application.properties`.
2. `mvn spring-boot:run` (hoặc Run `ShopApplication.java` trong VS Code). Lần đầu app tự tạo bảng + dữ liệu mẫu.

## Mục 4 - AJAX với RESTful API (jQuery)
- /admin/category : danh sách / thêm / sửa / xóa Category (modal Bootstrap)
- /admin/product  : CRUD Product (bài tập thêm)
- API: /api/category (GET, POST getCategory/addCategory, PUT updateCategory, DELETE deleteCategory),
       /api/product  (GET, POST getProduct/addProduct, PUT updateProduct, DELETE deleteProduct)
- Ảnh: /admin/categories/images/{file}, /admin/products/images/{file}

## Mục 5 - GraphQL (endpoint /apis/graphql, giao diện /graphiql)
- /home : tất cả product giá thấp -> cao (productsByPriceAsc) + lọc theo category (productsByCategoryId)
- /graphql/category, /graphql/product : CRUD + tìm kiếm + phân trang (categoriesPage / productsPage)
- Schema: src/main/resources/graphql/category.graphqls, product.graphqls

Swagger: /swagger-ui.html
"# BT08_Muc4-5" 
