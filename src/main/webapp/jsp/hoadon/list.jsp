<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<title>Quản lý hóa đơn</title>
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

.form-control:focus, .form-select:focus {
	border-color: #0d9488;
	box-shadow: 0 0 0 .2rem rgba(15, 118, 110, .15);
}

.table-dark {
	--bs-table-bg: #0f766e;
	--bs-table-color: #fff;
	--bs-table-border-color: #115e59;
}

.table-hover>tbody>tr:hover>* {
	background-color: #ecfdf5;
}

.badge-trangthai {
	font-size: 13px;
}
</style>
</head>
<body>

	<div class="container py-4">

		<div class="card shadow">

			<div
				class="card-header d-flex justify-content-between align-items-center">
				<h3 class="mb-0">Quản lý hóa đơn</h3>
				<div>
					<a href="${pageContext.request.contextPath}/" class="btn btn-sm btn-home"><i class="bi bi-house-door"></i>
						Trang chủ</a> <a href="${pageContext.request.contextPath}/hoadon/add" class="btn btn-success"> <i class="bi bi-plus-circle"></i> Tạo
						hóa đơn
					</a>
				</div>
			</div>

			<div class="card-body">

				<form action="${pageContext.request.contextPath}/hoadon/list"
					method="get" class="row g-2 mb-3">

					<div class="col-md-10">
						<input type="text" class="form-control" name="keyword"
							placeholder="Nhập mã hóa đơn..." value="${keyword}">
					</div>

					<div class="col-md-2 d-grid">
						<button class="btn btn-primary">
							<i class="bi bi-search"></i> Tìm
						</button>
					</div>

				</form>

				<c:if test="${not empty successMsg}">
					<div class="alert alert-success">${successMsg}</div>
					<c:remove var="successMsg" scope="session" />
				</c:if>

				<c:if test="${not empty errorMsg}">
					<div class="alert alert-danger">${errorMsg}</div>
					<c:remove var="errorMsg" scope="session" />
				</c:if>

				<table class="table table-bordered table-hover align-middle">

					<thead class="table-dark">
						<tr>
							<th>Mã HĐ</th>
							<th>Ngày lập</th>
							<th>Độc giả</th>
							<th>Nhân viên</th>
							<th>Tổng tiền</th>
							<th>Phương thức TT</th>
							<th>Trạng thái</th>
							<th width="100">Thao tác</th>
						</tr>
					</thead>

					<tbody>

						<c:forEach items="${danhSachHoaDon}" var="hd">

							<tr>

								<td>${hd.maHoaDon}</td>

								<td>${hd.ngayLapFormatted}</td>

								<td>${empty hd.docGia ? '-' : hd.docGia.tenDG}</td>

								<td>${empty hd.nhanVien ? '-' : hd.nhanVien.tenNV}</td>

								<td><fmt:formatNumber value="${hd.tongTien}" type="number" /> VNĐ</td>

								<td>${empty hd.phuongThucThanhToan ? '-' : hd.phuongThucThanhToan}</td>

								<td>
									<c:choose>
										<c:when test="${hd.trangThai == 'Đã giao' || hd.trangThai == 'Đã xác nhận'}">
											<span class="badge bg-success badge-trangthai">${hd.trangThai}</span>
										</c:when>
										<c:when test="${hd.trangThai == 'Đang giao'}">
											<span class="badge bg-info text-dark badge-trangthai">${hd.trangThai}</span>
										</c:when>
										<c:when test="${hd.trangThai == 'Đã duyệt'}">
											<span class="badge bg-primary badge-trangthai">${hd.trangThai}</span>
										</c:when>
										<c:when test="${hd.trangThai == 'Đã hủy'}">
											<span class="badge bg-danger badge-trangthai">${hd.trangThai}</span>
										</c:when>
										<c:when test="${hd.trangThai == 'Chờ duyệt hủy'}">
											<span class="badge bg-danger badge-trangthai">${hd.trangThai}</span>
										</c:when>
										<c:when test="${hd.trangThai == 'Chờ xác nhận'}">
											<span class="badge bg-warning text-dark badge-trangthai">${hd.trangThai}</span>
										</c:when>
										<c:otherwise>
											<span class="badge bg-secondary badge-trangthai">${empty hd.trangThai ? '-' : hd.trangThai}</span>
										</c:otherwise>
									</c:choose>
								</td>

								<td>
									<a class="btn btn-info btn-sm" href="${pageContext.request.contextPath}/hoadon/detail?maHoaDon=${hd.maHoaDon}">
										<i class="bi bi-eye"></i>
									</a>
									<c:if test="${hd.trangThai == 'Chờ xác nhận'}">
										<form method="post" action="${pageContext.request.contextPath}/hoadon/duyet" class="d-inline">
											<input type="hidden" name="maHoaDon" value="${hd.maHoaDon}">
											<button type="submit" class="btn btn-primary btn-sm" title="Duyệt đơn"
												onclick="return confirm('Duyệt đơn hàng ${hd.maHoaDon}?');">
												<i class="bi bi-check2-circle"></i>
											</button>
										</form>
									</c:if>
									<c:if test="${hd.trangThai == 'Đã duyệt'}">
										<form method="post" action="${pageContext.request.contextPath}/hoadon/dalayhang" class="d-inline">
											<input type="hidden" name="maHoaDon" value="${hd.maHoaDon}">
											<button type="submit" class="btn btn-info btn-sm text-white" title="Đã lấy hàng (shipper)"
												onclick="return confirm('Xác nhận shipper đã lấy hàng cho đơn ${hd.maHoaDon}?');">
												<i class="bi bi-truck"></i>
											</button>
										</form>
									</c:if>
									<c:if test="${hd.trangThai == 'Chờ duyệt hủy'}">
										<form method="post" action="${pageContext.request.contextPath}/hoadon/duyethuy" class="d-inline">
											<input type="hidden" name="maHoaDon" value="${hd.maHoaDon}">
											<button type="submit" class="btn btn-danger btn-sm" title="Duyệt hủy đơn (hoàn tiền vào ví)"
												onclick="return confirm('Duyệt hủy đơn ${hd.maHoaDon}? Tiền sẽ được hoàn vào ví của độc giả.');">
												<i class="bi bi-check2-circle"></i>
											</button>
										</form>
									</c:if>
								</td>

							</tr>

						</c:forEach>

						<c:if test="${empty danhSachHoaDon}">
							<tr>
								<td colspan="8" class="text-center text-muted py-4">Chưa có hóa đơn nào.</td>
							</tr>
						</c:if>

					</tbody>

				</table>

			</div>

		</div>

	</div>

</body>
</html>