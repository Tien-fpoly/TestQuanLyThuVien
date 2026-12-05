<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<title>Quản lý yêu cầu mượn</title>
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
				<h3 class="mb-0">
					Quản lý yêu cầu mượn <span class="badge bg-warning text-dark">${choDuyetCount}
						chờ duyệt</span>
				</h3>
				<a href="${pageContext.request.contextPath}/"
					class="btn btn-sm btn-home"><i class="bi bi-house-door"></i>
					Trang chủ</a>
			</div>
			<div class="card-body">

				<form action="${pageContext.request.contextPath}/yeucaumuon/list"
					method="get" class="row g-2 mb-3">
					<div class="col-md-10">
						<select class="form-select" name="trangThai">
							<option value="">-- Tất cả trạng thái --</option>
							<option value="Chờ duyệt"
								${trangThaiFilter == 'Chờ duyệt' ? 'selected' : ''}>Chờ
								duyệt</option>
							<option value="Đã duyệt"
								${trangThaiFilter == 'Đã duyệt' ? 'selected' : ''}>Đã
								duyệt</option>
							<option value="Từ chối"
								${trangThaiFilter == 'Từ chối' ? 'selected' : ''}>Từ
								chối</option>
							<option value="Đã hủy"
								${trangThaiFilter == 'Đã hủy' ? 'selected' : ''}>Đã hủy</option>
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
							<th>Mã yêu cầu</th>
							<th>Độc giả</th>
							<th>Sách</th>
							<th>Ngày gửi</th>
							<th>Số ngày mượn</th>
							<th>Tiền cọc</th>
							<th>Trạng thái</th>
							<th>Ghi chú</th>
							<th class="text-center" width="260">Thao tác</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="item" items="${danhSachYeuCau}">
							<tr>
								<td>${item.maYeuCau}</td>
								<td>${item.docGia.tenDG}</td>
								<td>${item.sach.tenSach}</td>
								<td>${item.ngayGui}</td>
								<td>${item.soNgayMuon}</td>
								<td><fmt:formatNumber value="${item.tienCoc}" type="number" /> VNĐ</td>
								<td>${item.trangThai}</td>
								<td>${item.ghiChu}</td>
								<td><c:if test="${item.trangThai == 'Chờ duyệt'}">

										<form method="get"
											action="${pageContext.request.contextPath}/yeucaumuon/duyet"
											class="d-inline">

											<input type="hidden" name="maYeuCau" value="${item.maYeuCau}">

											<button type="submit" class="btn btn-success btn-sm"
												onclick="return confirm('Duyệt yêu cầu này?')">
												Duyệt</button>

										</form>

										<button class="btn btn-danger btn-sm" data-bs-toggle="modal"
											data-bs-target="#modalTuChoi${item.maYeuCau}">Từ
											chối</button>

										<button class="btn btn-outline-danger btn-sm"
											data-bs-toggle="modal"
											data-bs-target="#modalHuyTT${item.maYeuCau}">Hủy yêu
											cầu</button>

									</c:if></td>
							</tr>

							<div class="modal fade" id="modalTuChoi${item.maYeuCau}"
								tabindex="-1">

								<div class="modal-dialog">

									<div class="modal-content">

										<form method="get"
											action="${pageContext.request.contextPath}/yeucaumuon/tuchoi">

											<div class="modal-header">

												<h5 class="modal-title">Từ chối yêu cầu</h5>

											</div>

											<div class="modal-body">

												<input type="hidden" name="maYeuCau"
													value="${item.maYeuCau}"> <label class="form-label">

													Lý do </label>

												<textarea class="form-control" name="ghiChu" rows="4"
													required></textarea>

											</div>

											<div class="modal-footer">

												<button class="btn btn-secondary" data-bs-dismiss="modal">

													Hủy</button>

												<button class="btn btn-danger">Xác nhận</button>

											</div>

										</form>

									</div>

								</div>

							</div>

							<!-- Modal: thủ thư hủy yêu cầu của người mượn (kèm lý do) -->
							<div class="modal fade" id="modalHuyTT${item.maYeuCau}" tabindex="-1">
								<div class="modal-dialog">
									<div class="modal-content">
										<form method="post"
											action="${pageContext.request.contextPath}/yeucaumuon/huy">
											<div class="modal-header">
												<h5 class="modal-title">Hủy yêu cầu mượn của độc giả</h5>
												<button type="button" class="btn-close"
													data-bs-dismiss="modal"></button>
											</div>
											<div class="modal-body">
												<input type="hidden" name="maYeuCau"
													value="${item.maYeuCau}">
												<p>
													Hủy yêu cầu mượn sách <strong>${item.sach.tenSach}</strong>
													của độc giả <strong>${item.docGia.tenDG}</strong>?
												</p>
												<label class="form-label">Lý do hủy</label>
												<textarea class="form-control" name="lyDoHuy" rows="4"
													required></textarea>
											</div>
											<div class="modal-footer">
												<button type="button" class="btn btn-secondary"
													data-bs-dismiss="modal">Đóng</button>
												<button type="submit" class="btn btn-danger">Xác nhận
													hủy</button>
											</div>
										</form>
									</div>
								</div>
							</div>
						</c:forEach>
						<c:if test="${empty danhSachYeuCau}">
							<tr>
								<td colspan="9" class="text-center text-muted">Không có dữ
									liệu</td>
							</tr>
						</c:if>
					</tbody>
				</table>

			</div>
		</div>
	</div>
	<script
		src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>