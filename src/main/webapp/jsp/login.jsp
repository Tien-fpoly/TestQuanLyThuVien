<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<!DOCTYPE html>
<html lang="vi">
<script src="https://accounts.google.com/gsi/client" async defer></script>
<head>

<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<meta name="viewport" content="width=device-width, initial-scale=1">

<title>Đăng nhập</title>

<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link
	href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap"
	rel="stylesheet">

<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
	rel="stylesheet">
<link
	href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"
	rel="stylesheet">

<style>
* {
	font-family: 'Poppins', sans-serif;
}

body {
	min-height: 100vh;
	display: flex;
	align-items: center;
	justify-content: center;
	background: linear-gradient(135deg, #0f766e 0%, #134e4a 100%);
}

.login-card {
	background: white;
	border-radius: 20px;
	padding: 40px;
	width: 100%;
	max-width: 420px;
	box-shadow: 0 15px 35px rgba(0, 0, 0, .2);
}

.login-logo {
	text-align: center;
	margin-bottom: 25px;
}

.login-logo i {
	font-size: 46px;
	color: #0f766e;
}

.login-logo h3 {
	font-weight: 700;
	margin-top: 8px;
	color: #134e4a;
}

.login-logo p {
	color: #6c757d;
	font-size: 14px;
}

.form-label {
	font-weight: 500;
}

.input-group-text {
	background: #f5f7fb;
	border-right: none;
}

.form-control {
	border-left: none;
}

.input-group:focus-within {
	box-shadow: 0 0 0 .2rem rgba(15, 118, 110, .15);
	border-radius: .375rem;
}

.btn-login {
	background: #0f766e;
	border: none;
	border-radius: 30px;
	padding: 12px;
	font-weight: 600;
	color: white;
}

.btn-login:hover {
	background: #0c5a54;
	color: white;
}

.back-home {
	display: block;
	text-align: center;
	margin-top: 20px;
	color: #6c757d;
	text-decoration: none;
	font-size: 14px;
}

.back-home:hover {
	color: #0f766e;
}
</style>

</head>

<body>

	<div class="login-card">

		<div class="login-logo">
			<i class="bi bi-book-half"></i>
			<h3>LibraryX</h3>
			<p>Đăng nhập để tiếp tục</p>
		</div>

		<c:if test="${not empty error}">
			<div class="alert alert-danger py-2">${error}</div>
		</c:if>

		<form action="${pageContext.request.contextPath}/login" method="post">

			<div class="mb-3">
				<label class="form-label">Tài khoản</label>
				<div class="input-group">
					<span class="input-group-text"><i class="bi bi-person"></i></span>
					<input type="text" name="username" class="form-control"
						placeholder="Nhập tên đăng nhập" required autofocus>
				</div>
			</div>

			<div class="mb-4">
				<label class="form-label">Mật khẩu</label>
				<div class="input-group">
					<span class="input-group-text"><i class="bi bi-lock"></i></span> <input
						type="password" name="password" class="form-control"
						placeholder="Nhập mật khẩu" required>
				</div>
			</div>

			<button type="submit" class="btn btn-login w-100">
				<i class="bi bi-box-arrow-in-right"></i> Đăng nhập
			</button>

		</form>

		<div class="text-center my-3 text-muted" style="font-size: 13px;">hoặc</div>

		<div id="g_id_onload"
			data-client_id="551895422435-um6e31r45eqtknodof3qbra4ikb9so80.apps.googleusercontent.com"
			data-login_uri="${pageContext.request.contextPath}/login-google"
			data-auto_prompt="false"></div>
		<div class="g_id_signin d-flex justify-content-center"
			data-type="standard" data-size="large" data-theme="outline"
			data-text="signin_with" data-shape="rectangular"
			data-logo_alignment="left"></div>

		<a href="${pageContext.request.contextPath}/home" class="back-home">
			<i class="bi bi-arrow-left"></i> Quay về trang chủ
		</a>

	</div>

	<script
		src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>

</html>