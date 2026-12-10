var SIZE = 5, page = 0, keyword = '', rows = [];

function load() {
  gql('query($name: String, $page: Int!, $size: Int!) {'
    + ' categoriesPage(name: $name, page: $page, size: $size) {'
    + '   content { categoryId categoryName icon } number totalPages totalElements } }',
    {name: keyword, page: page, size: SIZE})
    .then(function (data) {
      var d = data.categoriesPage;
      rows = d.content;
      var h = rows.map(function (c) {
        return '<tr><td>' + c.categoryId + '</td><td>' + imgTag(IMG_CATEGORY, c.icon, 50) + '</td><td>' + esc(c.categoryName) + '</td>'
          + '<td><button class="btn btn-sm btn-outline-warning me-1" onclick="openEdit(\'' + c.categoryId + '\')"><i class="fa fa-edit"></i></button>'
          + '<button class="btn btn-sm btn-outline-danger" onclick="del(\'' + c.categoryId + '\')"><i class="fa fa-trash"></i></button></td></tr>';
      }).join('');
      $('#tbody').html(h || '<tr><td colspan="4" class="text-center text-muted">Không có dữ liệu</td></tr>');
      renderPager($('#pager'), d.number, d.totalPages, function (p) { page = p; load(); });
    })
    .catch(function (e) { showToast(e.message, false); });
}

function openAdd() {
  $('#modalTitle').text('Thêm Category');
  $('#categoryId').val(''); $('#categoryName').val(''); $('#icon').val('');
  $('#preview').addClass('d-none');
  showModal('formModal');
}

function openEdit(id) {
  var c = rows.filter(function (x) { return x.categoryId == id; })[0];
  $('#modalTitle').text('Sửa Category');
  $('#categoryId').val(c.categoryId); $('#categoryName').val(c.categoryName); $('#icon').val('');
  if (c.icon) $('#preview').attr('src', IMG_CATEGORY + c.icon).removeClass('d-none');
  else $('#preview').addClass('d-none');
  showModal('formModal');
}

async function save() {
  var id = $('#categoryId').val();
  var name = $('#categoryName').val().trim();
  if (!name) return showToast('Vui lòng nhập tên Category', false);
  try {
    var input = {categoryName: name};
    if ($('#icon')[0].files[0]) input.icon = await uploadFile($('#icon')[0].files[0]);
    if (id) {
      input.categoryId = id;
      await gql('mutation($c: CategoryInput) { updateCategory(category: $c) { categoryId } }', {c: input});
      showToast('Cập nhật thành công');
    } else {
      await gql('mutation($c: CategoryInput) { createCategory(category: $c) { categoryId } }', {c: input});
      showToast('Thêm thành công');
    }
    hideModal('formModal'); load();
  } catch (e) { showToast(e.message, false); }
}

function del(id) {
  if (!confirm('Xóa Category này? (các Product thuộc Category cũng bị xóa)')) return;
  gql('mutation($id: ID!) { deleteCategoryById(id: $id) { categoryId } }', {id: String(id)})
    .then(function () { showToast('Xóa thành công'); page = 0; load(); })
    .catch(function (e) { showToast(e.message, false); });
}

$('#btnSearch').on('click', function () { keyword = $('#keyword').val().trim(); page = 0; load(); });
$('#keyword').on('keydown', function (e) { if (e.key === 'Enter') $('#btnSearch').click(); });
$(document).ready(load);
