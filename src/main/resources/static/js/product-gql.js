var SIZE = 5, page = 0, keyword = '', rows = [];

function loadCategoryOptions() {
  gql('{ categories { categoryId categoryName } }').then(function (d) {
    $('#categoryId').html(d.categories.map(function (c) {
      return '<option value="' + c.categoryId + '">' + esc(c.categoryName) + '</option>';
    }).join(''));
  }).catch(function (e) { showToast(e.message, false); });
}

function load() {
  gql('query($name: String, $page: Int!, $size: Int!) {'
    + ' productsPage(name: $name, page: $page, size: $size) {'
    + '   content { productId productName quantity unitPrice images description discount status category { categoryId categoryName } }'
    + '   number totalPages totalElements } }',
    {name: keyword, page: page, size: SIZE})
    .then(function (data) {
      var d = data.productsPage;
      rows = d.content;
      var h = rows.map(function (p) {
        return '<tr><td>' + p.productId + '</td><td>' + imgTag(IMG_PRODUCT, p.images, 50) + '</td><td>' + esc(p.productName) + '</td>'
          + '<td>' + p.quantity + '</td><td>' + money(p.unitPrice) + '</td><td>' + p.discount + '%</td>'
          + '<td>' + esc(p.category ? p.category.categoryName : '') + '</td>'
          + '<td>' + (p.status == 1 ? '<span class="badge bg-success">Bán</span>' : '<span class="badge bg-secondary">Ngừng</span>') + '</td>'
          + '<td><button class="btn btn-sm btn-outline-warning me-1" onclick="openEdit(\'' + p.productId + '\')"><i class="fa fa-edit"></i></button>'
          + '<button class="btn btn-sm btn-outline-danger" onclick="del(\'' + p.productId + '\')"><i class="fa fa-trash"></i></button></td></tr>';
      }).join('');
      $('#tbody').html(h || '<tr><td colspan="9" class="text-center text-muted">Không có dữ liệu</td></tr>');
      renderPager($('#pager'), d.number, d.totalPages, function (p) { page = p; load(); });
    })
    .catch(function (e) { showToast(e.message, false); });
}

function openAdd() {
  $('#modalTitle').text('Thêm Product');
  $('#productId,#productName,#quantity,#unitPrice,#description,#images').val('');
  $('#discount').val(0); $('#status').val(1);
  showModal('formModal');
}

function openEdit(id) {
  var p = rows.filter(function (x) { return x.productId == id; })[0];
  $('#modalTitle').text('Sửa Product');
  $('#productId').val(p.productId); $('#productName').val(p.productName);
  $('#quantity').val(p.quantity); $('#unitPrice').val(p.unitPrice);
  $('#discount').val(p.discount); $('#status').val(p.status);
  $('#description').val(p.description); $('#images').val('');
  if (p.category) $('#categoryId').val(p.category.categoryId);
  showModal('formModal');
}

async function save() {
  var id = $('#productId').val();
  if (!$('#productName').val().trim() || $('#quantity').val() === '' || $('#unitPrice').val() === '' || !$('#description').val().trim())
    return showToast('Vui lòng nhập đủ tên, số lượng, đơn giá, mô tả', false);
  try {
    var input = {
      productName: $('#productName').val().trim(),
      quantity: parseInt($('#quantity').val()),
      unitPrice: parseFloat($('#unitPrice').val()),
      discount: parseFloat($('#discount').val() || 0),
      status: parseInt($('#status').val()),
      description: $('#description').val().trim(),
      categoryId: $('#categoryId').val()
    };
    if ($('#images')[0].files[0]) input.images = await uploadFile($('#images')[0].files[0]);
    if (id) {
      input.productId = id;
      await gql('mutation($p: ProductInput) { updateProduct(product: $p) { productId } }', {p: input});
      showToast('Cập nhật thành công');
    } else {
      await gql('mutation($p: ProductInput) { createProduct(product: $p) { productId } }', {p: input});
      showToast('Thêm thành công');
    }
    hideModal('formModal'); load();
  } catch (e) { showToast(e.message, false); }
}

function del(id) {
  if (!confirm('Xóa Product này?')) return;
  gql('mutation($id: ID!) { deleteProductById(id: $id) { productId } }', {id: String(id)})
    .then(function () { showToast('Xóa thành công'); load(); })
    .catch(function (e) { showToast(e.message, false); });
}

$('#btnSearch').on('click', function () { keyword = $('#keyword').val().trim(); page = 0; load(); });
$('#keyword').on('keydown', function (e) { if (e.key === 'Enter') $('#btnSearch').click(); });
$(document).ready(function () { loadCategoryOptions(); load(); });
