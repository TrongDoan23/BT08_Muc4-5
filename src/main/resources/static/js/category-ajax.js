/* Get category */
function loadCategories() {
  $.getJSON(contextPath + '/api/category', function (json) {
    var tr = [];
    for (var i = 0; i < json.length; i++) {
      tr.push('<tr>');
      tr.push('<td>' + json[i].categoryId + '</td>');
      tr.push('<td>' + imgTag(IMG_CATEGORY, json[i].icon, 60) + '</td>');
      tr.push('<td>' + esc(json[i].categoryName) + '</td>');
      tr.push('<td>'
        + '<a href="#" class="btn btn-outline-warning me-1 btn-edit" data-id="' + json[i].categoryId
        + '" data-name="' + esc(json[i].categoryName) + '" data-icon="' + esc(json[i].icon) + '"><i class="fa fa-edit"></i></a>'
        + '<a href="#" class="btn btn-outline-danger btn-delete" data-id="' + json[i].categoryId + '"><i class="fa fa-trash"></i></a></td>');
      tr.push('</tr>');
    }
    $('#tbCategory').html(tr.join('') || '<tr><td colspan="4" class="text-center text-muted">Chưa có Category</td></tr>');
  });
}

/* Add category */
function showCreateNewCategoryModal() {
  $('#new_categoryname').val('');
  $('#new_icon').val('');
  showModal('createCategoryModal');
}
$('form#addCategory').submit(function (e) {
  e.preventDefault();
  var formData = new FormData(this);
  $.ajax({
    url: contextPath + '/api/category/addCategory',
    type: 'POST',
    dataType: 'json',
    data: formData,
    success: function (data) {
      hideModal('createCategoryModal');
      showToast(data.message);
      loadCategories();
    },
    error: function (xhr) { showToast(errMsg(xhr), false); },
    cache: false,
    contentType: false,
    processData: false
  });
});

/* Edit */
$(document).on('click', '.btn-edit', function (e) {
  e.preventDefault();
  var b = $(this);
  $('#updateCategoryInfoModalId').text('Category ID: ' + b.data('id'));
  $('#updateCategoryInfoModalName').text('Category Name: ' + b.data('name'));
  $('#updateCategoryInfoModalIcon').text('Icon: ' + (b.data('icon') || ''));
  $('#categoryName_up').val(b.data('name'));
  $('#categoryId_up').val(b.data('id'));
  $('#icon_up').val('');
  showModal('updateCategoryInfoModal');
});
$('form#updateCategory').submit(function (e) {
  e.preventDefault();
  var formData = new FormData(this);
  $.ajax({
    url: contextPath + '/api/category/updateCategory',
    type: 'PUT',
    dataType: 'json',
    data: formData,
    success: function (data) {
      hideModal('updateCategoryInfoModal');
      showToast(data.message);
      loadCategories();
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
      url: contextPath + '/api/category/deleteCategory?categoryId=' + id,
      dataType: 'json',
      success: function () { showToast('Xóa thành công'); loadCategories(); },
      error: function (xhr) { showToast(errMsg(xhr), false); }
    });
  }
});

$(document).ready(loadCategories);
