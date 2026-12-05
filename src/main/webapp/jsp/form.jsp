<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<title>${empty sach ? 'Thêm sách' : 'Cập nhật sách'}</title>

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
	margin-top: 30px;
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

.btn-success {
	background-color: #16a34a;
	border-color: #16a34a;
}

.btn-outline-primary {
	color: #0f766e;
	border-color: #0f766e;
}

.btn-outline-primary:hover {
	background-color: #0f766e;
	border-color: #0f766e;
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

#previewImage {
	width: 220px;
	height: 300px;
	object-fit: cover;
	border: 1px solid #ddd;
	border-radius: 10px;
	display: block;
	margin: auto;
}
</style>

</head>
<body>

	<div class="container">

		<div class="card shadow">

			<div
				class="card-header d-flex justify-content-between align-items-center">
				<h3 class="mb-0">${empty sach ? 'THÊM SÁCH' : 'CẬP NHẬT SÁCH'}</h3>
				<a href="${pageContext.request.contextPath}/"
					class="btn btn-sm btn-home"><i class="bi bi-house-door"></i>
					Trang chủ</a>
			</div>

			<div class="card-body">

				<c:if test="${not empty error}">
					<div class="alert alert-danger">${error}</div>
				</c:if>

				<form
					action="${pageContext.request.contextPath}/sach/${empty sach ? 'add' : 'edit'}"
					method="post" enctype="multipart/form-data">

					<div class="row">

						<div class="col-md-7">

							<div class="mb-3">
								<label class="form-label">Mã sách</label> <input type="text"
									name="maSach" class="form-control" value="${sach.maSach}"
									<c:if test="${not empty sach}">readonly</c:if> required>
							</div>

							<div class="mb-3">
								<label class="form-label">Tên sách</label> <input type="text"
									name="tenSach" class="form-control" value="${sach.tenSach}"
									required>
							</div>

							<div class="mb-3">
								<label class="form-label">Đơn giá</label> <input type="number"
									step="0.01" name="donGia" class="form-control"
									value="${sach.donGia}">
							</div>

							<div class="mb-3">
								<label class="form-label">Số lượng</label> <input type="number"
									name="soLuong" class="form-control" value="${sach.soLuong}">
							</div>

							<div class="mb-3">

								<label class="form-label">Thể loại</label> <input type="text"
									name="tenTheLoai" list="theLoaiList" class="form-control"
									value="${sach.theLoai.tenTheLoai}"
									placeholder="Nhập tên thể loại (gõ mới sẽ tự tạo)">

								<datalist id="theLoaiList">
									<c:forEach items="${danhSachTheLoai}" var="tl">
										<option value="${tl.tenTheLoai}">
									</c:forEach>
								</datalist>

							</div>

							<div class="mb-3">

								<label class="form-label">Tác giả</label> <input type="text"
									name="tenTG" list="tacGiaList" class="form-control"
									value="${sach.tacGia.tenTG}"
									placeholder="Nhập tên tác giả (gõ mới sẽ tự tạo)">

								<datalist id="tacGiaList">
									<c:forEach items="${danhSachTacGia}" var="tg">
										<option value="${tg.tenTG}">
									</c:forEach>
								</datalist>

							</div>

							<div class="mb-3">

								<label class="form-label">Ngôn ngữ</label> <input type="text"
									name="tenNgonNgu" list="ngonNguList" class="form-control"
									value="${sach.ngonNgu.tenNgonNgu}"
									placeholder="Nhập ngôn ngữ (gõ mới sẽ tự tạo)">

								<datalist id="ngonNguList">
									<c:forEach items="${danhSachNgonNgu}" var="nn">
										<option value="${nn.tenNgonNgu}">
									</c:forEach>
								</datalist>

							</div>

							<div class="mb-3">

								<label class="form-label">Nhà xuất bản</label> <input
									type="text" name="tenNXB" list="nxbList" class="form-control"
									value="${sach.nhaXuatBan.tenNXB}"
									placeholder="Nhập tên NXB (gõ mới sẽ tự tạo)">

								<datalist id="nxbList">
									<c:forEach items="${danhSachNXB}" var="nxb">
										<option value="${nxb.tenNXB}">
									</c:forEach>
								</datalist>

							</div>

						</div>

						<div class="col-md-5">

							<label class="form-label"> Ảnh bìa </label> <input type="file"
								id="imageFile" name="imageFile" class="form-control"
								accept=".jpg,.jpeg,.png,.webp"> <br>

							<c:choose>

								<c:when test="${not empty sach.tenHinhAnh}">

									<img id="previewImage"
										src="${pageContext.request.contextPath}/images/books/${sach.tenHinhAnh}">

								</c:when>

								<c:otherwise>

									<img id="previewImage" src="" style="display: none;">

								</c:otherwise>

							</c:choose>

						</div>

					</div>

					<hr>

					<button type="submit" class="btn btn-success">${empty sach ? 'Thêm sách' : 'Cập nhật'}

					</button>

					<a href="${pageContext.request.contextPath}/sach/list"
						class="btn btn-secondary"> Quay lại </a>

				</form>

			</div>

		</div>

	</div>

	<script>
		const imageInput = document.getElementById("imageFile");
		const previewImage = document.getElementById("previewImage");

		imageInput.addEventListener("change", function() {

			if (this.files.length > 0) {

				previewImage.src = URL.createObjectURL(this.files[0]);

				previewImage.style.display = "block";

			}

		});
	</script>

</body>
</html>