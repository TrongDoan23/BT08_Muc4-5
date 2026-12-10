package vn.iotstar.Controller.api;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.tags.Tag;
import vn.iotstar.model.Response;
import vn.iotstar.service.IStorageService;

@Tag(name = "File API", description = "Xem ảnh và upload ảnh")
@RestController
public class FileController {

	@Autowired
	private IStorageService storageService;

	// ảnh category: /admin/categories/images/{filename}, ảnh product: /admin/products/images/{filename}
	@GetMapping({ "/admin/categories/images/{filename:.+}", "/admin/products/images/{filename:.+}" })
	public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
		return ResponseEntity.ok(storageService.loadAsResource(filename));
	}

	// upload ảnh, trả về tên file (GraphQL chỉ gửi tên file trong mutation)
	@PostMapping("/api/upload")
	public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file) {
		if (file.isEmpty()) {
			return new ResponseEntity<Response>(new Response(false, "File rỗng", null), HttpStatus.BAD_REQUEST);
		}
		String name = storageService.getSorageFilename(file, UUID.randomUUID().toString());
		storageService.store(file, name);
		return ResponseEntity.ok(new Response(true, "Upload thành công", name));
	}
}
