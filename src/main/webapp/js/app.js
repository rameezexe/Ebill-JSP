/**
 * E-Bill Management System - Frontend Application Logic
 * Handles all UI interactions, API calls, and form validations.
 */

// ===== SECTION NAVIGATION =====
function showSection(sectionId) {
    // Hide all sections
    document.querySelectorAll('.section').forEach(s => s.classList.remove('active'));
    // Show target section
    const target = document.getElementById('section-' + sectionId);
    if (target) target.classList.add('active');
    // Update nav
    document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));
    const navItem = document.querySelector(`.nav-item[data-section="${sectionId}"]`);
    if (navItem) navItem.classList.add('active');
    // Close mobile sidebar
    if (window.innerWidth <= 768) toggleSidebar(false);
    // Refresh dashboard data
    if (sectionId === 'dashboard') loadDashboard();
}

function toggleSidebar(forceState) {
    const sidebar = document.getElementById('sidebar');
    const overlay = document.getElementById('overlay');
    const isOpen = typeof forceState === 'boolean' ? !forceState : sidebar.classList.contains('open');
    if (isOpen) {
        sidebar.classList.remove('open');
        overlay.classList.remove('active');
    } else {
        sidebar.classList.add('open');
        overlay.classList.add('active');
    }
}

// ===== TOAST NOTIFICATIONS =====
function showToast(message, type = 'info') {
    const container = document.getElementById('toastContainer');
    const icons = { success: '✅', error: '❌', info: 'ℹ️' };
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.innerHTML = `
        <span class="toast-icon">${icons[type] || icons.info}</span>
        <span class="toast-message">${message}</span>
        <button class="toast-close" onclick="this.parentElement.remove()">✕</button>
    `;
    container.appendChild(toast);
    setTimeout(() => { if (toast.parentElement) toast.remove(); }, 5000);
}

// ===== DASHBOARD =====
async function loadDashboard() {
    try {
        const [customers, bills, complaints] = await Promise.all([
            fetch('api/customer/all').then(r => r.json()).catch(() => []),
            fetch('api/bill/all').then(r => r.json()).catch(() => []),
            fetch('api/complaint/all').then(r => r.json()).catch(() => [])
        ]);

        const custArr = Array.isArray(customers) ? customers : [];
        const billArr = Array.isArray(bills) ? bills : [];
        const compArr = Array.isArray(complaints) ? complaints : [];

        document.getElementById('statCustomers').textContent = custArr.length;
        document.getElementById('statBills').textContent = billArr.length;
        document.getElementById('statUnpaid').textContent = billArr.filter(b => b.status === 'UNPAID').length;
        document.getElementById('statComplaints').textContent = compArr.length;

        // Recent customers table
        const container = document.getElementById('dashboardCustomersTable');
        if (custArr.length === 0) {
            container.innerHTML = '<div class="empty-state"><div class="empty-icon">👥</div><h3>No Customers Yet</h3><p>Register your first customer to get started.</p></div>';
        } else {
            container.innerHTML = `<table><thead><tr>
                <th>Consumer ID</th><th>Name</th><th>Email</th><th>Mobile</th><th>User ID</th>
            </tr></thead><tbody>${custArr.map(c => `<tr>
                <td>${c.consumerId}</td><td>${c.title} ${c.customerName}</td>
                <td>${c.email}</td><td>${c.mobileNumber}</td><td>${c.userId}</td>
            </tr>`).join('')}</tbody></table>`;
        }
    } catch (e) {
        console.error('Dashboard load error:', e);
    }
}

// ===== US001: REGISTER CUSTOMER =====
async function registerCustomer(event) {
    event.preventDefault();
    const consumerId = document.getElementById('reg-consumerId').value.trim();
    const billNumber = document.getElementById('reg-billNumber').value.trim();
    const title = document.getElementById('reg-title').value;
    const customerName = document.getElementById('reg-customerName').value.trim();
    const email = document.getElementById('reg-email').value.trim();
    const mobile = document.getElementById('reg-mobile').value.trim();
    const userId = document.getElementById('reg-userId').value.trim();
    const password = document.getElementById('reg-password').value;
    const confirmPassword = document.getElementById('reg-confirmPassword').value;

    // Validations
    if (!/^\d{13}$/.test(consumerId)) { showToast('Consumer ID must be exactly 13 digits', 'error'); return; }
    if (!/^\d{5}$/.test(billNumber)) { showToast('Bill Number must be exactly 5 digits', 'error'); return; }
    if (!title) { showToast('Please select a title', 'error'); return; }
    if (customerName.length > 50) { showToast('Customer Name max 50 characters', 'error'); return; }
    if (!/^\d{10}$/.test(mobile)) { showToast('Mobile number must be 10 digits', 'error'); return; }
    if (userId.length < 5 || userId.length > 20) { showToast('User ID must be 5-20 characters', 'error'); return; }
    if (password.length > 30) { showToast('Password max 30 characters', 'error'); return; }
    if (password !== confirmPassword) { showToast('Passwords do not match!', 'error'); return; }

    const params = new URLSearchParams({
        consumerId, billNumber, title, customerName, email,
        mobileNumber: mobile, userId, password
    });

    try {
        const res = await fetch('api/customer/register', { method: 'POST', headers: { 'Content-Type': 'application/x-www-form-urlencoded' }, body: params });
        const data = await res.json();
        if (data.success) {
            showToast('Customer Registration is successful', 'success');
            document.getElementById('customerForm').reset();
        } else {
            showToast(data.error || data.message || 'Registration failed', 'error');
        }
    } catch (e) {
        showToast('Error connecting to server', 'error');
    }
}

// ===== US004: SEARCH CUSTOMER BY ID =====
async function searchCustomerById() {
    const consumerId = document.getElementById('search-consumerId').value.trim();
    if (!consumerId) { showToast('Please enter a Consumer ID', 'error'); return; }

    const container = document.getElementById('searchResult');
    container.innerHTML = '<div class="spinner"></div>';

    try {
        const res = await fetch(`api/customer/search?consumerId=${encodeURIComponent(consumerId)}`);
        const data = await res.json();

        if (res.ok) {
            container.innerHTML = `
            <div class="customer-card">
                <div class="card-header">
                    <div class="avatar">${data.customerName.charAt(0).toUpperCase()}</div>
                    <div>
                        <h3>${data.title} ${data.customerName}</h3>
                        <p>Consumer ID: ${data.consumerId}</p>
                    </div>
                </div>
                <div class="detail-grid">
                    <div class="detail-item"><label>Consumer ID</label><span>${data.consumerId}</span></div>
                    <div class="detail-item"><label>Bill Number</label><span>${data.billNumber}</span></div>
                    <div class="detail-item"><label>Email</label><span>${data.email}</span></div>
                    <div class="detail-item"><label>Mobile</label><span>${data.mobileNumber}</span></div>
                    <div class="detail-item"><label>User ID</label><span>${data.userId}</span></div>
                    <div class="detail-item"><label>Title</label><span>${data.title}</span></div>
                </div>
            </div>`;
        } else {
            container.innerHTML = `<div class="empty-state"><div class="empty-icon">🔍</div><h3>No Such Customer Exist with the Given Customer Id.</h3><p>Consumer ID: ${consumerId}</p></div>`;
        }
    } catch (e) {
        container.innerHTML = '';
        showToast('Error connecting to server', 'error');
    }
}

// ===== US005: SEARCH BY EMAIL DOMAIN =====
async function searchByEmailDomain() {
    const domain = document.getElementById('search-emailDomain').value.trim();
    if (!domain) { showToast('Please enter an email domain', 'error'); return; }

    const container = document.getElementById('emailSearchResult');
    container.innerHTML = '<div class="spinner"></div>';

    try {
        const res = await fetch(`api/customer/searchByEmail?domain=${encodeURIComponent(domain)}`);
        const data = await res.json();

        if (res.ok && Array.isArray(data) && data.length > 0) {
            container.innerHTML = `
            <div class="table-container" style="margin-top:16px;">
                <table><thead><tr>
                    <th>Customer ID</th><th>Customer Name</th><th>Customer Email</th>
                </tr></thead><tbody>${data.map(c => `<tr>
                    <td>${c.consumerId}</td><td>${c.customerName}</td><td>${c.email}</td>
                </tr>`).join('')}</tbody></table>
            </div>`;
            showToast(`Found ${data.length} customer(s) with @${domain}`, 'success');
        } else {
            container.innerHTML = `<div class="empty-state" style="padding:40px 0;"><div class="empty-icon">📧</div><h3>No such customer is registered with ${domain}</h3></div>`;
        }
    } catch (e) {
        container.innerHTML = '';
        showToast('Error connecting to server', 'error');
    }
}

// ===== US002: VIEW BILLS =====
async function viewBills() {
    const consumerId = document.getElementById('bill-consumerId').value.trim();
    if (!consumerId) { showToast('Please enter a Consumer ID', 'error'); return; }

    const container = document.getElementById('billsResult');
    container.innerHTML = '<div class="spinner"></div>';

    try {
        const res = await fetch(`api/bill?consumerId=${encodeURIComponent(consumerId)}`);
        const data = await res.json();

        if (res.ok && Array.isArray(data) && data.length > 0) {
            renderBillsTable(container, data);
        } else {
            container.innerHTML = `<div class="empty-state" style="padding:40px 0;"><div class="empty-icon">💳</div><h3>No bills found</h3><p>Consumer ID: ${consumerId}</p></div>`;
        }
    } catch (e) {
        container.innerHTML = '';
        showToast('Error connecting to server', 'error');
    }
}

async function viewAllBills() {
    const container = document.getElementById('billsResult');
    container.innerHTML = '<div class="spinner"></div>';

    try {
        const res = await fetch('api/bill/all');
        const data = await res.json();
        if (Array.isArray(data) && data.length > 0) {
            renderBillsTable(container, data);
        } else {
            container.innerHTML = '<div class="empty-state" style="padding:40px 0;"><div class="empty-icon">💳</div><h3>No bills found</h3></div>';
        }
    } catch (e) {
        container.innerHTML = '';
        showToast('Error connecting to server', 'error');
    }
}

function renderBillsTable(container, bills) {
    const totalDue = bills.reduce((s, b) => s + (b.status === 'UNPAID' ? b.payableAmount : 0), 0);
    container.innerHTML = `
    <div style="margin:16px 0 12px;font-size:14px;color:var(--text-muted);">
        Showing <strong style="color:var(--text-primary)">${bills.length}</strong> bill(s)
        ${totalDue > 0 ? ` | Total Due: <strong style="color:var(--accent-rose)">₹${totalDue.toFixed(2)}</strong>` : ''}
    </div>
    <div class="table-container"><table><thead><tr>
        <th>Bill ID</th><th>Consumer ID</th><th>Bill #</th><th>Bill Date</th>
        <th>Due Date</th><th>Units</th><th>Due Amount</th><th>Payable</th><th>Status</th>
    </tr></thead><tbody>${bills.map(b => `<tr>
        <td>${b.billId}</td><td>${b.consumerId}</td><td>${b.billNumber}</td>
        <td>${b.billDate}</td><td>${b.dueDate}</td><td>${b.unitsConsumed}</td>
        <td>₹${b.dueAmount.toFixed(2)}</td><td>₹${b.payableAmount.toFixed(2)}</td>
        <td><span class="badge ${b.status === 'PAID' ? 'badge-paid' : 'badge-unpaid'}">${b.status}</span></td>
    </tr>`).join('')}</tbody></table></div>`;
}

// ===== US002: POLYMORPHIC BILL SEARCH (Method Overloading) =====
async function searchBillsPolymorphic() {
    const type = document.getElementById('bill-searchType').value;
    const value = document.getElementById('bill-searchValue').value.trim();
    if (!value) { showToast('Please enter a search value', 'error'); return; }

    const container = document.getElementById('billsResult');
    container.innerHTML = '<div class="spinner"></div>';

    try {
        const res = await fetch(`api/bill/search?type=${encodeURIComponent(type)}&value=${encodeURIComponent(value)}`);
        const data = await res.json();

        if (res.ok && Array.isArray(data) && data.length > 0) {
            showToast(`Polymorphism: searchBills(${type === 'email' ? 'String email' : 'int billNumber'}) called — Found ${data.length} bill(s)`, 'success');
            renderBillsTable(container, data);
        } else {
            container.innerHTML = `<div class="empty-state" style="padding:40px 0;"><div class="empty-icon">💳</div><h3>${data.error || 'No bills found'}</h3></div>`;
        }
    } catch (e) {
        container.innerHTML = '';
        showToast('Error connecting to server', 'error');
    }
}

// ===== US003: REGISTER COMPLAINT (Inheritance: Complaint extends Consumer) =====
async function registerComplaint(event) {
    event.preventDefault();
    const complaintType = document.getElementById('comp-type').value;
    const category = document.getElementById('comp-category').value;
    const customerName = document.getElementById('comp-customerName').value.trim();
    const consumerNumber = document.getElementById('comp-consumerNumber').value.trim();
    const mobile = document.getElementById('comp-mobile').value.trim();
    const landmark = document.getElementById('comp-landmark').value.trim();
    const address = document.getElementById('comp-address').value.trim();
    const problem = document.getElementById('comp-problem').value.trim();

    if (!/^\d{10}$/.test(mobile)) { showToast('Mobile number must be 10 digits', 'error'); return; }

    const params = new URLSearchParams({
        complaintType, category, customerName, consumerNumber,
        mobileNumber: mobile, landmark, address, problem
    });

    try {
        const res = await fetch('api/complaint/register', { method: 'POST', headers: { 'Content-Type': 'application/x-www-form-urlencoded' }, body: params });
        const data = await res.json();
        if (data.success) {
            showToast('Successfully registered Complaint', 'success');
            document.getElementById('complaintForm').reset();
        } else {
            showToast(data.error || data.message || 'Failed to register complaint', 'error');
        }
    } catch (e) {
        showToast('Error connecting to server', 'error');
    }
}

// ===== INIT =====
document.addEventListener('DOMContentLoaded', () => {
    loadDashboard();
    // Allow Enter key search
    document.getElementById('search-consumerId').addEventListener('keypress', e => { if (e.key === 'Enter') searchCustomerById(); });
    document.getElementById('search-emailDomain').addEventListener('keypress', e => { if (e.key === 'Enter') searchByEmailDomain(); });
    document.getElementById('bill-consumerId').addEventListener('keypress', e => { if (e.key === 'Enter') viewBills(); });
    document.getElementById('bill-searchValue').addEventListener('keypress', e => { if (e.key === 'Enter') searchBillsPolymorphic(); });
});
