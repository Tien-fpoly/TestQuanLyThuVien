<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<title>Chi tiết phiếu mượn</title>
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
			<div class="card-header d-flex justify-content-between align-items-center">
				<h3 class="mb-0">Chi tiết phiếu mượn: ${phieuMuon.soPhieu}</h3>
				<a href="${pageContext.request.contextPath}/" class="btn btn-sm btn-home"><i class="bi bi-house-door"></i> Trang chủ</a>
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

				<p>
					<strong>Độc giả:</strong> ${phieuMuon.docGia.tenDG}
					(${phieuMuon.docGia.maDG})
				</p>
				<p>
					<strong>Nhân viên lập:</strong> ${phieuMuon.nhanVien.tenNV}
				</p>
				<p>
					<strong>Ngày mượn:</strong> ${phieuMuon.ngayMuon}
				</p>
				<p>
					<strong>Ngày hết hạn:</strong> ${phieuMuon.ngayHetHan}
					<c:if test="${phieuQuaHan}">
						<span class="badge bg-danger"><i
							class="bi bi-exclamation-triangle"></i> Quá hạn</span>
					</c:if>
				</p>

				<div class="card mb-3">
					<div class="card-body d-flex justify-content-between align-items-center flex-wrap gap-2">
						<div>
							<strong>Tiền cọc:</strong>
							<fmt:formatNumber value="${phieuMuon.tienCoc}" type="number" /> VNĐ
							&nbsp;
							<c:choose>
								<c:when test="${phieuMuon.trangThaiCoc == 'Đã nhận cọc'}">
									<span class="badge bg-success">Đã nhận cọc</span>
								</c:when>
								<c:when test="${phieuMuon.trangThaiCoc == 'Đã hoàn cọc'}">
									<span class="badge bg-info text-dark">Đã hoàn cọc</span>
								</c:when>
								<c:otherwise>
									<span class="badge bg-warning text-dark">Chưa nhận cọc</span>
								</c:otherwise>
							</c:choose>
						</div>
						<c:if test="${phieuMuon.trangThaiCoc == 'Chưa nhận cọc'}">
							<a
								href="${pageContext.request.contextPath}/phieumuon/xacnhancoc?soPhieu=${phieuMuon.soPhieu}"
								class="btn btn-success btn-sm"
								onclick="return confirm('Xác nhận đã nhận đủ tiền cọc (tiền mặt) từ độc giả?');">
								<i class="bi bi-cash-coin"></i> Xác nhận đã nhận cọc
							</a>
						</c:if>
					</div>
				</div>

				<table class="table table-bordered table-hover align-middle">
					<thead class="table-dark">
						<tr>
							<th>Mã sách</th>
							<th>Cuốn sách</th>
							<th>Ngày trả</th>
							<th class="text-center">Thao tác</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="ct" items="${danhSachChiTiet}">
							<tr>
								<td>${ct.id.maSach}</td>
								<td>${ct.cuonSach.sach.tenSach}-Cuốn ${ct.id.maCuonSach} <c:if
										test="${empty ct.ngayTra && phieuQuaHan}">
										<br>
										<span class="badge bg-danger"><i
											class="bi bi-exclamation-triangle"></i> Quá hạn</span>
									</c:if>
								</td>
								<td>${ct.ngayTra}</td>
								<td class="text-center"><c:if test="${empty ct.ngayTra}">
										<a
											href="${pageContext.request.contextPath}/phieumuon/trasach?soPhieu=${phieuMuon.soPhieu}&maSach=${ct.id.maSach}&maCuonSach=${ct.id.maCuonSach}"
											class="btn btn-sm btn-success"
											onclick="return confirm('Xác nhận đã trả sách này?');"> <i
											class="bi bi-check-circle"></i> Trả sách
										</a>
									</c:if> <c:if test="${not empty ct.ngayTra}">
										<span class="badge bg-secondary">Đã trả</span>
									</c:if></td>
							</tr>
						</c:forEach>
						<c:if test="${empty danhSachChiTiet}">
							<tr>
								<td colspan="4" class="text-center text-muted">Phiếu mượn
									không có chi tiết</td>
							</tr>
						</c:if>
					</tbody>
				</table>

				<a href="${pageContext.request.contextPath}/phieumuon/list"
					class="btn btn-secondary">Quay lại</a>

			</div>
		</div>
	</div>
</body>
</html>