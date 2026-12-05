<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>

<!DOCTYPE html>
<html lang="vi">

<head>

<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Quét mã QR để thanh toán</title>

<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">

<style>
body {
	background: linear-gradient(180deg, #f0fdf9 0%, #eef2f7 100%);
	min-height: 100vh;
	display: flex;
	align-items: center;
}

.qr-box {
	background: white;
	border-radius: 20px;
	padding: 32px;
	max-width: 460px;
	margin: 0 auto;
	text-align: center;
	box-shadow: 0 8px 24px rgba(15, 118, 110, .12);
}

.qr-box img.qr {
	width: 260px;
	height: 260px;
	object-fit: contain;
	border: 1px solid #eee;
	border-radius: 12px;
	padding: 8px;
}

.info-row {
	display: flex;
	justify-content: space-between;
	padding: 8px 0;
	border-bottom: 1px dashed #e5e7eb;
	font-size: 14px;
}

.info-row:last-child { border-bottom: none; }

.waiting-badge {
	display: inline-flex;
	align-items: center;
	gap: 8px;
	background: #fef3c7;
	color: #92400e;
	padding: 8px 16px;
	border-radius: 20px;
	font-weight: 500;
	margin-top: 16px;
}

.spinner-border-sm2 {
	width: 1rem;
	height: 1rem;
}
</style>

</head>

<body>

	<div class="container">

		<div class="qr-box">

			<h4><i class="bi bi-qr-code"></i> Quét mã để thanh toán</h4>
			<p class="text-muted" style="font-size: 14px;">Mở app ngân hàng bất kỳ, quét mã QR bên dưới</p>

			<img src="${qrUrl}" class="qr" alt="QR chuyển khoản">

			<div class="mt-3">
				<div class="info-row">
					<span>Số tiền</span>
					<strong class="text-danger"><fmt:formatNumber value="${don.soTien}" type="number" /> VNĐ</strong>
				</div>
				<div class="info-row">
					<span>Nội dung chuyển khoản</span>
					<strong>${noiDungCK}</strong>
				</div>
			</div>

			<div class="alert alert-warning mt-3" style="font-size: 13px; text-align: left;">
				<i class="bi bi-exclamation-triangle"></i>
				Vui lòng giữ đúng nội dung chuyển khoản như trên (đã tự điền sẵn khi quét QR) để hệ thống
				nhận diện đúng đơn hàng. Chuyển sai nội dung hoặc sai số tiền sẽ cần đối soát thủ công.
			</div>

			<div id="waitingBox" class="waiting-badge">
				<span class="spinner-border spinner-border-sm2" role="status"></span>
				Đang chờ thanh toán...
			</div>

			<div id="successBox" class="alert alert-success mt-3" style="display:none;">
				<i class="bi bi-check-circle-fill"></i> Thanh toán thành công! Đang chuyển hướng...
			</div>

			<div id="failBox" class="alert alert-danger mt-3" style="display:none;">
				<i class="bi bi-x-circle-fill"></i> Thanh toán thất bại, vui lòng thử lại.
			</div>

			<br>
			<a href="${pageContext.request.contextPath}/cart/view" class="btn btn-outline-secondary btn-sm mt-2">
				<i class="bi bi-arrow-left"></i> Hủy, quay lại giỏ hàng
			</a>

		</div>

	</div>

	<script>
		var maGiaoDich = "${don.maGiaoDich}";
		var contextPath = "${pageContext.request.contextPath}";
		var daXongChuaThanhCong = false;

		function kiemTra() {

			if (daXongChuaThanhCong) return;

			fetch(contextPath + "/sepay/status?ma=" + maGiaoDich)
				.then(function (res) { return res.json(); })
				.then(function (data) {

					if (data.trangThai === "Thanh cong") {

						daXongChuaThanhCong = true;
						document.getElementById('waitingBox').style.display = 'none';
						document.getElementById('successBox').style.display = 'block';

						setTimeout(function () {
							window.location.href = contextPath + "/hoadon/detail?maHoaDon=" + data.maHoaDon;
						}, 1500);

					} else if (data.trangThai === "That bai") {

						daXongChuaThanhCong = true;
						document.getElementById('waitingBox').style.display = 'none';
						document.getElementById('failBox').style.display = 'block';
					}

				})
				.catch(function (err) { console.error(err); });
		}

		// Hỏi lại mỗi 3 giây
		var polling = setInterval(function () {
			if (daXongChuaThanhCong) {
				clearInterval(polling);
				return;
			}
			kiemTra();
		}, 3000);

		kiemTra();
	</script>

</body>

</html>
