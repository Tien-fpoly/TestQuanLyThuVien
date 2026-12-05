<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<title>Ví của tôi</title>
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

.table-dark {
	--bs-table-bg: #0f766e;
	--bs-table-color: #fff;
	--bs-table-border-color: #115e59;
}

.table-hover>tbody>tr:hover>* {
	background-color: #ecfdf5;
}

.so-du-box {
	background: linear-gradient(135deg, #0f766e, #0d9488);
	color: #fff;
	border-radius: 16px;
	padding: 24px;
	text-align: center;
	margin-bottom: 24px;
}

.so-du-box .label {
	font-size: 14px;
	opacity: .85;
}

.so-du-box .value {
	font-size: 32px;
	font-weight: 800;
	margin-top: 6px;
}

.badge-cong {
	background-color: #16a34a;
}

.badge-tru {
	background-color: #dc2626;
}
</style>
</head>
<body>
	<div class="container py-4">
		<div class="card shadow">
			<div class="card-header d-flex justify-content-between align-items-center">
				<h3 class="mb-0"><i class="bi bi-wallet2"></i> Ví của tôi</h3>
				<a href="${pageContext.request.contextPath}/" class="btn btn-sm btn-home"><i class="bi bi-house-door"></i> Trang chủ</a>
			</div>
			<div class="card-body">

				<div class="so-du-box">
					<div class="label">Số dư hiện tại</div>
					<div class="value"><fmt:formatNumber value="${empty soDu ? 0 : soDu}" type="number" /> VNĐ</div>
				</div>

				<div class="alert alert-warning" style="font-size: 14px;">
					<i class="bi bi-info-circle"></i>
					Số dư này được cộng vào khi bạn hủy 1 đơn hàng đã thanh toán chuyển khoản (thủ thư đã duyệt hủy).
					Đây là số dư nội bộ trong web, không thể rút ra tài khoản ngân hàng - bạn có thể dùng để trừ vào
					các đơn hàng mua sách lần sau (khi tính năng thanh toán bằng ví được bật).
				</div>

				<h5 class="mt-4">Lịch sử giao dịch</h5>

				<table class="table table-bordered table-hover align-middle">
					<thead class="table-dark">
						<tr>
							<th>Thời gian</th>
							<th>Loại giao dịch</th>
							<th>Số tiền</th>
							<th>Hóa đơn liên quan</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="gd" items="${lichSu}">
							<tr>
								<td><fmt:formatDate value="${gd.thoiGianAsDate}" pattern="dd/MM/yyyy HH:mm" /></td>
								<td>${gd.loaiGiaoDich}</td>
								<td>
									<c:choose>
										<c:when test="${gd.soTien >= 0}">
											<span class="badge badge-cong">+<fmt:formatNumber value="${gd.soTien}" type="number" /> VNĐ</span>
										</c:when>
										<c:otherwise>
											<span class="badge badge-tru"><fmt:formatNumber value="${gd.soTien}" type="number" /> VNĐ</span>
										</c:otherwise>
									</c:choose>
								</td>
								<td>
									<c:if test="${not empty gd.maHoaDonLienQuan}">
										<a href="${pageContext.request.contextPath}/hoadon/detail?maHoaDon=${gd.maHoaDonLienQuan}">${gd.maHoaDonLienQuan}</a>
									</c:if>
								</td>
							</tr>
						</c:forEach>
						<c:if test="${empty lichSu}">
							<tr>
								<td colspan="4" class="text-center text-muted py-4">Chưa có giao dịch nào trong ví.</td>
							</tr>
						</c:if>
					</tbody>
				</table>

			</div>
		</div>
	</div>
</body>
</html>
