document.addEventListener('DOMContentLoaded', () => {
    // Chỉ chạy script này trên trang Dashboard
    if (!document.getElementById('card-total-accounts')) {
        return;
    }
    
    // Khởi tạo biến lưu instance của Chart.js để destroy khi reload
    window.dashboardCharts = {
        accountStatus: null,
        itemRarity: null,
        transactionType: null,
        hotItems: null
    };

    // Gọi lần đầu
    fetchDashboardData();
});

function fetchDashboardData() {
    const refreshBtn = document.getElementById('btn-refresh-dashboard');
    if(refreshBtn) {
        refreshBtn.disabled = true;
        refreshBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Đang tải...';
    }

    fetch('/dashboard/data')
        .then(response => {
            if (!response.ok) throw new Error('Network response was not ok');
            return response.json();
        })
        .then(data => {
            updateStatsAndStatuses(data);
            renderCharts(data);
        })
        .catch(error => {
            console.error('Error fetching dashboard data:', error);
            showAllEmptyStates("Không thể tải dữ liệu");
            // Clear stats
            const statIds = ['val-tong-so-tai-khoan', 'val-tai-khoan-active', 'val-tai-khoan-inactive', 'val-tai-khoan-banned',
                             'val-tong-so-nhan-vat', 'val-tong-so-class', 'val-tong-so-vat-pham', 'val-tong-so-giao-dich'];
            statIds.forEach(id => {
                const el = document.getElementById(id);
                if(el) el.innerText = "-";
            });
        })
        .finally(() => {
            if(refreshBtn) {
                refreshBtn.disabled = false;
                refreshBtn.innerHTML = '<i class="bi bi-arrow-clockwise"></i> Làm mới số liệu';
            }
        });
}

function updateStatsAndStatuses(data) {
    if (data.stats) {
        setText('val-tong-so-tai-khoan', data.stats.tongSoTaiKhoan);
        setText('val-tai-khoan-active', data.stats.taiKhoanActive);
        setText('val-tai-khoan-inactive', data.stats.taiKhoanInactive);
        setText('val-tai-khoan-banned', data.stats.taiKhoanBanned);
        setText('val-tong-so-nhan-vat', data.stats.tongSoNhanVat);
        setText('val-tong-so-class', data.stats.tongSoClass);
        setText('val-tong-so-vat-pham', data.stats.tongSoVatPham);
        setText('val-tong-so-giao-dich', data.stats.tongSoGiaoDich);
    }
    
    updateBadge('badge-mongoStatus', data.mongoStatus);
    updateBadge('badge-redisStatus', data.redisStatus);
    updateBadge('badge-cassandraStatus', data.cassandraStatus);
    updateBadge('badge-neo4jStatus', data.neo4jStatus);
}

function setText(id, text) {
    const el = document.getElementById(id);
    if (el) el.innerText = text;
}

function updateBadge(id, status) {
    const el = document.getElementById(id);
    if (el) {
        el.innerText = status;
        if (status === 'Connected') {
            el.className = 'db-status-badge badge-connected';
        } else {
            el.className = 'db-status-badge badge-disconnected';
        }
    }
}

function showEmptyState(chartId, message) {
    const canvas = document.getElementById('canvas-' + chartId);
    const emptyState = document.getElementById('empty-' + chartId);
    const textState = document.getElementById('text-' + chartId);
    
    if(canvas) canvas.classList.add('d-none');
    if(emptyState) emptyState.classList.remove('d-none');
    if(textState && message) textState.innerText = message;
}

function hideEmptyState(chartId) {
    const canvas = document.getElementById('canvas-' + chartId);
    const emptyState = document.getElementById('empty-' + chartId);
    
    if(emptyState) emptyState.classList.add('d-none');
    if(canvas) canvas.classList.remove('d-none');
}

function showAllEmptyStates(message) {
    showEmptyState('account-status', message);
    showEmptyState('item-rarity', message);
    showEmptyState('transaction-type', message);
    showEmptyState('hot-items', message);
}

function renderCharts(data) {
    // 1. Phân bố trạng thái tài khoản
    if (!data.accountsImplemented || !data.accountStatusChart || !data.accountStatusChart.data || data.accountStatusChart.data.length === 0) {
        showEmptyState('account-status', 'Chưa triển khai dữ liệu tài khoản');
    } else {
        hideEmptyState('account-status');
        if (window.dashboardCharts.accountStatus) window.dashboardCharts.accountStatus.destroy();
        const ctxAccount = document.getElementById('canvas-account-status').getContext('2d');
        window.dashboardCharts.accountStatus = new Chart(ctxAccount, {
            type: 'pie',
            data: {
                labels: data.accountStatusChart.labels,
                datasets: [{
                    data: data.accountStatusChart.data,
                    backgroundColor: ['#22c55e', '#eab308', '#ef4444', '#94a3b8'],
                    borderWidth: 0
                }]
            },
            options: getPieOptions()
        });
    }

    // 2. Phân bố vật phẩm theo độ hiếm
    if (!data.itemRarityChart || !data.itemRarityChart.data || data.itemRarityChart.data.length === 0) {
        showEmptyState('item-rarity', 'Chưa có dữ liệu để tạo biểu đồ');
    } else {
        hideEmptyState('item-rarity');
        if (window.dashboardCharts.itemRarity) window.dashboardCharts.itemRarity.destroy();
        const ctxRarity = document.getElementById('canvas-item-rarity').getContext('2d');
        window.dashboardCharts.itemRarity = new Chart(ctxRarity, {
            type: 'bar',
            data: {
                labels: data.itemRarityChart.labels,
                datasets: [{
                    label: 'Số lượng vật phẩm',
                    data: data.itemRarityChart.data,
                    backgroundColor: '#8b5cf6',
                    borderRadius: 4
                }]
            },
            options: getBarOptions()
        });
    }

    // 3. Giao dịch theo loại
    if (!data.transactionTypeChart || !data.transactionTypeChart.data || data.transactionTypeChart.data.length === 0) {
        showEmptyState('transaction-type', 'Chưa có dữ liệu để tạo biểu đồ');
    } else {
        hideEmptyState('transaction-type');
        if (window.dashboardCharts.transactionType) window.dashboardCharts.transactionType.destroy();
        const ctxTxType = document.getElementById('canvas-transaction-type').getContext('2d');
        window.dashboardCharts.transactionType = new Chart(ctxTxType, {
            type: 'bar',
            data: {
                labels: data.transactionTypeChart.labels,
                datasets: [{
                    label: 'Số lượng giao dịch',
                    data: data.transactionTypeChart.data,
                    backgroundColor: '#3b82f6',
                    borderRadius: 4
                }]
            },
            options: getBarOptions()
        });
    }

    // 4. Vật phẩm phổ biến trong giao dịch
    if (!data.topItems || data.topItems.length === 0) {
        showEmptyState('hot-items', 'Chưa có dữ liệu để tạo biểu đồ');
    } else {
        hideEmptyState('hot-items');
        if (window.dashboardCharts.hotItems) window.dashboardCharts.hotItems.destroy();
        const ctxHotItems = document.getElementById('canvas-hot-items').getContext('2d');
        
        const labels = data.topItems.map(item => item.tenVatPham);
        const counts = data.topItems.map(item => item.soLanXuatHien);
        
        window.dashboardCharts.hotItems = new Chart(ctxHotItems, {
            type: 'bar',
            data: {
                labels: labels,
                datasets: [{
                    label: 'Số lần giao dịch',
                    data: counts,
                    backgroundColor: '#f59e0b',
                    borderRadius: 4
                }]
            },
            options: {
                ...getBarOptions(),
                indexAxis: 'y'
            }
        });
    }
}

// Chart.js default options for dark theme
Chart.defaults.color = '#cbd5e1';
Chart.defaults.font.family = "'Inter', sans-serif";

function getBarOptions() {
    return {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
            legend: { display: false },
            tooltip: {
                backgroundColor: 'rgba(15, 23, 42, 0.9)',
                titleColor: '#f1f5f9',
                bodyColor: '#cbd5e1',
                padding: 12,
                cornerRadius: 8,
                displayColors: false
            }
        },
        scales: {
            y: {
                beginAtZero: true,
                grid: { color: 'rgba(51, 65, 85, 0.3)' },
                ticks: { precision: 0 }
            },
            x: {
                grid: { display: false }
            }
        }
    };
}

function getPieOptions() {
    return {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
            legend: {
                position: 'right',
                labels: { color: '#cbd5e1', padding: 20 }
            },
            tooltip: {
                backgroundColor: 'rgba(15, 23, 42, 0.9)',
                titleColor: '#f1f5f9',
                bodyColor: '#cbd5e1',
                padding: 12,
                cornerRadius: 8
            }
        }
    };
}
