<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<title>Chi tiết phiếu phạt</title>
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
	max-width: 700px;
	margin-left: auto;
	margin-right: auto;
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
				<h3 class="mb-0">Chi tiết phiếu phạt</h3>
				<a href="${pageContext.request.contextPath}/" class="btn btn-sm btn-home"><i class="bi bi-house-door"></i> Trang chủ</a>
			</div>
			<div class="card-body">
				<p>
					<strong>Mã phiếu phạt:</strong> ${phieuPhat.maPhieuPhat}
				</p>
				<p>
					<strong>Phiếu mượn:</strong>
					${phieuPhat.chiTietPhieuMuon.id.soPhieu}
				</p>
				<p>
					<strong>Sách:</strong>
					${phieuPhat.chiTietPhieuMuon.cuonSach.sach.tenSach} - Cuốn
					${phieuPhat.chiTietPhieuMuon.id.maCuonSach}
				</p>
				<p>
					<strong>Lý do phạt:</strong> ${phieuPhat.lyDoPhat}
				</p>
				<p>
					<strong>Số tiền phạt:</strong> ${phieuPhat.soTienPhat}
				</p>
				<p>
					<strong>Trạng thái:</strong> ${phieuPhat.trangThaiThanhToan}
				</p>

				<c:if test="${phieuPhat.trangThaiThanhToan == 'Chưa thanh toán'}">
					<a
						href="${pageContext.request.contextPath}/phieuphat/thanhtoan?maPhieuPhat=${phieuPhat.maPhieuPhat}"
						class="btn btn-success"
						onclick="return confirm('Xác nhận đã thanh toán?');"> <i
						class="bi bi-cash"></i> Xác nhận thanh toán
					</a>
				</c:if>

				<a href="${pageContext.request.contextPath}/phieuphat/list"
					class="btn btn-secondary">Quay lại</a>
			</div>
		</div>
	</div>
</body>
</html>