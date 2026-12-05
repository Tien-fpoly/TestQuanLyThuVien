<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<title>Quản lý phiếu phạt</title>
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
</style>
</head>
<body>
	<div class="container py-4">
		<div class="card shadow">
			<div
				class="card-header d-flex justify-content-between align-items-center">
				<h3 class="mb-0">Quản lý phiếu phạt</h3>
				<a href="${pageContext.request.contextPath}/"
					class="btn btn-sm btn-home"><i class="bi bi-house-door"></i>
					Trang chủ</a>
			</div>
			<div class="card-body">

				<form action="${pageContext.request.contextPath}/phieuphat/list"
					method="get" class="row g-2 mb-3">
					<div class="col-md-10">
						<select class="form-select" name="trangThai">
							<option value="">-- Tất cả trạng thái --</option>
							<option value="Chưa thanh toán"
								${trangThaiFilter == 'Chưa thanh toán' ? 'selected' : ''}>Chưa
								thanh toán</option>
							<option value="Đã thanh toán"
								${trangThaiFilter == 'Đã thanh toán' ? 'selected' : ''}>Đã
								thanh toán</option>
						</select>
					</div>
					<div class="col-md-2 d-grid">
						<button class="btn btn-primary">
							<i class="bi bi-search"></i> Lọc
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
							<th>Mã phiếu phạt</th>
							<th>Phiếu mượn</th>
							<th>Lý do phạt</th>
							<th>Số tiền phạt</th>
							<th>Trạng thái</th>
							<th class="text-center">Thao tác</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="item" items="${danhSachPhieuPhat}">
							<tr>
								<td>${item.maPhieuPhat}</td>
								<td>${item.chiTietPhieuMuon.id.soPhieu}</td>
								<td>${item.lyDoPhat}</td>
								<td>${item.soTienPhat}</td>
								<td>${item.trangThaiThanhToan}</td>
								<td class="text-center"><a
									href="${pageContext.request.contextPath}/phieuphat/detail?maPhieuPhat=${item.maPhieuPhat}"
									class="btn btn-sm btn-info"><i class="bi bi-eye"></i></a> <c:if
										test="${item.trangThaiThanhToan == 'Chưa thanh toán'}">
										<a
											href="${pageContext.request.contextPath}/phieuphat/thanhtoan?maPhieuPhat=${item.maPhieuPhat}"
											class="btn btn-sm btn-success"
											onclick="return confirm('Xác nhận đã thanh toán?');"> <i
											class="bi bi-cash"></i> Thanh toán
										</a>
									</c:if></td>
							</tr>
						</c:forEach>
						<c:if test="${empty danhSachPhieuPhat}">
							<tr>
								<td colspan="6" class="text-center text-muted">Không có dữ
									liệu</td>
							</tr>
						</c:if>
					</tbody>
				</table>

			</div>
		</div>
	</div>
</body>
</html>