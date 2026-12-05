<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>

<!DOCTYPE html>
<html lang="vi">

<head>

<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Đơn hàng của tôi</title>

<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
<link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">

<style>
* { font-family: 'Poppins', sans-serif; }
body { background: #f5f7fb; }
.navbar { background: #0f766e; }
.navbar-brand { color: white !important; font-weight: bold; font-size: 28px; }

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

.order-box {
	background: white;
	border-radius: 20px;
	padding: 30px;
	margin-top: 40px;
	box-shadow: 0 5px 15px rgba(0,0,0,.06);
}

.order-card {
	border: 1px solid #eee;
	border-radius: 14px;
	padding: 18px 20px;
	margin-bottom: 16px;
	transition: box-shadow .2s;
}

.order-card:hover {
	box-shadow: 0 4px 14px rgba(0,0,0,.08);
}

.order-ma {
	font-weight: 700;
	font-size: 16px;
	color: #134e4a;
}

.order-tien {
	color: #e53935;
	font-weight: bold;
	font-size: 17px;
}

.badge-trangthai {
	font-size: 13px;
}
</style>

</head>

<body>

	<nav class="navbar navbar-expand-lg">
		<div class="container d-flex justify-content-between align-items-center">
			<a class="navbar-brand" href="${pageContext.request.contextPath}/home">
				<i class="bi bi-book-half"></i> LibraryX
			</a>
			<a href="${pageContext.request.contextPath}/" class="btn btn-sm btn-home">
				<i class="bi bi-house-door"></i> Trang chủ
			</a>
		</div>
	</nav>

	<div class="container">

		<div class="order-box">

			<h3><i class="bi bi-receipt"></i> Đơn hàng của tôi</h3>
			<hr>

			<c:choose>

				<c:when test="${empty danhSachHoaDon}">

					<div class="text-center py-5">
						<i class="bi bi-inbox" style="font-size:60px;color:#ccc;"></i>
						<p class="mt-3 text-muted">Bạn chưa có đơn hàng nào.</p>
						<a href="${pageContext.request.contextPath}/home" class="btn btn-success mt-2">
							<i class="bi bi-arrow-left"></i> Tiếp tục xem sách
						</a>
					</div>

				</c:when>

				<c:otherwise>

					<c:forEach items="${danhSachHoaDon}" var="hd">

						<div class="order-card">

							<div class="d-flex justify-content-between align-items-start flex-wrap">

								<div>
									<div class="order-ma">Mã hóa đơn: ${hd.maHoaDon}</div>
									<div class="text-muted" style="font-size:14px;">
										Ngày đặt: ${hd.ngayLapFormatted}
									</div>
									<div class="text-muted" style="font-size:14px;">
										Phương thức: ${empty hd.phuongThucThanhToan ? '-' : hd.phuongThucThanhToan}
									</div>
								</div>

								<div class="text-end">

									<c:choose>
										<c:when test="${hd.trangThai == 'Đã giao' || hd.trangThai == 'Đã xác nhận'}">
											<span class="badge bg-success badge-trangthai mb-2">${hd.trangThai}</span>
										</c:when>
										<c:when test="${hd.trangThai == 'Đang giao'}">
											<span class="badge bg-info text-dark badge-trangthai mb-2">${hd.trangThai}</span>
										</c:when>
										<c:when test="${hd.trangThai == 'Đã duyệt'}">
											<span class="badge bg-primary badge-trangthai mb-2">${hd.trangThai}</span>
										</c:when>
										<c:when test="${hd.trangThai == 'Đã hủy'}">
											<span class="badge bg-danger badge-trangthai mb-2">${hd.trangThai}</span>
										</c:when>
										<c:when test="${hd.trangThai == 'Chờ duyệt hủy'}">
											<span class="badge bg-danger badge-trangthai mb-2">${hd.trangThai}</span>
										</c:when>
										<c:when test="${hd.trangThai == 'Chờ xác nhận'}">
											<span class="badge bg-warning text-dark badge-trangthai mb-2">${hd.trangThai}</span>
										</c:when>
										<c:otherwise>
											<span class="badge bg-secondary badge-trangthai mb-2">${empty hd.trangThai ? '-' : hd.trangThai}</span>
										</c:otherwise>
									</c:choose>

									<div class="order-tien">
										<fmt:formatNumber value="${hd.tongTien}" type="number" /> VNĐ
									</div>

								</div>

							</div>

							<a href="${pageContext.request.contextPath}/hoadon/detail?maHoaDon=${hd.maHoaDon}" class="btn btn-outline-secondary btn-sm mt-2">
								<i class="bi bi-eye"></i> Xem chi tiết
							</a>

							<c:if test="${hd.trangThai == 'Chờ xác nhận' || hd.trangThai == 'Đã duyệt'}">
								<a href="${pageContext.request.contextPath}/hoadon/detail?maHoaDon=${hd.maHoaDon}#huyDonBox" class="btn btn-outline-danger btn-sm mt-2">
									<i class="bi bi-x-circle"></i> Hủy đơn
								</a>
							</c:if>

						</div>

					</c:forEach>

				</c:otherwise>

			</c:choose>

		</div>

	</div>

	<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>

</html>