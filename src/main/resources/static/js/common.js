var IMG_CATEGORY = contextPath + '/admin/categories/images/';
var IMG_PRODUCT = contextPath + '/admin/products/images/';

function esc(s) {
  return s == null ? '' : String(s).replace(/[&<>"']/g,
    function (c) { return {'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'}[c]; });
}
function money(n) { return Number(n).toLocaleString('vi-VN') + ' ₫'; }
function imgTag(base, f, h) {
  return f ? '<img src="' + base + esc(f) + '" style="height:' + (h || 50) + 'px" class="img-fluid rounded" alt="">' : '';
}

function showToast(msg, ok) {
  var $d = $('<div class="alert shadow-sm mb-2"></div>').addClass(ok === false ? 'alert-danger' : 'alert-success').text(msg);
  $('#toastBox').append($d);
  setTimeout(function () { $d.remove(); }, 3000);
}
function showModal(id) { bootstrap.Modal.getOrCreateInstance(document.getElementById(id)).show(); }
function hideModal(id) { bootstrap.Modal.getOrCreateInstance(document.getElementById(id)).hide(); }

// lấy thông báo lỗi từ response của API REST
function errMsg(xhr) {
  try { var j = JSON.parse(xhr.responseText); return j.message || xhr.responseText; }
  catch (e) { return xhr.responseText || 'Có lỗi xảy ra'; }
}

// gọi GraphQL bằng AJAX: POST /apis/graphql
function gql(query, variables) {
  return new Promise(function (resolve, reject) {
    $.ajax({
      url: contextPath + '/apis/graphql',
      type: 'POST',
      contentType: 'application/json',
      dataType: 'json',
      data: JSON.stringify({query: query, variables: variables || {}}),
      success: function (res) {
        if (res.errors) reject(new Error(res.errors.map(function (e) { return e.message; }).join('; ')));
        else resolve(res.data);
      },
      error: function (xhr) { reject(new Error('Lỗi kết nối GraphQL (' + xhr.status + ')')); }
    });
  });
}

// upload ảnh, trả về tên file đã lưu (GraphQL chỉ gửi tên file)
function uploadFile(file) {
  var fd = new FormData();
  fd.append('file', file);
  return new Promise(function (resolve, reject) {
    $.ajax({
      url: contextPath + '/api/upload', type: 'POST', data: fd, dataType: 'json',
      cache: false, contentType: false, processData: false,
      success: function (r) { r.status ? resolve(r.body) : reject(new Error(r.message)); },
      error: function () { reject(new Error('Upload ảnh thất bại')); }
    });
  });
}

// vẽ phân trang (cur bắt đầu từ 0)
function renderPager($ul, cur, total, go) {
  if (total <= 1) { $ul.empty(); return; }
  var h = '<li class="page-item ' + (cur === 0 ? 'disabled' : '') + '"><a class="page-link" href="#" data-p="' + (cur - 1) + '">«</a></li>';
  for (var i = 0; i < total; i++)
    h += '<li class="page-item ' + (i === cur ? 'active' : '') + '"><a class="page-link" href="#" data-p="' + i + '">' + (i + 1) + '</a></li>';
  h += '<li class="page-item ' + (cur === total - 1 ? 'disabled' : '') + '"><a class="page-link" href="#" data-p="' + (cur + 1) + '">»</a></li>';
  $ul.html(h);
  $ul.find('a[data-p]').on('click', function (e) {
    e.preventDefault();
    var p = +$(this).data('p');
    if (p >= 0 && p < total && p !== cur) go(p);
  });
}
