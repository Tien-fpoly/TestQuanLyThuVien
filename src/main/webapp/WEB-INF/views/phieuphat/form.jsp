<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<title>Lập phiếu phạt</title>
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
	max-width: 600px;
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
				<h3 class="mb-0">Lập phiếu phạt</h3>
				<a href="${pageContext.request.contextPath}/" class="btn btn-sm btn-home"><i class="bi bi-house-door"></i> Trang chủ</a>
			</div>
			<div class="card-body">

				<c:if test="${not empty error}">
					<div class="alert alert-danger">${error}</div>
				</c:if>

				<p class="text-muted">
					Phiếu mượn: <strong>${soPhieu}</strong> — Sách: <strong>${maSach}</strong>
					/ Cuốn: <strong>${maCuonSach}</strong>
				</p>

				<c:choose>
					<c:when test="${soNgayTre > 0}">
						<div class="alert alert-warning">
							<i class="bi bi-info-circle"></i> Sách trễ hạn <strong>${soNgayTre}</strong>
							ngày × ${tienPhatMoiNgay}đ/ngày = gợi ý phạt <strong>${goiYSoTien}đ</strong>.
							Số tiền đã được điền sẵn bên dưới, thủ thư có thể chỉnh lại nếu
							cần.
						</div>
					</c:when>
					<c:otherwise>
						<div class="alert alert-secondary">
							<i class="bi bi-info-circle"></i> Sách chưa trễ hạn trả (hoặc
							không xác định được ngày hết hạn). Nếu lập phiếu phạt vì lý do
							khác (hư hỏng, mất sách...), vui lòng tự nhập số tiền phù hợp.
						</div>
					</c:otherwise>
				</c:choose>

				<form action="${pageContext.request.contextPath}/phieuphat/add"
					method="post">

					<input type="hidden" name="soPhieu" value="${soPhieu}"> <input
						type="hidden" name="maSach" value="${maSach}"> <input
						type="hidden" name="maCuonSach" value="${maCuonSach}">

					<div class="mb-3">
						<label class="form-label">Lý do phạt</label>
						<textarea class="form-control" name="lyDoPhat" rows="3" required><c:if
								test="${soNgayTre > 0}">Trả sách trễ hạn ${soNgayTre} ngày</c:if></textarea>
					</div>

					<div class="mb-3">
						<label class="form-label">Số tiền phạt</label> <input
							type="number" step="0.01" min="0" class="form-control"
							name="soTienPhat" value="${goiYSoTien}" required>
						<div class="form-text">Gợi ý tự động: ${soNgayTre} ngày trễ
							× ${tienPhatMoiNgay}đ/ngày. Có thể sửa lại nếu cần.</div>
					</div>

					<button type="submit" class="btn btn-primary">
						<i class="bi bi-save"></i> Lập phiếu phạt
					</button>
					<a href="${pageContext.request.contextPath}/phieuphat/list"
						class="btn btn-secondary">Hủy</a>

				</form>
			</div>
		</div>
	</div>
</body>
</html>