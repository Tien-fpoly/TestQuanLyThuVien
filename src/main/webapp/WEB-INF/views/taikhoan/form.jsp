<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<title>Tài khoản</title>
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
				<h3 class="mb-0">${not empty editTaiKhoan ? 'Sửa tài khoản' : 'Thêm tài khoản'}</h3>
				<a href="${pageContext.request.contextPath}/" class="btn btn-sm btn-home"><i class="bi bi-house-door"></i> Trang chủ</a>
			</div>
			<div class="card-body">

				<c:if test="${not empty error}">
					<div class="alert alert-danger">${error}</div>
				</c:if>

				<form
					action="${pageContext.request.contextPath}/taikhoan/${not empty editTaiKhoan ? 'edit' : 'add'}"
					method="post">

					<c:if test="${not empty editTaiKhoan}">
						<input type="hidden" name="maTK" value="${editTaiKhoan.maTK}">
					</c:if>

					<div class="mb-3">
						<label class="form-label">Tên đăng nhập</label> <input type="text"
							class="form-control" name="tenDangNhap"
							value="${editTaiKhoan.tenDangNhap}" required>
					</div>

					<c:if test="${empty editTaiKhoan}">
						<div class="mb-3">
							<label class="form-label">Mật khẩu</label> <input type="password"
								class="form-control" name="matKhau" required>
						</div>
					</c:if>

					<div class="mb-3">
						<label class="form-label">Vai trò</label> <select
							class="form-select" name="role" required>
							<option value="DOCGIA"
								${editTaiKhoan.role == 'DOCGIA' ? 'selected' : ''}>Độc giả</option>
							<option value="THUTHU"
								${editTaiKhoan.role == 'THUTHU' ? 'selected' : ''}>Thủ thư</option>
							<option value="ADMIN"
								${editTaiKhoan.role == 'ADMIN' ? 'selected' : ''}>Admin</option>
						</select>
					</div>

					<div class="mb-3">
						<label class="form-label">Gắn với độc giả (nếu vai trò là
							Độc giả)</label> <select class="form-select" name="maDG">
							<option value="">-- Không --</option>
							<c:forEach var="dg" items="${danhSachDocGia}">
								<option value="${dg.maDG}"
									${editTaiKhoan.docGia.maDG == dg.maDG ? 'selected' : ''}>${dg.tenDG}
									(${dg.maDG})</option>
							</c:forEach>
						</select>
					</div>

					<div class="mb-3">
						<label class="form-label">Gắn với nhân viên (nếu vai trò
							là Thủ thư/Admin)</label> <select class="form-select" name="maNV">
							<option value="">-- Không --</option>
							<c:forEach var="nv" items="${danhSachNhanVien}">
								<option value="${nv.maNV}"
									${editTaiKhoan.nhanVien.maNV == nv.maNV ? 'selected' : ''}>${nv.tenNV}
									(${nv.maNV})</option>
							</c:forEach>
						</select>
					</div>

					<button type="submit" class="btn btn-primary">
						<i class="bi bi-save"></i> Lưu
					</button>
					<a href="${pageContext.request.contextPath}/taikhoan/list"
						class="btn btn-secondary">Hủy</a>

				</form>
			</div>
		</div>
	</div>
</body>
</html>