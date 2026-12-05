<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<!DOCTYPE html>
<html lang="vi">

<head>

<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">

<meta name="viewport" content="width=device-width, initial-scale=1">

<title>Library Management</title>

<!-- Google Font -->

<link rel="preconnect" href="https://fonts.googleapis.com">

<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>

<link
	href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700;800&display=swap"
	rel="stylesheet">

<!-- Bootstrap -->

<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
	rel="stylesheet">

<!-- Bootstrap Icon -->

<link
	href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"
	rel="stylesheet">


<style>
* {
	font-family: 'Poppins', sans-serif;
}

body {
	background: #f4f6fb;
}

a {
	text-decoration: none;
}

/*======================
              NAVBAR
        =======================*/
.navbar {
	background: linear-gradient(90deg, #0f766e, #115e59 60%, #0d9488);
	padding: 14px 0;
	box-shadow: 0 4px 20px rgba(15, 118, 110, .25);
	position: sticky;
	top: 0;
	z-index: 1030;
}

.navbar-brand {
	color: white !important;
	font-size: 26px;
	font-weight: 800;
	letter-spacing: .3px;
}

.navbar-nav .nav-link {
	color: rgba(255, 255, 255, .9) !important;
	margin-left: 6px;
	font-weight: 500;
	padding: 8px 14px !important;
	border-radius: 20px;
	transition: .25s;
}

.navbar-nav .nav-link:hover {
	color: #0f766e !important;
	background: #ffd54f;
}

.search-box {
	width: 300px;
}

.search-box input {
	border-radius: 25px;
	border: none;
}

.btn-login, .btn-cart {
	border-radius: 25px;
	padding: 8px 18px;
	font-weight: 600;
}

.user-chip {
	background: rgba(255, 255, 255, .15);
	color: #fff;
	border-radius: 25px;
	padding: 8px 16px;
	font-weight: 500;
	font-size: 14px;
}

/*======================
             LAYOUT / SIDEBAR
        =======================*/
.layout-wrap {
	display: flex;
	align-items: flex-start;
	gap: 24px;
	max-width: 1400px;
	margin: 24px auto 0;
	padding: 0 16px;
}

.sidebar {
	width: 250px;
	flex-shrink: 0;
	background: white;
	border-radius: 18px;
	box-shadow: 0 6px 24px rgba(15, 23, 42, .06);
	padding: 18px 14px;
	position: sticky;
	top: 90px;
}

.sidebar .side-title {
	font-size: 12px;
	text-transform: uppercase;
	letter-spacing: .6px;
	color: #94a3b8;
	font-weight: 700;
	margin: 14px 10px 8px;
}

.sidebar .side-title:first-child {
	margin-top: 4px;
}

.sidebar a.side-link {
	display: flex;
	align-items: center;
	gap: 10px;
	color: #334155;
	font-weight: 500;
	font-size: 14.5px;
	padding: 10px 12px;
	border-radius: 12px;
	margin-bottom: 3px;
	transition: .2s;
}

.sidebar a.side-link i {
	font-size: 17px;
	color: #0f766e;
	width: 20px;
	text-align: center;
}

.sidebar a.side-link:hover {
	background: #ecfdf5;
	color: #0f766e;
	transform: translateX(3px);
}

.sidebar a.side-link.logout {
	color: #e11d48;
}

.sidebar a.side-link.logout i {
	color: #e11d48;
}

.sidebar a.side-link.logout:hover {
	background: #fef2f2;
}

.sidebar hr {
	margin: 12px 6px;
	border-color: #eef2f7;
}

.main-content {
	flex: 1;
	min-width: 0;
}

/*======================
              HERO
        =======================*/
.hero {
	border-radius: 28px;
	overflow: hidden;
	background: linear-gradient(135deg, #0f766e, #0d9488 55%, #134e4a);
	color: white;
	padding: 60px 55px;
	position: relative;
}

.hero::after {
	content: "";
	position: absolute;
	width: 280px;
	height: 280px;
	background: rgba(255, 255, 255, .08);
	border-radius: 50%;
	right: -80px;
	top: -80px;
}

.hero h1 {
	font-size: 44px;
	font-weight: 800;
	line-height: 1.2;
}

.hero p {
	font-size: 16.5px;
	margin-top: 18px;
	line-height: 30px;
	opacity: .92;
}

.btn-discover {
	margin-top: 22px;
	border-radius: 30px;
	padding: 12px 32px;
	font-size: 16px;
	font-weight: 600;
	border: none;
}

.hero img {
	width: 100%;
	filter: drop-shadow(0 20px 25px rgba(0, 0, 0, .25));
}

/*======================
              STATISTICS
        =======================*/
.stat-box {
	background: white;
	border-radius: 20px;
	padding: 24px;
	text-align: center;
	box-shadow: 0 6px 20px rgba(15, 23, 42, .05);
	transition: .3s;
	border: 1px solid #f1f5f9;
}

.stat-box:hover {
	transform: translateY(-6px);
	box-shadow: 0 12px 28px rgba(15, 118, 110, .12);
}

.stat-box i {
	font-size: 34px;
	color: #0f766e;
	background: #ecfdf5;
	width: 64px;
	height: 64px;
	line-height: 64px;
	border-radius: 50%;
	display: inline-block;
}

.stat-box h3 {
	margin-top: 14px;
	font-weight: 800;
	color: #0f172a;
}

.stat-box p {
	color: #94a3b8;
	margin-bottom: 0;
	font-size: 14px;
}

/*======================
             CATEGORY
        =======================*/
.section-title {
	font-size: 26px;
	font-weight: 800;
	margin-bottom: 22px;
	color: #0f172a;
}

.category {
	background: white;
	border-radius: 18px;
	padding: 20px 14px;
	text-align: center;
	transition: .3s;
	cursor: pointer;
	box-shadow: 0 4px 14px rgba(15, 23, 42, .05);
	border: 1px solid #f1f5f9;
}

.category:hover {
	background: #0f766e;
	color: white;
	transform: translateY(-5px);
	border-color: #0f766e;
}

.category i {
	font-size: 32px;
	margin-bottom: 12px;
	color: inherit;
}

.category h6 {
	font-weight: 600;
	margin-bottom: 0;
}

/*======================
            BOOK CARD
        =======================*/
.book-card {
	background: white;
	border-radius: 18px;
	overflow: hidden;
	transition: .3s;
	box-shadow: 0 4px 16px rgba(15, 23, 42, .06);
	border: 1px solid #f1f5f9;
	height: 100%;
}

.book-card:hover {
	transform: translateY(-8px);
	box-shadow: 0 14px 30px rgba(15, 118, 110, .14);
}

.book-img {
	width: 100%;
	height: 240px;
	object-fit: cover;
	background: #f3f3f3;
}

.book-body {
	padding: 18px;
}

.book-title {
	font-size: 16.5px;
	font-weight: 600;
	height: 48px;
	overflow: hidden;
	color: #0f172a;
}

.price {
	color: #e11d48;
	font-size: 20px;
	font-weight: 800;
}

.btn-detail {
	width: 100%;
	border-radius: 25px;
	font-weight: 600;
}

.rating {
	color: #ffc107;
	margin-bottom: 8px;
	font-size: 14px;
}

@media ( max-width : 991px) {
	.layout-wrap {
		flex-direction: column;
	}
	.sidebar {
		width: 100%;
		position: static;
	}
}

/*======================
          3D BOOK
=======================*/
#book3d {
	width: 100%;
	height: 360px;
	position: relative;
	cursor: grab;
	touch-action: none;
}

#book3d:active {
	cursor: grabbing;
}

#book3d canvas {
	display: block;
	width: 100% !important;
	height: 100% !important;
}

@media (max-width: 991px) {
	#book3d {
		height: 320px;
		margin-top: 25px;
	}
}

@media (max-width: 576px) {
	#book3d {
		height: 280px;
	}
}

</style>

</head>

<body>


	<!-- ==========================
        NAVBAR
=========================== -->

	<nav class="navbar navbar-expand-lg">

		<div class="container">

			<a class="navbar-brand" href="${pageContext.request.contextPath}/">

				<i class="bi bi-book-half"></i> LibraryX

			</a>

			<button class="navbar-toggler bg-white" data-bs-toggle="collapse"
				data-bs-target="#menu">

				<span class="navbar-toggler-icon"></span>

			</button>

			<div class="collapse navbar-collapse" id="menu">

				<ul class="navbar-nav ms-4">

					<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/"> Trang chủ </a></li>

					<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/sach/list"> Danh mục

					</a></li>

					<li class="nav-item"><a class="nav-link" href="#"> Giới
							thiệu </a></li>

				</ul>

				<form class="d-flex ms-auto me-3 search-box">

					<input class="form-control" placeholder="Tìm kiếm sách...">

				</form>

				<a href="${pageContext.request.contextPath}/cart/view" class="btn btn-outline-light btn-cart me-2 position-relative">

					<i class="bi bi-cart3"></i> Giỏ hàng <c:if
						test="${not empty sessionScope.cart and sessionScope.cart.tongSoLuong > 0}">
						<span
							class="badge rounded-pill bg-danger position-absolute top-0 start-100 translate-middle">
							${sessionScope.cart.tongSoLuong} </span>
					</c:if>

				</a>

				<c:choose>

					<c:when test="${not empty sessionScope.taiKhoan}">

						<span class="user-chip me-2"> <i
							class="bi bi-person-circle"></i>
							${sessionScope.taiKhoan.tenDangNhap}
						</span>

						<a href="${pageContext.request.contextPath}/logout" class="btn btn-warning btn-login"> <i
							class="bi bi-box-arrow-right"></i> Đăng xuất

						</a>

					</c:when>

					<c:otherwise>

						<a href="${pageContext.request.contextPath}/login" class="btn btn-warning btn-login"> <i
							class="bi bi-box-arrow-in-right"></i> Đăng nhập

						</a>

					</c:otherwise>

				</c:choose>

			</div>

		</div>

	</nav>


	<!-- ==========================
     LAYOUT: SIDEBAR + CONTENT
=========================== -->

	<div class="layout-wrap">

		<c:if test="${not empty sessionScope.role}">

			<aside class="sidebar">

				<c:choose>

					<%-- ============ ADMIN / THỦ THƯ ============ --%>
					<c:when
						test="${sessionScope.role == 'ADMIN' or sessionScope.role == 'THUTHU'}">

						<div class="side-title">Danh mục sách</div>

						<a class="side-link" href="${pageContext.request.contextPath}/sach/list"> <i
							class="bi bi-book"></i> Quản lý sách
						</a>
						<a class="side-link" href="${pageContext.request.contextPath}/cuonsach/list"> <i
							class="bi bi-journal-bookmark"></i> Cuốn sách
						</a>
						<a class="side-link" href="${pageContext.request.contextPath}/theloai/list"> <i
							class="bi bi-tags"></i> Thể loại
						</a>
						<a class="side-link" href="${pageContext.request.contextPath}/tacgia/list"> <i
							class="bi bi-person-lines-fill"></i> Tác giả
						</a>
						<a class="side-link" href="${pageContext.request.contextPath}/nhaxuatban/list"> <i
							class="bi bi-building"></i> Nhà xuất bản
						</a>
						<a class="side-link" href="${pageContext.request.contextPath}/ngonngu/list"> <i
							class="bi bi-translate"></i> Ngôn ngữ
						</a>
						<a class="side-link" href="${pageContext.request.contextPath}/hinhanh/list"> <i
							class="bi bi-image"></i> Hình ảnh
						</a>

						<hr>

						<div class="side-title">Mượn &amp; trả</div>

						<a class="side-link" href="${pageContext.request.contextPath}/yeucaumuon/list"> <i
							class="bi bi-inbox"></i> Yêu cầu mượn
						</a>
						<a class="side-link" href="${pageContext.request.contextPath}/phieumuon/list"> <i
							class="bi bi-journal-check"></i> Phiếu mượn
						</a>
						<a class="side-link" href="${pageContext.request.contextPath}/phieuphat/list"> <i
							class="bi bi-cash-coin"></i> Phiếu phạt
						</a>
						<a class="side-link" href="${pageContext.request.contextPath}/hoadon/list"> <i
							class="bi bi-receipt"></i> Hóa đơn
						</a>

						<hr>

						<div class="side-title">Con người</div>

						<a class="side-link" href="${pageContext.request.contextPath}/docgia/list"> <i
							class="bi bi-people"></i> Độc giả
						</a>
						<a class="side-link" href="${pageContext.request.contextPath}/loaidocgia/list"> <i
							class="bi bi-person-badge"></i> Loại độc giả
						</a>
						<a class="side-link" href="${pageContext.request.contextPath}/nhanvien/list"> <i
							class="bi bi-person-workspace"></i> Nhân viên
						</a>
						<a class="side-link" href="${pageContext.request.contextPath}/taikhoan/list"> <i
							class="bi bi-shield-lock"></i> Tài khoản
						</a>

						<hr>
						<div class="side-title">Thống kê</div>

						<a class="side-link" href="${pageContext.request.contextPath}/thongke"> <i
							class="bi bi-bar-chart-line"></i> Thống kê
						</a>

						<a class="side-link" href="${pageContext.request.contextPath}/taikhoan/doi-mat-khau">
							<i class="bi bi-key"></i> Đổi mật khẩu
						</a>
						<a class="side-link logout" href="${pageContext.request.contextPath}/logout"> <i
							class="bi bi-box-arrow-right"></i> Đăng xuất
						</a>

					</c:when>

					<%-- ============ ĐỘC GIẢ ============ --%>
					<c:otherwise>

						<div class="side-title">Tài khoản của tôi</div>

						<a class="side-link" href="${pageContext.request.contextPath}/yeucaumuon/cua-toi">
							<i class="bi bi-inbox"></i> Yêu cầu mượn của tôi
						</a>

						<a class="side-link" href="${pageContext.request.contextPath}/phieumuon/dang-muon">
							<i class="bi bi-journal-bookmark"></i> Sách tôi đang mượn
						</a>
						
						<a class="side-link" href="${pageContext.request.contextPath}/hoadon/cua-toi"> <i
							class="bi bi-receipt"></i> Hóa đơn của tôi
						</a>
						<a class="side-link" href="${pageContext.request.contextPath}/vi/cua-toi"> <i
							class="bi bi-wallet2"></i> Ví của tôi
						</a>
						<a class="side-link" href="${pageContext.request.contextPath}/cart/view"> <i
							class="bi bi-cart3"></i> Giỏ hàng
						</a>

						<hr>

						<a class="side-link" href="${pageContext.request.contextPath}/taikhoan/doi-mat-khau">
							<i class="bi bi-key"></i> Đổi mật khẩu
						</a>
						<a class="side-link logout" href="${pageContext.request.contextPath}/logout"> <i
							class="bi bi-box-arrow-right"></i> Đăng xuất
						</a>

					</c:otherwise>

				</c:choose>

			</aside>

		</c:if>

		<div class="main-content">

			<!-- ==========================
                  HERO
        =========================== -->

			<div class="hero">

				<div class="row align-items-center">

					<div class="col-lg-6">

						<h1>Thư viện số hiện đại</h1>

						<p>Khám phá hàng nghìn đầu sách chất lượng, tìm kiếm nhanh
							chóng và quản lý việc mượn sách dễ dàng chỉ với vài thao tác.</p>


					</div>

					<div class="col-lg-6">

						<div id="book3d"></div>

					</div>

				</div>

			</div>


			<!-- ==========================
                STATISTICS
        =========================== -->

			<div class="mt-5">

				<div class="row g-4">

					<div class="col-lg-3">

						<div class="stat-box">

							<i class="bi bi-book"></i>

							<h3>10.000+</h3>

							<p>Đầu sách</p>

						</div>

					</div>

					<div class="col-lg-3">

						<div class="stat-box">

							<i class="bi bi-people"></i>

							<h3>2.500+</h3>

							<p>Độc giả</p>

						</div>

					</div>

					<div class="col-lg-3">

						<div class="stat-box">

							<i class="bi bi-building"></i>

							<h3>30+</h3>

							<p>Nhà xuất bản</p>

						</div>

					</div>

					<div class="col-lg-3">

						<div class="stat-box">

							<i class="bi bi-tags"></i>

							<h3>50+</h3>

							<p>Thể loại</p>

						</div>

					</div>

				</div>

			</div>


			<!-- ==========================
                CATEGORY
        =========================== -->

			<div class="mt-5">

				<h2 class="section-title">Danh mục nổi bật</h2>

				<div class="row g-3">

					<div class="col-md-2">
						<div class="category">
							<i class="bi bi-cpu"></i>
							<h6>Công nghệ</h6>
						</div>
					</div>

					<div class="col-md-2">
						<div class="category">
							<i class="bi bi-globe2"></i>
							<h6>Ngoại ngữ</h6>
						</div>
					</div>

					<div class="col-md-2">
						<div class="category">
							<i class="bi bi-bank"></i>
							<h6>Kinh tế</h6>
						</div>
					</div>

					<div class="col-md-2">
						<div class="category">
							<i class="bi bi-journal-richtext"></i>
							<h6>Tiểu thuyết</h6>
						</div>
					</div>

					<div class="col-md-2">
						<div class="category">
							<i class="bi bi-lightbulb"></i>
							<h6>Kỹ năng</h6>
						</div>
					</div>

					<div class="col-md-2">
						<div class="category">
							<i class="bi bi-bookmark-star"></i>
							<h6>Khác</h6>
						</div>
					</div>

				</div>

			</div>


			<!-- ==========================
              SÁCH NỔI BẬT
        =========================== -->

			<div class="mt-5">

				<h2 class="section-title">Sách nổi bật</h2>

				<div class="row g-4">
					<c:choose>

						<c:when test="${not empty danhSachSach}">

							<c:forEach items="${danhSachSach}" var="sach">

								<div class="col-lg-3 col-md-6">

									<div class="book-card">

										<img class="book-img"
											src="${pageContext.request.contextPath}/images/books/${sach.tenHinhAnh}"
											alt="${sach.tenSach}">

										<div class="book-body">

											<div class="book-title">${sach.tenSach}</div>

											<div class="rating">★★★★★</div>

											<div class="price">${sach.donGia}VNĐ</div>

											<p class="text-muted">Còn ${sach.soLuong} quyển</p>

											<a href="${pageContext.request.contextPath}/sach/detail?maSach=${sach.maSach}" class="btn btn-success btn-detail"> <i class="bi bi-eye"></i>

												Xem chi tiết

											</a>

										</div>

									</div>

								</div>

							</c:forEach>

						</c:when>

						<c:otherwise>

							<!-- Dữ liệu demo khi chưa kết nối Servlet -->

							<c:forEach begin="1" end="8">

								<div class="col-lg-3 col-md-6">

									<div class="book-card">

										<img class="book-img"
											src="${pageContext.request.contextPath}/images/books/no-image.png"
											alt="No Image">

										<div class="book-body">

											<div class="book-title">Java Programming</div>

											<div class="rating">★★★★★</div>

											<div class="price">250.000 VNĐ</div>

											<p class="text-muted">Còn 20 quyển</p>

											<button class="btn btn-success btn-detail">

												<i class="bi bi-eye"></i> Xem chi tiết

											</button>

										</div>

									</div>

								</div>

							</c:forEach>

						</c:otherwise>

					</c:choose>

				</div>

			</div>


			<!-- ==========================
                GIỚI THIỆU
        =========================== -->

			<div class="mt-5">

				<div class="hero">

					<div class="row align-items-center">

						<div class="col-lg-7">

							<h2>Vì sao nên chọn LibraryX?</h2>

							<p>Chúng tôi mang đến trải nghiệm đọc sách trực tuyến hiện
								đại, tìm kiếm nhanh, giao diện thân thiện và hệ thống quản lý
								thư viện thông minh dành cho sinh viên và độc giả.</p>

						</div>

						<div class="col-lg-5 text-center">

							<i class="bi bi-book" style="font-size: 160px;"></i>

						</div>

					</div>

				</div>

			</div>

		</div>

	</div>


	<!-- ==========================
          FOOTER
=========================== -->

	<footer class="mt-5">

		<div class="container-fluid bg-dark text-white">

			<div class="container py-5">

				<div class="row">

					<div class="col-lg-4">

						<h4>

							<i class="bi bi-book-half"></i> LibraryX

						</h4>

						<p>Hệ thống quản lý thư viện hiện đại, hỗ trợ mượn sách, mua
							sách và quản lý độc giả.</p>

					</div>

					<div class="col-lg-4">

						<h5>Liên kết</h5>

						<p>Trang chủ</p>

						<p>Danh mục</p>

						<p>Liên hệ</p>

						<p>Đăng nhập</p>

					</div>

					<div class="col-lg-4">

						<h5>Liên hệ</h5>

						<p>

							<i class="bi bi-envelope"></i> quanhuu210209@gmail.com

						</p>

						<p>

							<i class="bi bi-telephone"></i> 0902670683

						</p>

						<p>

							<i class="bi bi-geo-alt"></i> TP. Hồ Chí Minh

						</p>

					</div>

				</div>

				<hr>

				<div class="text-center">© 2026 Library X</div>

			</div>

		</div>

	</footer>

<script type="importmap">
{
	"imports": {
		"three": "https://cdn.jsdelivr.net/npm/three@0.164.1/build/three.module.js",
		"three/addons/": "https://cdn.jsdelivr.net/npm/three@0.164.1/examples/jsm/"
	}
}
</script>

<script type="module">
	import * as THREE from 'three';
	import { OrbitControls } from 'three/addons/controls/OrbitControls.js';

	const container = document.getElementById('book3d');

	if (container) {

		/* =========================
		   SCENE, CAMERA, RENDERER
		========================= */

		const scene = new THREE.Scene();

		const camera = new THREE.PerspectiveCamera(
			38,
			container.clientWidth / container.clientHeight,
			0.1,
			100
		);

		camera.position.set(0, 0.35, 6);

		const renderer = new THREE.WebGLRenderer({
			antialias: true,
			alpha: true
		});

		renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
		renderer.setSize(container.clientWidth, container.clientHeight);
		renderer.setClearColor(0x000000, 0);

		// Giúp màu sắc model đẹp và chân thực hơn
		renderer.outputColorSpace = THREE.SRGBColorSpace;
		renderer.toneMapping = THREE.ACESFilmicToneMapping;
		renderer.toneMappingExposure = 1.15;

		container.appendChild(renderer.domElement);


		/* =========================
		            LIGHTS
		========================= */

		const ambientLight = new THREE.AmbientLight(0xffffff, 1.3);
		scene.add(ambientLight);

		const keyLight = new THREE.DirectionalLight(0xffffff, 2.4);
		keyLight.position.set(4, 6, 6);
		scene.add(keyLight);

		const fillLight = new THREE.DirectionalLight(0xffd166, 1.2);
		fillLight.position.set(-5, 1, 4);
		scene.add(fillLight);

		const rimLight = new THREE.DirectionalLight(0x99f6e4, 1.5);
		rimLight.position.set(-4, 4, -5);
		scene.add(rimLight);


		/* =========================
		        MATERIALS
		========================= */

		const coverMaterial = new THREE.MeshStandardMaterial({
			color: 0xf59e0b,
			roughness: 0.38,
			metalness: 0.08
		});

		const darkCoverMaterial = new THREE.MeshStandardMaterial({
			color: 0xb45309,
			roughness: 0.42
		});

		const goldMaterial = new THREE.MeshStandardMaterial({
			color: 0xffd54f,
			roughness: 0.28,
			metalness: 0.45
		});

		const pageMaterial = new THREE.MeshStandardMaterial({
			color: 0xfffbeb,
			roughness: 0.92
		});

		const pageLineMaterial = new THREE.MeshStandardMaterial({
			color: 0xe7d8b4,
			roughness: 0.8
		});


		/* =========================
		        BOOK GROUP
		========================= */

		const book = new THREE.Group();
		scene.add(book);

		// Kích thước sách
		const bookWidth = 2.25;
		const bookHeight = 2.95;
		const bookDepth = 0.58;

		/* -------------------------
		            PAGES
		------------------------- */

		const pages = new THREE.Mesh(
			new THREE.BoxGeometry(
				bookWidth - 0.18,
				bookHeight - 0.18,
				bookDepth - 0.12
			),
			pageMaterial
		);

		pages.position.x = 0.05;
		book.add(pages);

		// Các đường trang giấy ở cạnh phải
		for (let i = 0; i < 11; i++) {
			const pageLine = new THREE.Mesh(
				new THREE.BoxGeometry(0.015, bookHeight - 0.28, 0.015),
				pageLineMaterial
			);

			pageLine.position.set(
				bookWidth / 2 - 0.04,
				0,
				-bookDepth / 2 + 0.08 + i * 0.043
			);

			book.add(pageLine);
		}


		/* -------------------------
		         BACK COVER
		------------------------- */

		const backCover = new THREE.Mesh(
			new THREE.BoxGeometry(bookWidth, bookHeight, 0.09),
			coverMaterial
		);

		backCover.position.z = -bookDepth / 2;
		backCover.castShadow = true;
		book.add(backCover);


		/* -------------------------
		            SPINE
		------------------------- */

		const spine = new THREE.Mesh(
			new THREE.BoxGeometry(0.16, bookHeight, bookDepth + 0.08),
			darkCoverMaterial
		);

		spine.position.x = -bookWidth / 2;
		spine.castShadow = true;
		book.add(spine);

		// Dải trang trí trên gáy sách
		const spineTopLine = new THREE.Mesh(
			new THREE.BoxGeometry(0.175, 0.07, bookDepth + 0.09),
			goldMaterial
		);

		spineTopLine.position.set(
			-bookWidth / 2,
			bookHeight / 2 - 0.3,
			0
		);

		book.add(spineTopLine);

		const spineBottomLine = spineTopLine.clone();

		spineBottomLine.position.y = -bookHeight / 2 + 0.3;
		book.add(spineBottomLine);


		/* -------------------------
		      FRONT COVER PIVOT
		------------------------- */

		// Pivot được đặt tại gáy sách để bìa có thể mở
		const frontCoverPivot = new THREE.Group();

		frontCoverPivot.position.set(
			-bookWidth / 2,
			0,
			bookDepth / 2
		);

		book.add(frontCoverPivot);

		const frontCover = new THREE.Mesh(
			new THREE.BoxGeometry(bookWidth, bookHeight, 0.09),
			coverMaterial
		);

		// Dịch bìa sang phải tính từ điểm gáy
		frontCover.position.x = bookWidth / 2;
		frontCover.castShadow = true;
		frontCoverPivot.add(frontCover);


		/* -------------------------
		     FRONT COVER DECORATION
		------------------------- */

		const borderOuter = new THREE.Mesh(
			new THREE.BoxGeometry(
				bookWidth - 0.35,
				bookHeight - 0.42,
				0.025
			),
			goldMaterial
		);

		borderOuter.position.set(
			bookWidth / 2,
			0,
			0.058
		);

		frontCoverPivot.add(borderOuter);

		const borderInner = new THREE.Mesh(
			new THREE.BoxGeometry(
				bookWidth - 0.52,
				bookHeight - 0.59,
				0.03
			),
			darkCoverMaterial
		);

		borderInner.position.set(
			bookWidth / 2,
			0,
			0.077
		);

		frontCoverPivot.add(borderInner);


		/* -------------------------
		         BOOK ICON
		------------------------- */

		const iconGroup = new THREE.Group();
		iconGroup.position.set(bookWidth / 2, 0.15, 0.1);
		frontCoverPivot.add(iconGroup);

		// Trang trái của icon
		const iconLeft = new THREE.Mesh(
			new THREE.BoxGeometry(0.48, 0.62, 0.035),
			goldMaterial
		);

		iconLeft.position.x = -0.25;
		iconLeft.rotation.z = -0.08;
		iconGroup.add(iconLeft);

		// Trang phải của icon
		const iconRight = new THREE.Mesh(
			new THREE.BoxGeometry(0.48, 0.62, 0.035),
			goldMaterial
		);

		iconRight.position.x = 0.25;
		iconRight.rotation.z = 0.08;
		iconGroup.add(iconRight);

		// Đường giữa icon
		const iconCenter = new THREE.Mesh(
			new THREE.BoxGeometry(0.045, 0.68, 0.045),
			darkCoverMaterial
		);

		iconCenter.position.z = 0.025;
		iconGroup.add(iconCenter);


		/* -------------------------
		       DECORATION LINES
		------------------------- */

		const topDecoration = new THREE.Mesh(
			new THREE.BoxGeometry(1.1, 0.055, 0.035),
			goldMaterial
		);

		topDecoration.position.set(
			bookWidth / 2,
			0.78,
			0.1
		);

		frontCoverPivot.add(topDecoration);

		const bottomDecoration = topDecoration.clone();
		bottomDecoration.position.y = -0.72;
		frontCoverPivot.add(bottomDecoration);


		/* =========================
		        BOOK POSITION
		========================= */

		book.rotation.x = -0.12;
		book.rotation.y = -0.35;
		book.rotation.z = 0.1;

		book.scale.setScalar(0.92);


		/* =========================
		          CONTROLS
		========================= */

		const controls = new OrbitControls(camera, renderer.domElement);

		controls.enableDamping = true;
		controls.dampingFactor = 0.06;

		// Cho phép người dùng kéo chuột để xoay
		controls.enableRotate = true;

		// Không zoom để tránh ảnh hưởng layout
		controls.enableZoom = false;
		controls.enablePan = false;

		controls.autoRotate = true;
		controls.autoRotateSpeed = 1.8;

		controls.minPolarAngle = Math.PI * 0.25;
		controls.maxPolarAngle = Math.PI * 0.75;


		/* =========================
		     HOVER OPEN/CLOSE BOOK
		========================= */

		let isHovering = false;
		let currentOpenAngle = 0;
		let targetOpenAngle = 0;

		const OPEN_ANGLE = -2.25;

		container.addEventListener('pointerenter', () => {
			isHovering = true;
			targetOpenAngle = OPEN_ANGLE;

			// Dừng tự xoay khi người dùng đưa chuột vào
			controls.autoRotate = false;
		});

		container.addEventListener('pointerleave', () => {
			isHovering = false;
			targetOpenAngle = 0;

			// Tiếp tục tự xoay khi chuột rời khỏi model
			controls.autoRotate = true;
		});


		/* =========================
		        ANIMATION LOOP
		========================= */

		const clock = new THREE.Clock();

		function animate() {
			requestAnimationFrame(animate);

			const elapsedTime = clock.getElapsedTime();

			// Hiệu ứng sách bay nhẹ
			book.position.y = Math.sin(elapsedTime * 1.25) * 0.11;

			// Chuyển động mở/đóng bìa mượt
			currentOpenAngle = THREE.MathUtils.lerp(
				currentOpenAngle,
				targetOpenAngle,
				0.075
			);

			frontCoverPivot.rotation.y = currentOpenAngle;

			// Chuyển động nhẹ khi hover
			const targetScale = isHovering ? 1 : 0.92;
			const newScale = THREE.MathUtils.lerp(
				book.scale.x,
				targetScale,
				0.06
			);

			book.scale.setScalar(newScale);

			controls.update();
			renderer.render(scene, camera);
		}

		animate();


		/* =========================
		        RESPONSIVE
		========================= */

		function resizeBookModel() {
			const width = container.clientWidth;
			const height = container.clientHeight;

			if (width === 0 || height === 0) {
				return;
			}

			camera.aspect = width / height;
			camera.updateProjectionMatrix();

			renderer.setSize(width, height);
			renderer.setPixelRatio(
				Math.min(window.devicePixelRatio, 2)
			);
		}

		window.addEventListener('resize', resizeBookModel);

		// Theo dõi khi kích thước container thay đổi
		const resizeObserver = new ResizeObserver(resizeBookModel);
		resizeObserver.observe(container);
	}
</script>


	<script
		src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>

</html>
