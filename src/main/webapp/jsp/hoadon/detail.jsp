<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<title>Chi tiết hóa đơn</title>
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

.btn-primary {
	background-color: #0f766e;
	border-color: #0f766e;
}

.btn-primary:hover {
	background-color: #0d9488;
	border-color: #0d9488;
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

.info-label {
	color: #6c757d;
	font-size: 13px;
}

.info-value {
	font-weight: 600;
}
</style>
</head>
<body>

	<div class="container py-4">

		<div class="card shadow">

			<div
				class="card-header d-flex justify-content-between align-items-center">
				<h3 class="mb-0">Chi tiết hóa đơn ${hoaDon.maHoaDon}</h3>
				<div>
					<a href="${pageContext.request.contextPath}/" class="btn btn-sm btn-home"><i class="bi bi-house-door"></i>
						Trang chủ</a> <a href="${pageContext.request.contextPath}/hoadon/list" class="btn btn-sm btn-home"> <i class="bi bi-arrow-left"></i>
						Quay lại
					</a>
				</div>
			</div>

			<div class="card-body">

				<div class="row mb-4">

					<div class="col-md-3 mb-2">
						<div class="info-label">Ngày lập</div>
						<div class="info-value">${hoaDon.ngayLapFormatted}</div>
					</div>

					<div class="col-md-3 mb-2">
						<div class="info-label">Độc giả</div>
						<div class="info-value">${empty hoaDon.docGia ? '-' : hoaDon.docGia.tenDG}</div>
					</div>

					<div class="col-md-3 mb-2">
						<div class="info-label">Nhân viên lập</div>
						<div class="info-value">${empty hoaDon.nhanVien ? '-' : hoaDon.nhanVien.tenNV}</div>
					</div>

					<div class="col-md-3 mb-2">
						<div class="info-label">Trạng thái</div>
						<div class="info-value">
							<c:choose>
								<c:when test="${hoaDon.trangThai == 'Đã giao' || hoaDon.trangThai == 'Đã xác nhận'}">
									<span class="badge bg-success">${hoaDon.trangThai}</span>
								</c:when>
								<c:when test="${hoaDon.trangThai == 'Đang giao'}">
									<span class="badge bg-info text-dark">${hoaDon.trangThai}</span>
								</c:when>
								<c:when test="${hoaDon.trangThai == 'Đã duyệt'}">
									<span class="badge bg-primary">${hoaDon.trangThai}</span>
								</c:when>
								<c:when test="${hoaDon.trangThai == 'Đã hủy'}">
									<span class="badge bg-danger">${hoaDon.trangThai}</span>
								</c:when>
								<c:when test="${hoaDon.trangThai == 'Chờ duyệt hủy'}">
									<span class="badge bg-danger">${hoaDon.trangThai}</span>
								</c:when>
								<c:when test="${hoaDon.trangThai == 'Chờ xác nhận'}">
									<span class="badge bg-warning text-dark">${hoaDon.trangThai}</span>
								</c:when>
								<c:otherwise>
									<span class="badge bg-secondary">${empty hoaDon.trangThai ? '-' : hoaDon.trangThai}</span>
								</c:otherwise>
							</c:choose>
						</div>
					</div>

					<div class="col-md-3 mb-2">
						<div class="info-label">Trạng thái thanh toán</div>
						<div class="info-value">
							<c:choose>
								<c:when test="${hoaDon.phuongThucThanhToan == 'Chuyển khoản' && hoaDon.trangThai != 'Chờ duyệt hủy' && hoaDon.trangThai != 'Đã hủy'}">
									<span class="badge bg-success">Đã thanh toán (chuyển khoản)</span>
								</c:when>
								<c:when test="${hoaDon.trangThai == 'Đã giao' || hoaDon.trangThai == 'Đã xác nhận'}">
									<span class="badge bg-success">Đã thanh toán (tiền mặt)</span>
								</c:when>
								<c:when test="${hoaDon.trangThai == 'Đã hủy' || hoaDon.trangThai == 'Chờ duyệt hủy'}">
									<span class="badge bg-secondary">Đơn đã hủy</span>
								</c:when>
								<c:otherwise>
									<span class="badge bg-warning text-dark">Chưa thanh toán</span>
								</c:otherwise>
							</c:choose>
						</div>
					</div>

					<div class="col-md-3 mb-2">
						<div class="info-label">Người nhận</div>
						<div class="info-value">${empty hoaDon.tenNguoiNhan ? '-' : hoaDon.tenNguoiNhan}</div>
					</div>

					<div class="col-md-3 mb-2">
						<div class="info-label">Số điện thoại</div>
						<div class="info-value">${empty hoaDon.soDienThoai ? '-' : hoaDon.soDienThoai}</div>
					</div>

					<div class="col-md-3 mb-2">
						<div class="info-label">Địa chỉ nhận</div>
						<div class="info-value">${empty hoaDon.diaChi ? '-' : hoaDon.diaChi}</div>
					</div>

					<div class="col-md-3 mb-2">
						<div class="info-label">Phương thức thanh toán</div>
						<div class="info-value">${empty hoaDon.phuongThucThanhToan ? '-' : hoaDon.phuongThucThanhToan}</div>
					</div>

				</div>

				<c:if test="${(hoaDon.trangThai == 'Đã hủy' || hoaDon.trangThai == 'Chờ duyệt hủy') && not empty hoaDon.lyDoHuy}">
					<div class="alert alert-danger">
						<i class="bi bi-x-circle"></i> <strong>Lý do hủy:</strong> ${hoaDon.lyDoHuy}
						<c:if test="${hoaDon.trangThai == 'Chờ duyệt hủy'}">
							<br><em>Đang chờ thủ thư duyệt hủy đơn này...</em>
						</c:if>
					</div>
				</c:if>

				<%-- Độc giả: xác nhận đã nhận hàng (chỉ khi Đang giao) --%>
				<c:if test="${sessionScope.role == 'DOCGIA' && hoaDon.trangThai == 'Đang giao'}">
					<form method="post" action="${pageContext.request.contextPath}/hoadon/xacnhan" class="mb-3 d-inline">
						<input type="hidden" name="maHoaDon" value="${hoaDon.maHoaDon}">
						<button type="submit" class="btn btn-success"
							onclick="return confirm('Xác nhận bạn đã nhận sách và đã thanh toán tiền mặt?');">
							<i class="bi bi-check-circle"></i> Xác nhận đã nhận hàng &amp; thanh toán
						</button>
					</form>
				</c:if>

				<%-- Độc giả: hủy đơn (chỉ khi Chờ xác nhận hoặc Đã duyệt, chưa giao cho shipper) --%>
				<c:if test="${sessionScope.role == 'DOCGIA' && (hoaDon.trangThai == 'Chờ xác nhận' || hoaDon.trangThai == 'Đã duyệt')}">
					<button type="button" class="btn btn-outline-danger mb-3" data-bs-toggle="collapse" data-bs-target="#huyDonBox">
						<i class="bi bi-x-circle"></i> Hủy đơn hàng
					</button>
					<div class="collapse mb-3" id="huyDonBox">
						<div class="card card-body">
							<form method="post" action="${pageContext.request.contextPath}/hoadon/huy">
								<input type="hidden" name="maHoaDon" value="${hoaDon.maHoaDon}">
								<div class="mb-2">
									<label class="form-label">Lý do hủy đơn</label>
									<textarea name="lyDoHuy" class="form-control" rows="2" required placeholder="Nhập lý do bạn muốn hủy đơn hàng..."></textarea>
								</div>
								<button type="submit" class="btn btn-danger btn-sm"
									onclick="return confirm('Bạn chắc chắn muốn hủy đơn hàng này?');">
									<i class="bi bi-check2"></i> Xác nhận hủy đơn
								</button>
							</form>
						</div>
					</div>
				</c:if>

				<%-- Thủ thư/admin: duyệt đơn (chỉ khi Chờ xác nhận) --%>
				<c:if test="${sessionScope.role != 'DOCGIA' && hoaDon.trangThai == 'Chờ xác nhận'}">
					<form method="post" action="${pageContext.request.contextPath}/hoadon/duyet" class="mb-3 d-inline">
						<input type="hidden" name="maHoaDon" value="${hoaDon.maHoaDon}">
						<button type="submit" class="btn btn-primary"
							onclick="return confirm('Duyệt đơn hàng này?');">
							<i class="bi bi-check2-circle"></i> Duyệt đơn hàng
						</button>
					</form>
				</c:if>

				<%-- Thủ thư/admin: đánh dấu shipper đã lấy hàng (chỉ khi Đã duyệt) --%>
				<c:if test="${sessionScope.role != 'DOCGIA' && hoaDon.trangThai == 'Đã duyệt'}">
					<form method="post" action="${pageContext.request.contextPath}/hoadon/dalayhang" class="mb-3 d-inline">
						<input type="hidden" name="maHoaDon" value="${hoaDon.maHoaDon}">
						<button type="submit" class="btn btn-info text-white"
							onclick="return confirm('Xác nhận shipper đã đến lấy hàng?');">
							<i class="bi bi-truck"></i> Đã lấy hàng (shipper)
						</button>
					</form>
				</c:if>

				<%-- Thủ thư/admin: duyệt yêu cầu hủy đơn chuyển khoản (chỉ khi Chờ duyệt hủy) --%>
				<c:if test="${sessionScope.role != 'DOCGIA' && hoaDon.trangThai == 'Chờ duyệt hủy'}">
					<form method="post" action="${pageContext.request.contextPath}/hoadon/duyethuy" class="mb-3 d-inline">
						<input type="hidden" name="maHoaDon" value="${hoaDon.maHoaDon}">
						<button type="submit" class="btn btn-danger"
							onclick="return confirm('Duyệt hủy đơn này? Tiền sẽ được hoàn vào ví của độc giả.');">
							<i class="bi bi-check2-circle"></i> Duyệt hủy đơn (hoàn tiền vào ví)
						</button>
					</form>
				</c:if>

				<h5>Danh sách sách trong hóa đơn</h5>

				<table class="table table-bordered align-middle">

					<thead class="table-dark">
						<tr>
							<th>Mã sách</th>
							<th>Tên sách</th>
							<th>Số lượng</th>
							<th>Đơn giá</th>
							<th>Thành tiền</th>
						</tr>
					</thead>

					<tbody>

						<c:forEach items="${danhSachChiTiet}" var="ct">
							<tr>
								<td>${ct.sach.maSach}</td>
								<td>${ct.sach.tenSach}</td>
								<td>${ct.soLuong}</td>
								<td><fmt:formatNumber value="${ct.donGia}" type="number" />
									VNĐ</td>
								<td><fmt:formatNumber value="${ct.thanhTien}" type="number" />
									VNĐ</td>
							</tr>
						</c:forEach>

					</tbody>

					<tfoot>
						<tr>
							<td colspan="4" class="text-end fw-bold">Tổng cộng</td>
							<td class="fw-bold text-danger"><fmt:formatNumber
									value="${hoaDon.tongTien}" type="number" /> VNĐ</td>
						</tr>
					</tfoot>

				</table>

			</div>

		</div>

	</div>

	<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
	<script>
		if (window.location.hash === '#huyDonBox') {
			var box = document.getElementById('huyDonBox');
			if (box) {
				box.classList.add('show');
				box.scrollIntoView({ behavior: 'smooth', block: 'center' });
			}
		}
	</script>

</body>
</html>