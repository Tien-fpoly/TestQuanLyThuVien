<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<title>Lập phiếu mượn</title>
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
				<h3 class="mb-0">Lập phiếu mượn</h3>
				<a href="${pageContext.request.contextPath}/" class="btn btn-sm btn-home"><i class="bi bi-house-door"></i> Trang chủ</a>
			</div>
			<div class="card-body">

				<c:if test="${not empty error}">
					<div class="alert alert-danger">${error}</div>
				</c:if>

				<form action="${pageContext.request.contextPath}/phieumuon/add"
					method="post">

					<div class="mb-3">
						<label class="form-label">Độc giả</label> <select
							class="form-select" name="maDG" required>
							<option value="">-- Chọn độc giả --</option>
							<c:forEach var="dg" items="${danhSachDocGia}">
								<option value="${dg.maDG}">${dg.tenDG}(${dg.maDG})</option>
							</c:forEach>
						</select>
					</div>

					<div class="mb-3">
						<label class="form-label">Nhân viên lập phiếu</label> <select
							class="form-select" name="maNV" required>
							<option value="">-- Chọn nhân viên --</option>
							<c:forEach var="nv" items="${danhSachNhanVien}">
								<option value="${nv.maNV}">${nv.tenNV}(${nv.maNV})</option>
							</c:forEach>
						</select>
					</div>

					<div class="mb-3">
						<label class="form-label">Ngày hết hạn</label> <input type="date"
							class="form-control" name="ngayHetHan">
					</div>

					<div class="mb-3">
						<label class="form-label">Chọn cuốn sách còn "Có sẵn"</label>
						<div class="border rounded p-2"
							style="max-height: 300px; overflow-y: auto">
							<c:forEach var="cs" items="${danhSachCuonSach}">
								<div class="form-check">
									<input class="form-check-input" type="checkbox" name="cuonSach"
										value="${cs.id.maSach}|${cs.id.maCuonSach}"
										id="cs_${cs.id.maCuonSach}"> <label
										class="form-check-label" for="cs_${cs.id.maCuonSach}">${cs.sach.tenSach}
										- Cuốn ${cs.id.maCuonSach}</label>
								</div>
							</c:forEach>
							<c:if test="${empty danhSachCuonSach}">
								<span class="text-muted">Không còn cuốn sách nào "Có sẵn"</span>
							</c:if>
						</div>
					</div>

					<button type="submit" class="btn btn-primary">
						<i class="bi bi-save"></i> Lập phiếu
					</button>
					<a href="${pageContext.request.contextPath}/phieumuon/list"
						class="btn btn-secondary">Hủy</a>

				</form>
			</div>
		</div>
	</div>
</body>
</html>