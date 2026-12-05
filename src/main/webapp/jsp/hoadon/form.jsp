<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<title>Tạo hóa đơn</title>
<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
	rel="stylesheet">
<link
	href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css"
	rel="stylesheet">
<style>
body {
	background: linear-gradient(180deg, #f0fdf9 0%, #eef2f7 100%);
}

.card {
	margin-top: 20px;
	border: none;
	border-radius: 16px;
	overflow: hidden;
	box-shadow: 0 8px 24px rgba(15, 118, 110, .12);
}

.card-header {
	background: linear-gradient(90deg, #0f766e, #0d9488);
	color: #fff;
	border-bottom: none;
	padding: 16px 22px;
}

.card-header h3, .card-header h4, .card-header h5 {
	color: #fff;
	margin-bottom: 0;
}

.card-body {
	padding: 24px;
}

.btn-home {
	background: rgba(255, 255, 255, .15);
	color: #fff;
	border: 1px solid rgba(255, 255, 255, .5);
	border-radius: 20px;
	font-weight: 500;
}

.btn-home:hover {
	background: #fff;
	color: #0f766e;
}

.btn-success {
	background-color: #16a34a;
	border-color: #16a34a;
}

.table-dark {
	--bs-table-bg: #0f766e;
	--bs-table-color: #fff;
	--bs-table-border-color: #115e59;
}

.form-control:focus, .form-select:focus {
	border-color: #0d9488;
	box-shadow: 0 0 0 .2rem rgba(15, 118, 110, .15);
}

#tongTienBox {
	font-size: 20px;
	font-weight: bold;
	color: #e53935;
}
</style>
</head>
<body>

	<div class="container py-4">

		<div class="card shadow">

			<div
				class="card-header d-flex justify-content-between align-items-center">
				<h3 class="mb-0">Tạo hóa đơn</h3>
				<div>
					<a href="${pageContext.request.contextPath}/"
						class="btn btn-sm btn-home"><i class="bi bi-house-door"></i>
						Trang chủ</a> 
					<a	href="${pageContext.request.contextPath}/hoadon/list"
						class="btn btn-sm btn-home"> <i class="bi bi-arrow-left"></i>
						Quay lại
					</a>
				</div>
			</div>

			<div class="card-body">

				<c:if test="${not empty error}">
					<div class="alert alert-danger">${error}</div>
				</c:if>

				<form id="hoaDonForm"
					action="${pageContext.request.contextPath}/hoadon/add"
					method="post">

					<div class="row mb-3">

						<div class="col-md-4">
							<label class="form-label">Độc giả</label>
							<select name="maDG" class="form-select" required>
								<option value="">-- Chọn độc giả --</option>
								<c:forEach items="${danhSachDocGia}" var="dg">
									<option value="${dg.maDG}">${dg.tenDG} (${dg.maDG})</option>
								</c:forEach>
							</select>
						</div>

						<div class="col-md-4">
							<label class="form-label">Nhân viên lập</label>
							<select name="maNV" class="form-select" required>
								<option value="">-- Chọn nhân viên --</option>
								<c:forEach items="${danhSachNhanVien}" var="nv">
									<option value="${nv.maNV}">${nv.tenNV} (${nv.maNV})</option>
								</c:forEach>
							</select>
						</div>

						<div class="col-md-4">
							<label class="form-label">Phương thức thanh toán</label>
							<select name="phuongThucThanhToan" class="form-select" required>
								<option value="Tiền mặt">Tiền mặt</option>
								<option value="Chuyển khoản">Chuyển khoản</option>
							</select>
						</div>

					</div>

					<h5>Danh sách sách</h5>

					<table class="table table-bordered align-middle" id="chiTietTable">

						<thead class="table-dark">
							<tr>
								<th>Sách</th>
								<th width="120">Số lượng</th>
								<th width="150">Đơn giá</th>
								<th width="150">Thành tiền</th>
								<th width="60"></th>
							</tr>
						</thead>

						<tbody id="chiTietBody">
							<!-- Các dòng sách được JS thêm vào đây -->
						</tbody>

					</table>

					<button type="button" class="btn btn-outline-primary btn-sm mb-3" onclick="themDong()">
						<i class="bi bi-plus-circle"></i> Thêm dòng
					</button>

					<div class="text-end mb-3">
						Tổng tiền: <span id="tongTienBox">0 VNĐ</span>
					</div>

					<button type="submit" class="btn btn-success">
						<i class="bi bi-check2-circle"></i> Lưu hóa đơn
					</button>

				</form>

			</div>

		</div>

	</div>

	<script>
	// Danh sách sách (mã, tên, đơn giá, tồn kho) render sẵn từ server để JS dùng
	var danhSachSach = [
		<c:forEach items="${danhSachSach}" var="s" varStatus="st">
		{
			maSach: "${s.maSach}",
			tenSach: "${fn:escapeXml(s.tenSach)}",
			donGia: ${s.donGia},
			soLuong: ${s.soLuong}
		}<c:if test="${!st.last}">,</c:if>
		</c:forEach>
	];

	var soDong = 0;

	function themDong() {

		soDong++;
		var idx = soDong;

		var options = '<option value="">-- Chọn sách --</option>';
		danhSachSach.forEach(function (s) {
			options += '<option value="' + s.maSach + '" data-gia="' + s.donGia
					+ '" data-ton="' + s.soLuong + '">' + s.tenSach + ' (còn '
					+ s.soLuong + ')</option>';
		});

		var row = document.createElement('tr');
		row.id = 'row-' + idx;
		row.innerHTML =
			'<td><select class="form-select select-sach" name="maSach" onchange="capNhatDonGia(' + idx + ')" required>' + options + '</select></td>' +
			'<td><input type="number" class="form-control input-soluong" name="soLuong" min="1" value="1" onchange="capNhatThanhTien(' + idx + ')" required></td>' +
			'<td><input type="number" class="form-control input-dongia" name="donGia" min="0" step="0.01" value="0" onchange="capNhatThanhTien(' + idx + ')" required></td>' +
			'<td class="thanh-tien-' + idx + '">0 VNĐ</td>' +
			'<td><button type="button" class="btn btn-outline-danger btn-sm" onclick="xoaDong(' + idx + ')"><i class="bi bi-trash"></i></button></td>';

		document.getElementById('chiTietBody').appendChild(row);

	}

	function capNhatDonGia(idx) {

		var row = document.getElementById('row-' + idx);
		var select = row.querySelector('.select-sach');
		var option = select.options[select.selectedIndex];

		var gia = option.getAttribute('data-gia') || 0;
		var ton = option.getAttribute('data-ton') || 0;

		row.querySelector('.input-dongia').value = gia;
		row.querySelector('.input-soluong').max = ton;

		capNhatThanhTien(idx);

	}

	function capNhatThanhTien(idx) {

		var row = document.getElementById('row-' + idx);
		var soLuong = parseFloat(row.querySelector('.input-soluong').value) || 0;
		var donGia = parseFloat(row.querySelector('.input-dongia').value) || 0;

		var thanhTien = soLuong * donGia;
		row.querySelector('.thanh-tien-' + idx).innerText = formatTien(thanhTien) + ' VNĐ';

		capNhatTongTien();

	}

	function xoaDong(idx) {
		var row = document.getElementById('row-' + idx);
		if (row) row.remove();
		capNhatTongTien();
	}

	function capNhatTongTien() {

		var tong = 0;
		document.querySelectorAll('#chiTietBody tr').forEach(function (row) {
			var soLuong = parseFloat(row.querySelector('.input-soluong').value) || 0;
			var donGia = parseFloat(row.querySelector('.input-dongia').value) || 0;
			tong += soLuong * donGia;
		});

		document.getElementById('tongTienBox').innerText = formatTien(tong) + ' VNĐ';

	}

	function formatTien(so) {
		return Math.round(so).toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',');
	}

	document.getElementById('hoaDonForm').addEventListener('submit', function (e) {
		if (document.querySelectorAll('#chiTietBody tr').length === 0) {
			e.preventDefault();
			alert('Vui lòng thêm ít nhất 1 dòng sách!');
		}
	});

	// Mặc định thêm sẵn 1 dòng khi mở trang
	themDong();
	</script>

</body>
</html>