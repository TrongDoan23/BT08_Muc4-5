var $f = $('#formProduct');
function field(n) { return $f.find('[name=' + n + ']'); }

/* nạp danh sách category vào select */
function loadCategoryOptions() {
  $.getJSON(contextPath + '/api/category', function (json) {
    var op = [];
    for (var i = 0; i < json.length; i++)
      op.push('<option value="' + json[i].categoryId + '">' + esc(json[i].categoryName) + '</option>');
    $('#categoryId').html(op.join(''));
  });
}

/* Get product */
function loadProducts() {
  $.getJSON(contextPath + '/api/product', function (json) {
    var list = json.body, tr = [];
    for (var i = 0; i < list.length; i++) {
      var p = list[i];
      tr.push('<tr>');
      tr.push('<td>' + p.productId + '</td>');
      tr.push('<td>' + imgTag(IMG_PRODUCT, p.images, 50) + '</td>');
      tr.push('<td>' + esc(p.productName) + '</td>');
      tr.push('<td>' + p.quantity + '</td>');
      tr.push('<td>' + money(p.unitPrice) + '</td>');
      tr.push('<td>' + p.discount + '%</td>');
      tr.push('<td>' + esc(p.categoryName) + '</td>');
      tr.push('<td>' + (p.status == 1 ? '<span class="badge bg-success">Bán</span>' : '<span class="badge bg-secondary">Ngừng</span>') + '</td>');
      tr.push('<td><a href="#" class="btn btn-outline-warning me-1 btn-edit" data-id="' + p.productId + '"><i class="fa fa-edit"></i></a>'
        + '<a href="#" class="btn btn-outline-danger btn-delete" data-id="' + p.productId + '"><i class="fa fa-trash"></i></a></td>');
      tr.push('</tr>');
    }
    $('#tbProduct').html(tr.join('') || '<tr><td colspan="9" class="text-center text-muted">Chưa có Product</td></tr>');
  });
}

/* Add */
function showCreateProductModal() {
  $f[0].reset();
  $('#productId').val('');
  $('#productModalTitle').text('Add Product');
  showModal('productModal');
}

/* Edit */
$(document).on('click', '.btn-edit', function (e) {
  e.preventDefault();
  $.ajax({
    url: contextPath + '/api/product/getProduct?id=' + $(this).data('id'),
    type: 'POST', dataType: 'json',
    success: function (res) {
      var p = res.body;
      $f[0].reset();
      $('#productId').val(p.productId);
      field('productName').val(p.productName);
      field('quantity').val(p.quantity);
      field('unitPrice').val(p.unitPrice);
      field('discount').val(p.discount);
      field('status').val(p.status);
      field('categoryId').val(p.categoryId);
      field('description').val(p.description);
      $('#productModalTitle').text('Update Product');
      showModal('productModal');
    },
    error: function (xhr) { showToast(errMsg(xhr), false); }
  });
});

/* Submit: thêm (POST) hoặc cập nhật (PUT) */
$f.submit(function (e) {
  e.preventDefault();
  var isUpdate = $('#productId').val() !== '';
  var formData = new FormData(this);
  if (!isUpdate) formData.delete('productId');
  $.ajax({
    url: contextPath + (isUpdate ? '/api/product/updateProduct' : '/api/product/addProduct'),
    type: isUpdate ? 'PUT' : 'POST',
    dataType: 'json',
    data: formData,
    success: function (data) {
      hideModal('productModal');
      showToast(data.message);
      loadProducts();
    },
    error: function (xhr) { showToast(errMsg(xhr), false); },
    cache: false,
    contentType: false,
    processData: false
  });
});

/* Delete */
$(document).on('click', '.btn-delete', function (e) {
  e.preventDefault();
  var id = $(this).data('id');
  if (confirm('Do you really want to delete record?')) {
    $.ajax({
      type: 'DELETE',
      url: contextPath + '/api/product/deleteProduct?productId=' + id,
      dataType: 'json',
      success: function (res) { showToast(res.message); loadProducts(); },
      error: function (xhr) { showToast(errMsg(xhr), false); }
    });
  }
});

$(document).ready(function () { loadCategoryOptions(); loadProducts(); });
