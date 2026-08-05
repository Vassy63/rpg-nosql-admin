document.addEventListener('DOMContentLoaded', function() {
    // Sidebar toggle
    const sidebarToggle = document.getElementById('sidebarToggle');
    const sidebar = document.getElementById('sidebar');
    const mainWrapper = document.getElementById('mainWrapper');

    if (sidebarToggle && sidebar && mainWrapper) {
        sidebarToggle.addEventListener('click', function() {
            if (window.innerWidth <= 991.98) {
                sidebar.classList.toggle('show');
            } else {
                // For desktop, toggle a collapsed state (not fully implemented in CSS yet, but good practice)
                sidebar.classList.toggle('collapsed');
                mainWrapper.classList.toggle('expanded');
            }
        });
    }

    // Auto dismiss alerts after 5 seconds
    const alerts = document.querySelectorAll('.alert:not(#mongodb-warning-banner):not(#db-warning):not(#db-warning-form)');
    alerts.forEach(function(alert) {
        setTimeout(function() {
            const bsAlert = new bootstrap.Alert(alert);
            bsAlert.close();
        }, 5000);
    });

    // Confirmation Modal setup
    const confirmModalEl = document.getElementById('confirmModal');
    if (confirmModalEl) {
        const confirmModal = new bootstrap.Modal(confirmModalEl);
        const confirmOkBtn = document.getElementById('confirmOkBtn');
        const confirmBody = document.getElementById('confirmModalBody');
        
        let pendingForm = null;

        // Find all buttons that need confirmation
        const requiresConfirm = document.querySelectorAll('.requires-confirm, #btn-ban, #btn-clear-cache');
        
        requiresConfirm.forEach(btn => {
            btn.addEventListener('click', function(e) {
                e.preventDefault();
                
                // Find the parent form
                pendingForm = this.closest('form');
                if (!pendingForm) return;

                // Set custom message based on button action if needed
                if (this.id === 'btn-ban') {
                    confirmBody.textContent = 'Bạn có chắc chắn muốn cấm tài khoản này? Hành động này sẽ khóa tài khoản ngay lập tức.';
                } else if (this.id === 'btn-clear-cache') {
                    confirmBody.textContent = 'Bạn có chắc chắn muốn xóa toàn bộ cache vật phẩm hot? Dữ liệu sẽ được tải lại từ MongoDB trong lần truy cập tiếp theo.';
                } else {
                    confirmBody.textContent = this.getAttribute('data-confirm-msg') || 'Bạn có chắc chắn muốn thực hiện hành động này?';
                }

                // Add the specific action value to a hidden input if the button had a value and name
                if (this.name && this.value) {
                    let hiddenInput = pendingForm.querySelector(`input[name="${this.name}"][type="hidden"]`);
                    if (!hiddenInput) {
                        hiddenInput = document.createElement('input');
                        hiddenInput.type = 'hidden';
                        hiddenInput.name = this.name;
                        pendingForm.appendChild(hiddenInput);
                    }
                    hiddenInput.value = this.value;
                }

                confirmModal.show();
            });
        });

        confirmOkBtn.addEventListener('click', function() {
            if (pendingForm) {
                pendingForm.submit();
            }
            confirmModal.hide();
        });
    }
});
