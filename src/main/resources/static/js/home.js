var FIELDS = 'productId productName unitPrice discount images description quantity category { categoryId categoryName }';

function productCard(p) {
  var sale = p.discount > 0 ? '<span class="badge bg-danger ms-1">-' + p.discount + '%</span>' : '';
  return '<div class="col-6 col-md-4 col-lg-3"><div class="card h-100">'
    + '<div class="bg-light text-center p-2" style="height:140px">'
    + (p.images ? imgTag(IMG_PRODUCT, p.images, 120) : '<span class="text-muted">Không có ảnh</span>') + '</div>'
    + '<div class="card-body"><h6 class="card-title">' + esc(p.productName) + '</h6>'
    + '<div class="text-muted small">' + esc(p.category ? p.category.categoryName : '') + '</div>'
    + '<div class="fw-bold text-primary">' + money(p.unitPrice) + sale + '</div>'
    + '<div class="small">' + esc(p.description) + '</div></div></div></div>';
}

function showProducts(list) {
  $('#products').html(list.length ? list.map(productCard).join('') : '<div class="text-muted">Không có sản phẩm</div>');
}

function setActive(id) {
  $('#catBar button').each(function () {
    $(this).attr('class', 'btn btn-sm ' + ($(this).data('id') == id ? 'btn-primary' : 'btn-outline-primary'));
  });
}

// hiển thị tất cả product, giá từ thấp đến cao
function showAll() {
  setActive(0);
  gql('{ productsByPriceAsc { ' + FIELDS + ' } }')
    .then(function (d) { showProducts(d.productsByPriceAsc); })
    .catch(function (e) { showToast(e.message, false); });
}

// lấy tất cả product của 1 category
function showByCategory(id) {
  setActive(id);
  gql('query($id: ID!) { productsByCategoryId(categoryId: $id) { ' + FIELDS + ' } }', {id: String(id)})
    .then(function (d) { showProducts(d.productsByCategoryId); })
    .catch(function (e) { showToast(e.message, false); });
}

$(document).ready(function () {
  gql('{ categories { categoryId categoryName } }').then(function (d) {
    var h = '<button class="btn btn-sm btn-primary" data-id="0">Tất cả</button>';
    d.categories.forEach(function (c) {
      h += '<button class="btn btn-sm btn-outline-primary" data-id="' + c.categoryId + '">' + esc(c.categoryName) + '</button>';
    });
    $('#catBar').html(h);
    $('#catBar').on('click', 'button', function () {
      var id = $(this).data('id');
      id == 0 ? showAll() : showByCategory(id);
    });
    showAll();
  }).catch(function (e) { showToast(e.message, false); });
});
