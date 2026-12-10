package vn.iotstar.entity;

import java.io.Serializable;
import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Products")
public class Product implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long productId;

	@Column(length = 500, columnDefinition = "nvarchar(500) not null")
	private String productName;

	@Column(nullable = false)
	private int quantity;

	@Column(nullable = false)
	private double unitPrice;

	@Column(length = 200)
	private String images;

	@Column(columnDefinition = "nvarchar(500) not null")
	private String description;

	@Column(nullable = false)
	private double discount;

	@Temporal(TemporalType.TIMESTAMP)
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createDate;

	@Column(nullable = false)
	private short status;

	@JsonIgnore
	@ManyToOne
	@JoinColumn(name = "categoryId")
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Category category;

	// hiển thị thêm thông tin loại sản phẩm trong JSON (category bị @JsonIgnore)
	@JsonProperty("categoryId")
	public Long getCategoryId() {
		return category != null ? category.getCategoryId() : null;
	}

	@JsonProperty("categoryName")
	public String getCategoryName() {
		return category != null ? category.getCategoryName() : null;
	}
}
