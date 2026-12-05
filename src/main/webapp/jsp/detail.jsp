<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<!DOCTYPE html>
<html lang="vi">

<head>

<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Chi tiết sách</title>

<!-- Bootstrap -->

<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
	rel="stylesheet">

<!-- Bootstrap Icons -->

<link
	href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css"
	rel="stylesheet">

<!-- Google Font -->

<link
	href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap"
	rel="stylesheet">

<style>
* {
	font-family: 'Poppins', sans-serif;
}

body {
	background: #f5f7fb;
}

.navbar {
	background: #0f766e;
}

.navbar-brand {
	color: white !important;
	font-weight: bold;
	font-size: 28px;
}

.nav-link {
	color: white !important;
}

.product-box {
	background: white;
	border-radius: 20px;
	margin-top: 40px;
	padding: 40px;
	box-shadow: 0 10px 25px rgba(0, 0, 0, .08);
}

.main-image {
	width: 100%;
	height: 520px;
	border-radius: 15px;
	object-fit: cover;
	border: 1px solid #eee;
}

.thumb {
	height: 90px;
	width: 90px;
	object-fit: cover;
	border-radius: 10px;
	cursor: pointer;
	border: 2px solid transparent;
	transition: .3s;
}

.thumb:hover {
	border-color: #0f766e;
}

.book-title {
	font-size: 36px;
	font-weight: 700;
}

.price {
	color: #dc3545;
	font-size: 34px;
	font-weight: bold;
}

.info {
	margin-top: 15px;
	line-height: 35px;
}

.badge-stock {
	background: #198754;
	padding: 8px 18px;
	border-radius: 30px;
	color: white;
}

.section-title {
	font-weight: 700;
	font-size: 30px;
	margin-top: 70px;
	margin-bottom: 25px;
}

.card-book {
	border: none;
	border-radius: 18px;
	overflow: hidden;
	transition: .3s;
	box-shadow: 0 5px 15px rgba(0, 0, 0, .08);
}

.card-book:hover {
	transform: translateY(-8px);
}

.card-book img {
	height: 250px;
	object-fit: cover;
}

footer {
	background: #212529;
	color: white;
	margin-top: 80px;
	padding: 40px;
}
</style>

</head>

<body>

	<nav class="navbar navbar-expand-lg">

		<div class="container">

			<a class="navbar-brand"
				href="${pageContext.request.contextPath}/home"> <i
				class="bi bi-book-half"></i> LibraryX

			</a> <a href="${pageContext.request.contextPath}/cart/view"
				class="btn btn-outline-light ms-auto position-relative"> <i
				class="bi bi-cart3"></i> Giỏ hàng <c:if
					test="${not empty sessionScope.cart and sessionScope.cart.tongSoLuong > 0}">
					<span
						class="badge rounded-pill bg-danger position-absolute top-0 start-100 translate-middle">
						${sessionScope.cart.tongSoLuong} </span>
				</c:if>

			</a>

		</div>

	</nav>

	<div class="container">

		<div class="product-box">

			<div class="row">

				<!-- ẢNH -->

				<div class="col-lg-5">

					<img id="mainImage"
						src="${pageContext.request.contextPath}/images/books/${sach.tenHinhAnh}"
						class="main-image">

				</div>

				<!-- THÔNG TIN -->

				<div class="col-lg-7">

					<div class="book-title">${sach.tenSach}</div>

					<div class="mt-2">

						⭐⭐⭐⭐⭐ <span class="text-secondary"> (125 đánh giá) </span>

					</div>

					<div class="price mt-3">${sach.donGia}VNĐ</div>

					<hr>

					<div class="info">

						<p>

							<strong>Tác giả:</strong> ${sach.tacGia.tenTG}

						</p>

						<p>

							<strong>Thể loại:</strong> ${sach.theLoai.tenTheLoai}

						</p>

						<p>

							<strong>Ngôn ngữ:</strong> ${sach.ngonNgu.tenNgonNgu}

						</p>

						<p>

							<strong>Nhà xuất bản:</strong> ${sach.nhaXuatBan.tenNXB}

						</p>

						<p>

							<strong>Số lượng còn:</strong> <span class="badge-stock">

								${sach.soLuong} </span>

						</p>

					</div>

					<hr>
					<!-- ==========================
                    CHỌN SỐ LƯỢNG
                =========================== -->

					<form action="${pageContext.request.contextPath}/cart/add"
						method="post">

						<input type="hidden" name="maSach" value="${sach.maSach}">

						<div class="row mt-4">

							<div class="col-md-4">

								<label class="form-label"> Số lượng </label> <input
									type="number" class="form-control" name="soLuong" min="1"
									max="${sach.soLuong}" value="1">

							</div>

						</div>

						<div class="mt-4">

							<button class="btn btn-success btn-lg">
								<i class="bi bi-cart-plus"></i> Thêm vào giỏ hàng
							</button>

							<!-- Nút Mượn sách -->
							<c:choose>
								<c:when test="${not empty sessionScope.taiKhoan}">
									<button type="button" class="btn btn-primary btn-lg ms-2"
										data-bs-toggle="modal" data-bs-target="#modalMuonSach">
										<i class="bi bi-journal-check"></i> Mượn sách
									</button>
								</c:when>
								<c:otherwise>
									<a href="${pageContext.request.contextPath}/login"
										class="btn btn-primary btn-lg ms-2"> <i
										class="bi bi-journal-check"></i> Mượn sách
									</a>
								</c:otherwise>
							</c:choose>

							<a href="${pageContext.request.contextPath}/home"
								class="btn btn-outline-secondary btn-lg ms-2"> <i
								class="bi bi-arrow-left"></i> Quay lại
							</a>

						</div>

					</form>

					<!-- ==========================
                    CỬA SỔ (MODAL) MƯỢN SÁCH
                =========================== -->
					<div class="modal fade" id="modalMuonSach" tabindex="-1"
						aria-labelledby="modalMuonSachLabel" aria-hidden="true">
						<div class="modal-dialog">
							<div class="modal-content">
								<form action="${pageContext.request.contextPath}/yeucaumuon/gui"
									method="post">

									<div class="modal-header">
										<h5 class="modal-title" id="modalMuonSachLabel">
											<i class="bi bi-journal-check"></i> Yêu cầu mượn sách
										</h5>
										<button type="button" class="btn-close"
											data-bs-dismiss="modal"></button>
									</div>

									<div class="modal-body">

										<input type="hidden" name="maSach" value="${sach.maSach}">

										<div class="mb-3">
											<label class="form-label">Sách muốn mượn</label> <input
												class="form-control" value="${sach.tenSach}" readonly>
										</div>

										<div class="mb-3">
											<label class="form-label">Họ tên người mượn</label> <input
												type="text" name="hoTen" class="form-control"
												value="${sessionScope.taiKhoan.docGia.tenDG}" required>
										</div>

										<div class="mb-3">
											<label class="form-label">Email liên hệ</label> <input
												type="email" name="email" class="form-control"
												value="${sessionScope.taiKhoan.docGia.email}" required>
										</div>

										<div class="mb-3">
											<label class="form-label">Số ngày muốn mượn</label> <input
												type="number" name="soNgayMuon" min="1" value="7"
												class="form-control" required>
										</div>

										<div class="mb-2">
											<label class="form-label">Tiền cọc</label> <input
												class="form-control" value="${sach.donGia}VNĐ" readonly>
											<div class="form-text">
												Tiền cọc = giá trị cuốn sách, thanh toán bằng <strong>tiền
													mặt</strong> tại quầy thư viện khi thủ thư duyệt yêu cầu và bạn đến
												nhận sách.
											</div>
										</div>

									</div>

									<div class="modal-footer">
										<button type="button" class="btn btn-secondary"
											data-bs-dismiss="modal">Đóng</button>
										<button type="submit" class="btn btn-primary">
											<i class="bi bi-send-check"></i> Gửi yêu cầu mượn
										</button>
									</div>

								</form>
							</div>
						</div>
					</div>

				</div>

			</div>

		</div>

	</div>



	<!-- ==========================
        MÔ TẢ
=========================== -->

	<div class="container">

		<div class="product-box">

			<h3>Giới thiệu sách</h3>

			<hr>

			<p>

				<strong>${sach.tenSach}</strong> là đầu sách thuộc thể loại <strong>${sach.theLoai.tenTheLoai}</strong>,

				được viết bởi <strong>${sach.tacGia.tenTG}</strong> và phát hành bởi

				<strong>${sach.nhaXuatBan.tenNXB}</strong>.

			</p>

			<p>Cuốn sách phù hợp cho sinh viên, lập trình viên và những người
				muốn nâng cao kiến thức chuyên môn.</p>

		</div>

	</div>



	<!-- ==========================
        SÁCH CÙNG THỂ LOẠI
=========================== -->

	<div class="container">

		<h2 class="section-title">Sách cùng thể loại</h2>

		<div class="row g-4">

			<c:forEach items="${danhSachLienQuan}" var="book">

				<div class="col-lg-3 col-md-6">

					<div class="card card-book">

						<c:choose>

							<c:when test="${not empty book.tenHinhAnh}">

								<img
									src="${pageContext.request.contextPath}/images/books/${book.tenHinhAnh}">
							</c:when>

							<c:otherwise>

								<img src="https://placehold.co/400x500?text=Book">

							</c:otherwise>

						</c:choose>

						<div class="card-body">

							<h6>${book.tenSach}</h6>

							<p class="text-danger fw-bold">${book.donGia}VNĐ</p>

							<a
								href="${pageContext.request.contextPath}/sach/detail?maSach=${book.maSach}"
								class="btn btn-success w-100"> Xem chi tiết </a>

						</div>

					</div>

				</div>

			</c:forEach>

		</div>

	</div>



	<footer>

		<div class="container">

			<div class="row">

				<div class="col-lg-6">

					<h4>

						<i class="bi bi-book-half"></i> LibraryX

					</h4>

					<p>Hệ thống quản lý thư viện hiện đại.</p>

				</div>

				<div class="col-lg-6 text-end">© 2026 Library Management
					System</div>

			</div>

		</div>

	</footer>



	<script>
		function changeImage(src) {

			document.getElementById("mainImage").src = src;

		}
	</script>



	<script
		src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>

</html>