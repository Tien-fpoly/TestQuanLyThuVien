<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<title>Sách tôi đang mượn</title>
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
				<h3 class="mb-0">Sách tôi đang mượn</h3>
				<a href="${pageContext.request.contextPath}/"
					class="btn btn-sm btn-home"><i class="bi bi-house-door"></i>
					Trang chủ</a>
			</div>
			<div class="card-body">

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
							<th>Số phiếu</th>
							<th>Sách</th>
							<th>Cuốn</th>
							<th>Ngày mượn</th>
							<th>Ngày hết hạn</th>
							<th class="text-center">Tiền cọc</th>
							<th class="text-center">Tình trạng</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="ct" items="${danhSachDangMuon}">
							<c:set var="key" value="${ct.id.maSach}|${ct.id.maCuonSach}" />
							<c:set var="soNgay" value="${soNgayConLaiMap[key]}" />
							<tr>
								<td>${ct.phieuMuon.soPhieu}</td>
								<td>${ct.cuonSach.sach.tenSach}</td>
								<td>${ct.id.maCuonSach}</td>
								<td>${ct.phieuMuon.ngayMuon}</td>
								<td>${ct.phieuMuon.ngayHetHan}</td>
								<td class="text-center">
									<fmt:formatNumber value="${ct.phieuMuon.tienCoc}" type="number" /> VNĐ
									<br>
									<c:choose>
										<c:when test="${ct.phieuMuon.trangThaiCoc == 'Đã nhận cọc'}">
											<span class="badge bg-success">Đã đóng cọc</span>
										</c:when>
										<c:when test="${ct.phieuMuon.trangThaiCoc == 'Đã hoàn cọc'}">
											<span class="badge bg-info text-dark">Đã hoàn cọc</span>
										</c:when>
										<c:otherwise>
											<span class="badge bg-warning text-dark">Chưa đóng cọc -
												vui lòng đến quầy thanh toán tiền mặt</span>
										</c:otherwise>
									</c:choose>
								</td>
								<td class="text-center">
									<c:choose>
										<c:when test="${soNgay lt 0}">
											<span class="badge bg-danger"><i
												class="bi bi-exclamation-triangle"></i> Quá hạn
												${-soNgay} ngày</span>
										</c:when>
										<c:when test="${soNgay == 0}">
											<span class="badge bg-warning text-dark"><i
												class="bi bi-clock"></i> Hết hạn hôm nay</span>
										</c:when>
										<c:otherwise>
											<span class="badge bg-success">Còn ${soNgay} ngày</span>
										</c:otherwise>
									</c:choose>
								</td>
							</tr>
						</c:forEach>
						<c:if test="${empty danhSachDangMuon}">
							<tr>
								<td colspan="7" class="text-center text-muted">Bạn hiện
									không mượn cuốn sách nào</td>
							</tr>
						</c:if>
					</tbody>
				</table>

			</div>
		</div>
	</div>
</body>
</html>