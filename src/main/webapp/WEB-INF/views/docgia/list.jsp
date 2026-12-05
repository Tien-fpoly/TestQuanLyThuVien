<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<title>Quản lý độc giả</title>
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
				<h3 class="mb-0">Quản lý độc giả</h3>
				<div>
					<a href="${pageContext.request.contextPath}/"
						class="btn btn-sm btn-home"><i class="bi bi-house-door"></i>
						Trang chủ</a> <a href="${pageContext.request.contextPath}/docgia/add"
						class="btn btn-success"><i class="bi bi-plus-circle"></i> Thêm
						độc giả</a>
				</div>
			</div>
			<div class="card-body">

				<form action="${pageContext.request.contextPath}/docgia/list"
					method="get" class="row g-2 mb-3">
					<div class="col-md-10">
						<input type="text" class="form-control" name="keyword"
							placeholder="Nhập tên độc giả..." value="${keyword}">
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
							<th>Mã ĐG</th>
							<th>Họ tên</th>
							<th>Địa chỉ</th>
							<th>Ngày sinh</th>
							<th>Giới tính</th>
							<th>Email</th>
							<th>Loại độc giả</th>
							<th class="text-center">Thao tác</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="item" items="${danhSachDocGia}">
							<tr>
								<td>${item.maDG}</td>
								<td>${item.tenDG}</td>
								<td>${item.diaChi}</td>
								<td>${item.ngaySinh}</td>
								<td>${item.gioiTinh}</td>
								<td>${item.email}</td>
								<td>${item.loaiDocGia.tenLoaiDG}</td>
								<td class="text-center"><a
									href="${pageContext.request.contextPath}/docgia/detail?maDG=${item.maDG}"
									class="btn btn-sm btn-info"><i class="bi bi-eye"></i></a> <a
									href="${pageContext.request.contextPath}/docgia/edit?maDG=${item.maDG}"
									class="btn btn-sm btn-warning"><i class="bi bi-pencil"></i></a>
									<a
									href="${pageContext.request.contextPath}/docgia/delete?maDG=${item.maDG}"
									class="btn btn-sm btn-danger"
									onclick="return confirm('Xóa độc giả này?');"><i
										class="bi bi-trash"></i></a></td>
							</tr>
						</c:forEach>
						<c:if test="${empty danhSachDocGia}">
							<tr>
								<td colspan="8" class="text-center text-muted">Không có dữ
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