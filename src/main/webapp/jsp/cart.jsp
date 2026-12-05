<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>

<!DOCTYPE html>
<html lang="vi">

<head>

<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Giỏ hàng</title>

<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
<link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">

<style>
* { font-family: 'Poppins', sans-serif; }
body { background: #f5f7fb; }
.navbar { background: #0f766e; }
.navbar-brand { color: white !important; font-weight: bold; font-size: 28px; }

.cart-box {
	background: white;
	border-radius: 20px;
	padding: 30px;
	margin-top: 40px;
	box-shadow: 0 5px 15px rgba(0,0,0,.06);
}

.cart-item {
	display: flex;
	align-items: center;
	padding: 18px 0;
	border-bottom: 1px solid #eee;
}

.cart-item img {
	width: 80px;
	height: 100px;
	object-fit: cover;
	border-radius: 10px;
	margin-right: 20px;
	background: #f3f3f3;
}

.cart-item .ten-sach {
	font-weight: 600;
	font-size: 17px;
}

.cart-item .don-gia {
	color: #6c757d;
}

.qty-input {
	width: 70px;
}

.thanh-tien {
	color: #e53935;
	font-weight: bold;
	font-size: 17px;
	min-width: 140px;
	text-align: right;
}

.summary-box {
	background: #f8f9fa;
	border-radius: 16px;
	padding: 25px;
}

.btn-checkout {
	border-radius: 30px;
	padding: 12px;
	font-weight: 600;
}
</style>

</head>

<body>

	<nav class="navbar navbar-expand-lg">
		<div class="container">
			<a class="navbar-brand" href="${pageContext.request.contextPath}/home">
				<i class="bi bi-book-half"></i> LibraryX
			</a>
		</div>
	</nav>

	<div class="container">

		<c:if test="${not empty successMsg}">
			<div class="alert alert-success mt-4">${successMsg}</div>
			<c:remove var="successMsg" scope="session" />
		</c:if>

		<c:if test="${not empty errorMsg}">
			<div class="alert alert-danger mt-4">${errorMsg}</div>
			<c:remove var="errorMsg" scope="session" />
		</c:if>

		<div class="cart-box">

			<h3><i class="bi bi-cart3"></i> Giỏ hàng của bạn</h3>
			<hr>

			<c:choose>

				<c:when test="${empty cart.items}">

					<div class="text-center py-5">
						<i class="bi bi-cart-x" style="font-size:60px;color:#ccc;"></i>
						<p class="mt-3 text-muted">Giỏ hàng của bạn đang trống.</p>
						<a href="${pageContext.request.contextPath}/home" class="btn btn-success mt-2">
							<i class="bi bi-arrow-left"></i> Tiếp tục xem sách
						</a>
					</div>

				</c:when>

				<c:otherwise>

					<div class="row">

						<div class="col-lg-8">

							<c:forEach items="${cart.items}" var="item">

								<div class="cart-item">

									<img src="${pageContext.request.contextPath}/images/books/${item.sach.tenHinhAnh}"
										alt="${item.sach.tenSach}">

									<div class="flex-grow-1">
										<div class="ten-sach">${item.sach.tenSach}</div>
										<div class="don-gia">
											<fmt:formatNumber value="${item.sach.donGia}" type="number" /> VNĐ
										</div>
									</div>

									<form action="${pageContext.request.contextPath}/cart/update"
										method="post" class="d-flex align-items-center me-3">
										<input type="hidden" name="maSach" value="${item.sach.maSach}">
										<input type="number" name="soLuong" min="1"
											max="${item.sach.soLuong}" value="${item.soLuong}"
											class="form-control form-control-sm qty-input me-2">
										<button class="btn btn-sm btn-outline-secondary" type="submit">
											<i class="bi bi-arrow-repeat"></i>
										</button>
									</form>

									<div class="thanh-tien">
										<fmt:formatNumber value="${item.thanhTien}" type="number" /> VNĐ
									</div>

									<a href="${pageContext.request.contextPath}/cart/remove?maSach=${item.sach.maSach}" class="btn btn-sm btn-outline-danger ms-3" onclick="return confirm('Xóa sách này khỏi giỏ hàng?');">
										<i class="bi bi-trash"></i>
									</a>

								</div>

							</c:forEach>

							<a href="${pageContext.request.contextPath}/cart/clear" class="btn btn-outline-secondary btn-sm mt-3" onclick="return confirm('Xóa toàn bộ giỏ hàng?');">
								<i class="bi bi-x-circle"></i> Xóa toàn bộ giỏ hàng
							</a>

						</div>

						<div class="col-lg-4">

							<div class="summary-box">

								<h5>Tóm tắt đơn hàng</h5>
								<hr>

								<div class="d-flex justify-content-between mb-2">
									<span>Tổng số lượng:</span>
									<strong>${cart.tongSoLuong}</strong>
								</div>

								<div class="d-flex justify-content-between mb-3">
									<span>Tổng tiền:</span>
									<strong class="text-danger">
										<fmt:formatNumber value="${cart.tongTien}" type="number" /> VNĐ
									</strong>
								</div>

								<form action="${pageContext.request.contextPath}/cart/checkout" method="post">
									<div class="mb-2">
										<label class="form-label">Họ tên người nhận</label>
										<input type="text" name="hoTenNguoiNhan" class="form-control" required />
									</div>
									<div class="mb-2">
										<label class="form-label">Số điện thoại</label>
										<input type="text" name="soDienThoai" class="form-control" required />
									</div>
									<div class="mb-2">
										<label class="form-label">Địa chỉ nhận</label>
										<input type="text" name="diaChiNhan" class="form-control" required />
									</div>
									<c:if test="${not empty soDuVi and soDuVi > 0}">
										<div class="mb-2">
											<span class="badge bg-secondary">
												<i class="bi bi-wallet2"></i> Số dư ví (từ hoàn tiền hủy đơn): <fmt:formatNumber value="${soDuVi}" type="number" /> VNĐ
											</span>
										</div>
									</c:if>

									<div class="mb-3">
										<label class="form-label">Phương thức thanh toán</label>
										<select name="phuongThucThanhToan" id="phuongThucThanhToan" class="form-select" required onchange="onDoiPhuongThuc()">
											<option value="Tiền mặt">Tiền mặt (nhận hàng thanh toán)</option>
											<option value="Chuyển khoản (SePay)">Chuyển khoản ngân hàng (quét QR)</option>
										</select>
									</div>

									<div id="chuyenKhoanNote" class="alert alert-warning" style="display:none; font-size: 14px;">
										<i class="bi bi-info-circle"></i>
										Nếu bạn hủy đơn hàng đã thanh toán chuyển khoản, số tiền sẽ được
										<strong>hoàn vào Ví điện tử trong web</strong> (không hoàn thẳng về tài khoản
										ngân hàng của bạn). Bạn có thể dùng số dư này để mua sách cho các lần sau.
										<div class="form-check mt-2">
											<input class="form-check-input" type="checkbox" id="xacNhanChuyenKhoan" onchange="document.getElementById('btnThanhToan').disabled = !this.checked;">
											<label class="form-check-label" for="xacNhanChuyenKhoan">
												Tôi đã hiểu và đồng ý với chính sách hoàn tiền trên
											</label>
										</div>
									</div>

									<button class="btn btn-success w-100 btn-checkout" type="submit" id="btnThanhToan">
										<i class="bi bi-bag-check"></i> Thanh toán
									</button>
								</form>

								<a href="${pageContext.request.contextPath}/home" class="btn btn-outline-secondary w-100 mt-2">
									<i class="bi bi-arrow-left"></i> Tiếp tục xem sách
								</a>

							</div>

						</div>

					</div>

				</c:otherwise>

			</c:choose>

		</div>

	</div>

	<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
	<script>
		function onDoiPhuongThuc() {
			var select = document.getElementById('phuongThucThanhToan');
			var chuyenKhoanNote = document.getElementById('chuyenKhoanNote');
			var checkbox = document.getElementById('xacNhanChuyenKhoan');
			var btn = document.getElementById('btnThanhToan');

			if (!select) return;

			if (select.value === 'Chuyển khoản (SePay)') {
				chuyenKhoanNote.style.display = 'block';
				checkbox.checked = false;
				btn.disabled = true;
			} else {
				chuyenKhoanNote.style.display = 'none';
				btn.disabled = false;
			}
		}

		document.addEventListener('DOMContentLoaded', onDoiPhuongThuc);
	</script>

</body>

</html>
