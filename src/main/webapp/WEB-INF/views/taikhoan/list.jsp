<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<title>Quản lý tài khoản</title>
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
				<h3 class="mb-0">Quản lý tài khoản</h3>
				<div>
					<a href="${pageContext.request.contextPath}/"
						class="btn btn-sm btn-home"><i class="bi bi-house-door"></i>
						Trang chủ</a> <a
						href="${pageContext.request.contextPath}/taikhoan/add"
						class="btn btn-success"><i class="bi bi-plus-circle"></i> Thêm
						tài khoản</a>
				</div>
			</div>
			<div class="card-body">

				<form action="${pageContext.request.contextPath}/taikhoan/list"
					method="get" class="row g-2 mb-3">
					<div class="col-md-10">
						<input type="text" class="form-control" name="keyword"
							placeholder="Nhập tên đăng nhập..." value="${keyword}">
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
							<th>Mã TK</th>
							<th>Tên đăng nhập</th>
							<th>Vai trò</th>
							<th>Độc giả / Nhân viên</th>
							<th>Trạng thái</th>
							<th class="text-center">Thao tác</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="item" items="${danhSachTaiKhoan}">
							<tr>
								<td>${item.maTK}</td>
								<td>${item.tenDangNhap}</td>
								<td>${item.role}</td>
								<td><c:if test="${not empty item.docGia}">${item.docGia.tenDG}</c:if>
									<c:if test="${not empty item.nhanVien}">${item.nhanVien.tenNV}</c:if>
								</td>
								<td>${item.trangThai}</td>
								<td class="text-center"><a
									href="${pageContext.request.contextPath}/taikhoan/edit?maTK=${item.maTK}"
									class="btn btn-sm btn-warning"><i class="bi bi-pencil"></i></a>
									<c:choose>
										<c:when test="${item.trangThai == 'Bị khóa'}">
											<a
												href="${pageContext.request.contextPath}/taikhoan/mokhoa?maTK=${item.maTK}"
												class="btn btn-sm btn-success"><i class="bi bi-unlock"></i>
												Mở khóa</a>
										</c:when>
										<c:otherwise>
											<a
												href="${pageContext.request.contextPath}/taikhoan/khoa?maTK=${item.maTK}"
												class="btn btn-sm btn-secondary"
												onclick="return confirm('Khóa tài khoản này?');"><i
												class="bi bi-lock"></i> Khóa</a>
										</c:otherwise>
									</c:choose> <a
									href="${pageContext.request.contextPath}/taikhoan/delete?maTK=${item.maTK}"
									class="btn btn-sm btn-danger"
									onclick="return confirm('Xóa tài khoản này?');"><i
										class="bi bi-trash"></i></a></td>
							</tr>
						</c:forEach>
						<c:if test="${empty danhSachTaiKhoan}">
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