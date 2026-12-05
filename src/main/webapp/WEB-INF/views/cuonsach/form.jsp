<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<title>Cuốn sách</title>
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
				<h3 class="mb-0">${not empty cuonSach ? 'Sửa cuốn sách' : 'Thêm cuốn sách'}</h3>
				<a href="${pageContext.request.contextPath}/" class="btn btn-sm btn-home"><i class="bi bi-house-door"></i> Trang chủ</a>
			</div>
			<div class="card-body">

				<c:if test="${not empty error}">
					<div class="alert alert-danger">${error}</div>
				</c:if>

				<form
					action="${pageContext.request.contextPath}/cuonsach/${not empty cuonSach ? 'edit' : 'add'}"
					method="post">

					<div class="mb-3">
						<label class="form-label">Đầu sách</label> <select
							class="form-select" name="maSach"
							${not empty cuonSach ? 'disabled' : 'required'}>
							<option value="">-- Chọn sách --</option>
							<c:forEach var="s" items="${danhSachSach}">
								<option value="${s.maSach}"
									${cuonSach.id.maSach == s.maSach ? 'selected' : ''}>${s.tenSach}
									(${s.maSach})</option>
							</c:forEach>
						</select>
						<c:if test="${not empty cuonSach}">
							<input type="hidden" name="maSach" value="${cuonSach.id.maSach}">
						</c:if>
					</div>

					<div class="mb-3">
						<label class="form-label">Mã cuốn sách</label> <input type="text"
							class="form-control" name="maCuonSach"
							value="${cuonSach.id.maCuonSach}"
							${not empty cuonSach ? 'readonly' : ''}
							placeholder="Để trống sẽ tự sinh mã">
					</div>

					<c:if test="${empty cuonSach}">
						<div class="mb-3">
							<label class="form-label">Số lượng</label> <input type="number"
								class="form-control" name="soLuong" min="1" value="1">
							<div class="form-text">Nhập số lượng cuốn muốn thêm cùng
								lúc (số lượng &gt; 1 sẽ tự sinh mã riêng cho từng cuốn, bỏ qua ô
								"Mã cuốn sách" ở trên).</div>
						</div>
					</c:if>

					<div class="mb-3">
						<label class="form-label">Tình trạng</label> <select
							class="form-select" name="tinhTrang">
							<option value="Tốt"
								${cuonSach.tinhTrang == 'Tốt' ? 'selected' : ''}>Tốt</option>
							<option value="Cũ"
								${cuonSach.tinhTrang == 'Cũ' ? 'selected' : ''}>Cũ</option>
							<option value="Hỏng"
								${cuonSach.tinhTrang == 'Hỏng' ? 'selected' : ''}>Hỏng</option>
						</select>
					</div>

					<div class="mb-3">
						<label class="form-label">Trạng thái</label> <select
							class="form-select" name="trangThai">
							<option value="Có sẵn"
								${cuonSach.trangThai == 'Có sẵn' ? 'selected' : ''}>Có
								sẵn</option>
							<option value="Đang mượn"
								${cuonSach.trangThai == 'Đang mượn' ? 'selected' : ''}>Đang
								mượn</option>
							<option value="Bảo trì"
								${cuonSach.trangThai == 'Bảo trì' ? 'selected' : ''}>Bảo
								trì</option>
							<option value="Mất"
								${cuonSach.trangThai == 'Mất' ? 'selected' : ''}>Mất</option>
						</select>
					</div>

					<button type="submit" class="btn btn-primary">
						<i class="bi bi-save"></i> Lưu
					</button>
					<a href="${pageContext.request.contextPath}/cuonsach/list"
						class="btn btn-secondary">Hủy</a>

				</form>
			</div>
		</div>
	</div>
</body>
</html>