<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/logo/favicon.svg">
<title>Thống kê</title>
<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
	rel="stylesheet">
<link
	href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css"
	rel="stylesheet">
<script
	src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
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

.stat-card {
	border-radius: 16px;
	padding: 20px;
	color: #fff;
	height: 100%;
}

.stat-card .stat-label {
	font-size: 14px;
	opacity: .9;
}

.stat-card .stat-value {
	font-size: 26px;
	font-weight: 800;
	margin-top: 6px;
}

.bg-teal {
	background: linear-gradient(135deg, #0f766e, #0d9488);
}

.bg-blue {
	background: linear-gradient(135deg, #2563eb, #1d4ed8);
}

.bg-rose {
	background: linear-gradient(135deg, #e11d48, #be123c);
}

.bg-amber {
	background: linear-gradient(135deg, #d97706, #b45309);
}

.bg-purple {
	background: linear-gradient(135deg, #7c3aed, #6d28d9);
}
</style>
</head>
<body>

	<div class="container py-4">

		<div class="card shadow">

			<div
				class="card-header d-flex justify-content-between align-items-center flex-wrap gap-2">
				<h3 class="mb-0">
					<i class="bi bi-bar-chart-line"></i> Thống kê hoạt động thư viện
				</h3>
				<a href="${pageContext.request.contextPath}/"
					class="btn btn-sm btn-home"><i class="bi bi-house-door"></i>
					Trang chủ</a>
			</div>

			<div class="card-body">

				<form action="${pageContext.request.contextPath}/thongke"
					method="get" class="row g-2 mb-4 align-items-end">

					<div class="col-auto">
						<label class="form-label mb-0">Tháng</label> <select
							class="form-select" name="thang">
							<c:forEach begin="1" end="12" var="m">
								<option value="${m}" ${thangChon == m ? 'selected' : ''}>Tháng
									${m}</option>
							</c:forEach>
						</select>
					</div>

					<div class="col-auto">
						<label class="form-label mb-0">Năm</label> <input type="number"
							class="form-control" name="nam" value="${namChon}"
							style="width: 110px">
					</div>

					<div class="col-auto">
						<button class="btn btn-primary">
							<i class="bi bi-funnel"></i> Xem thống kê
						</button>
					</div>

				</form>

				<h5 class="mb-3">Tháng ${thangChon}/${namChon}</h5>

				<div class="row g-3 mb-4">

					<div class="col-md-6">
						<div class="stat-card bg-teal">
							<div class="stat-label">
								<i class="bi bi-cash-coin"></i> Doanh thu tổng (hóa đơn đã xác
								nhận)
							</div>
							<div class="stat-value">
								<fmt:formatNumber value="${doanhThu}" type="number" />
								VNĐ
							</div>
						</div>
					</div>

					<div class="col-md-6">
						<div class="stat-card bg-purple">
							<div class="stat-label">
								<i class="bi bi-person-check"></i> Độc giả hoạt động nhiều nhất
								trong tháng
							</div>
							<c:choose>
								<c:when test="${not empty docGiaHoatDongNhat}">
									<div class="stat-value" style="font-size: 20px">${docGiaHoatDongNhat.tenDG}</div>
									<div class="stat-label">Mượn:
										${docGiaHoatDongNhat.soLanMuon} phiếu — Mua:
										${docGiaHoatDongNhat.soLanMua} hóa đơn (tổng
										${docGiaHoatDongNhat.tongHoatDong} lượt)</div>
								</c:when>
								<c:otherwise>
									<div class="stat-value" style="font-size: 18px">Chưa có
										hoạt động nào</div>
								</c:otherwise>
							</c:choose>
						</div>
					</div>

				</div>

				<div class="row g-3 mb-4">

					<div class="col-6 col-md-3">
						<div class="stat-card bg-blue">
							<div class="stat-label">Sách mới thêm</div>
							<div class="stat-value">${soSachThem}</div>
						</div>
					</div>

					<div class="col-6 col-md-3">
						<div class="stat-card bg-blue">
							<div class="stat-label">Sách đã mượn</div>
							<div class="stat-value">${soSachDaMuon}</div>
						</div>
					</div>

					<div class="col-6 col-md-3">
						<div class="stat-card bg-blue">
							<div class="stat-label">Sách đã bán</div>
							<div class="stat-value">${soSachDaBan}</div>
						</div>
					</div>

					<div class="col-6 col-md-3">
						<div class="stat-card bg-rose">
							<div class="stat-label">Sách hỏng / mất</div>
							<div class="stat-value">${soSachHong}/ ${soSachMat}</div>
						</div>
					</div>

				</div>

				<h5 class="mb-3">Biểu đồ tổng quan (tháng
					${thangChon}/${namChon})</h5>

				<div style="max-width: 900px">
					<canvas id="chartThongKe" height="110"></canvas>
				</div>

			</div>
		</div>
	</div>

	<script>
const ctx = document.getElementById('chartThongKe').getContext('2d');

new Chart(ctx, {
    type: 'bar',
    data: {
        labels: ['Sách mới thêm', 'Sách đã mượn', 'Sách đã bán', 'Sách hỏng', 'Sách mất'],
        datasets: [{
            label: 'Số lượng (cuốn)',
            data: [${soSachThem}, ${soSachDaMuon}, ${soSachDaBan}, ${soSachHong}, ${soSachMat}],
            backgroundColor: ['#2563eb', '#0d9488', '#7c3aed', '#f59e0b', '#e11d48'],
            borderRadius: 8
        }]
    },
    options: {
        responsive: true,
        plugins: {
            legend: { display: false },
            title: { display: false }
        },
        scales: {
            y: {
                beginAtZero: true,
                ticks: { precision: 0 }
            }
        }
    }
});
</script>

</body>
</html>