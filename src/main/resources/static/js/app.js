// Client State
let token = localStorage.getItem('owebuddy_token');
let currentUser = JSON.parse(localStorage.getItem('owebuddy_user'));
let friends = [];
let expenses = [];
let debts = [];
let categoryChartObj = null;
let monthlyChartObj = null;

const API_BASE = window.location.origin + '/api';

// DOM Elements
const authWrapper = document.getElementById('auth-wrapper');
const appWrapper = document.getElementById('app-wrapper');
const signinCard = document.getElementById('signin-card');
const signupCard = document.getElementById('signup-card');
const signinForm = document.getElementById('signin-form');
const signupForm = document.getElementById('signup-form');
const logoutBtn = document.getElementById('logout-btn');
const themeToggleBtn = document.getElementById('theme-toggle-btn');
const toastContainer = document.getElementById('toast-container');

// Auth View Toggles
document.getElementById('go-to-signup').addEventListener('click', () => {
    signinCard.style.display = 'none';
    signupCard.style.display = 'block';
});

document.getElementById('go-to-signin').addEventListener('click', () => {
    signupCard.style.display = 'none';
    signinCard.style.display = 'block';
});

// Theme Management
const savedTheme = localStorage.getItem('theme') || 'dark';
if (savedTheme === 'light') {
    document.body.classList.add('light-mode');
}
themeToggleBtn.addEventListener('click', () => {
    document.body.classList.toggle('light-mode');
    const mode = document.body.classList.contains('light-mode') ? 'light' : 'dark';
    localStorage.setItem('theme', mode);
});

// App Startup Initializer
document.addEventListener('DOMContentLoaded', () => {
    setupAuthListeners();
    setupTabNavigation();
    setupFormListeners();
    checkSession();
});

// Check Session & Token
function checkSession() {
    token = localStorage.getItem('owebuddy_token');
    currentUser = JSON.parse(localStorage.getItem('owebuddy_user'));

    if (token && currentUser) {
        authWrapper.style.display = 'none';
        appWrapper.style.display = 'block';
        updateHeaderProfile();
        loadDashboardData();
    } else {
        authWrapper.style.display = 'flex';
        appWrapper.style.display = 'none';
    }
}

function updateHeaderProfile() {
    document.getElementById('user-display-name').innerText = currentUser.username;
    document.getElementById('user-display-email').innerText = currentUser.email;
    document.getElementById('user-display-avatar').innerText = currentUser.username.charAt(0).toUpperCase();
}

// Fetch Wrapper with JWT Header
async function apiCall(endpoint, method = 'GET', body = null) {
    const headers = {
        'Content-Type': 'application/json'
    };
    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }
    const config = { method, headers };
    if (body) {
        config.body = JSON.stringify(body);
    }
    
    try {
        const response = await fetch(`${API_BASE}${endpoint}`, config);
        
        if (response.status === 401) {
            // Unauthorized / Token Expired
            handleLogout();
            showToast('Session expired, please sign in again.', 'warning');
            throw new Error('Unauthorized');
        }
        
        if (!response.ok) {
            const errData = await response.json().catch(() => ({}));
            throw new Error(errData.message || 'API request failed');
        }
        
        if (response.status === 204 || response.headers.get('Content-Length') === '0') {
            return null;
        }
        
        // For endpoints that return JSON
        const text = await response.text();
        return text ? JSON.parse(text) : null;
    } catch (error) {
        console.error(`API Error on ${endpoint}:`, error);
        throw error;
    }
}

// Setup Auth listeners
function setupAuthListeners() {
    signinForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const username = document.getElementById('signin-username').value.trim();
        const password = document.getElementById('signin-password').value;

        try {
            const data = await apiCall('/auth/signin', 'POST', { username, password });
            localStorage.setItem('owebuddy_token', data.accessToken);
            localStorage.setItem('owebuddy_user', JSON.stringify({
                id: data.id,
                username: data.username,
                email: data.email
            }));
            
            showToast(`Welcome back, ${data.username}!`, 'success');
            signinForm.reset();
            checkSession();
        } catch (err) {
            showToast(err.message || 'Login failed. Check credentials.', 'error');
        }
    });

    signupForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const username = document.getElementById('signup-username').value.trim();
        const email = document.getElementById('signup-email').value.trim();
        const password = document.getElementById('signup-password').value;

        try {
            const data = await apiCall('/auth/signup', 'POST', { username, email, password });
            showToast(data.message || 'Registration successful! Please login.', 'success');
            signupForm.reset();
            signupCard.style.display = 'none';
            signinCard.style.display = 'block';
        } catch (err) {
            showToast(err.message || 'Registration failed.', 'error');
        }
    });

    logoutBtn.addEventListener('click', handleLogout);
}

function handleLogout() {
    localStorage.removeItem('owebuddy_token');
    localStorage.removeItem('owebuddy_user');
    token = null;
    currentUser = null;
    checkSession();
}

// Tab Navigation
function setupTabNavigation() {
    const tabButtons = document.querySelectorAll('.tab-btn');
    const tabContents = document.querySelectorAll('.tab-content');

    tabButtons.forEach(btn => {
        btn.addEventListener('click', () => {
            const targetTab = btn.getAttribute('data-tab');
            
            tabButtons.forEach(b => b.classList.remove('active'));
            tabContents.forEach(c => c.classList.remove('active'));
            
            btn.classList.add('active');
            document.getElementById(targetTab).classList.add('active');

            // Tab-specific loads
            if (targetTab === 'dashboard') {
                loadDashboardData();
            } else if (targetTab === 'expenses') {
                initExpenseForm();
            } else if (targetTab === 'history') {
                initHistoryView();
            } else if (targetTab === 'friends') {
                loadFriendsData();
            } else if (targetTab === 'settle') {
                loadSettleView();
            } else if (targetTab === 'statistics') {
                loadStatistics();
            }
        });
    });
}

// Global Loaders
async function fetchFriends() {
    friends = await apiCall('/friends');
    return friends;
}

// ================= DASHBOARD TAB LOGIC =================
async function loadDashboardData() {
    try {
        await fetchFriends();
        debts = await apiCall('/debts');
        renderDashboard();
    } catch (err) {
        showToast('Error loading dashboard summaries.', 'error');
    }
}

function renderDashboard() {
    let youAreOwed = 0;
    let youOwe = 0;

    friends.forEach(f => {
        if (f.balance > 0) {
            youAreOwed += f.balance;
        } else if (f.balance < 0) {
            youOwe += Math.abs(f.balance);
        }
    });

    const netBalance = youAreOwed - youOwe;
    const balanceEl = document.getElementById('dash-total-balance');
    balanceEl.innerText = `$${netBalance.toFixed(2)}`;
    
    if (netBalance > 0.01) {
        balanceEl.className = 'stat-value positive';
    } else if (netBalance < -0.01) {
        balanceEl.className = 'stat-value negative';
    } else {
        balanceEl.className = 'stat-value';
    }

    document.getElementById('dash-you-are-owed').innerText = `$${youAreOwed.toFixed(2)}`;
    document.getElementById('dash-you-owe').innerText = `$${youOwe.toFixed(2)}`;

    const breakdownEl = document.getElementById('debts-breakdown');
    breakdownEl.innerHTML = '';

    if (debts.length === 0) {
        breakdownEl.innerHTML = `<div style="text-align: center; padding: 2rem; color: var(--text-muted);">No outstanding balances. Everything is settled!</div>`;
        return;
    }

    debts.forEach(d => {
        const item = document.createElement('div');
        item.className = 'glass-panel suggested-item';
        item.innerHTML = `
            <div class="suggested-transfer">
                <span class="suggested-name">${d.fromFriendName}</span>
                <span class="transfer-arrow">➔</span>
                <span class="suggested-name">${d.toFriendName}</span>
            </div>
            <span class="suggested-amount">$${d.amount.toFixed(2)}</span>
        `;
        breakdownEl.appendChild(item);
    });
}

// ================= EXPENSE FORM LOGIC =================
async function initExpenseForm() {
    try {
        await fetchFriends();
        
        // Setup Date Default
        document.getElementById('expense-date').valueAsDate = new Date();
        
        // Payer Selection
        const payerSelect = document.getElementById('expense-paid-by');
        payerSelect.innerHTML = '<option value="">Select who paid</option>';
        friends.forEach(f => {
            payerSelect.innerHTML += `<option value="${f.id}">${f.name}</option>`;
        });

        // Split Checkboxes
        const splitContainer = document.getElementById('split-checkboxes-container');
        splitContainer.innerHTML = '';
        
        if (friends.length === 0) {
            splitContainer.innerHTML = `<div style="text-align: center; color: var(--text-muted); font-size: 0.9rem; padding: 1rem;">Add friends first to select splits!</div>`;
            return;
        }

        friends.forEach(f => {
            const label = document.createElement('label');
            label.className = 'checkbox-item';
            label.innerHTML = `
                <input type="checkbox" name="split-friend" value="${f.id}" checked>
                <span>${f.name}</span>
            `;
            splitContainer.appendChild(label);
        });
    } catch (err) {
        showToast('Error initializing expense form.', 'error');
    }
}

function toggleSelectAllFriends() {
    const checkboxes = document.querySelectorAll('input[name="split-friend"]');
    const allChecked = Array.from(checkboxes).every(c => c.checked);
    checkboxes.forEach(c => c.checked = !allChecked);
}

// ================= EXPENSE HISTORY VIEW =================
async function initHistoryView() {
    try {
        await fetchFriends();
        
        // Populate filter friend select options
        const filterFriend = document.getElementById('filter-friend');
        filterFriend.innerHTML = '<option value="">All Friends</option>';
        friends.forEach(f => {
            filterFriend.innerHTML += `<option value="${f.id}">${f.name}</option>`;
        });

        // Default filter date bounds (last 30 days)
        const today = new Date();
        const thirtyDaysAgo = new Date();
        thirtyDaysAgo.setDate(today.getDate() - 30);
        
        document.getElementById('filter-date-to').valueAsDate = today;
        document.getElementById('filter-date-from').valueAsDate = thirtyDaysAgo;

        await loadExpenseHistory();
    } catch (err) {
        showToast('Error loading ledger logs.', 'error');
    }
}

async function loadExpenseHistory() {
    try {
        expenses = await apiCall('/expenses');
        renderExpenseHistoryList();
    } catch (err) {
        showToast('Failed to fetch expense records.', 'error');
    }
}

function renderExpenseHistoryList() {
    const listEl = document.getElementById('expense-history-list');
    listEl.innerHTML = '';

    // Apply Filter values in memory
    const dateFromVal = document.getElementById('filter-date-from').value;
    const dateToVal = document.getElementById('filter-date-to').value;
    const categoryVal = document.getElementById('filter-category').value;
    const friendIdVal = document.getElementById('filter-friend').value;

    const filtered = expenses.filter(e => {
        if (dateFromVal && e.date < dateFromVal) return false;
        if (dateToVal && e.date > dateToVal) return false;
        if (categoryVal && e.category !== categoryVal) return false;
        if (friendIdVal) {
            const fid = parseInt(friendIdVal);
            const inSplit = e.splitBetween.some(friend => friend.id === fid);
            const isPayer = e.paidBy.id === fid;
            if (!inSplit && !isPayer) return false;
        }
        return true;
    });

    if (filtered.length === 0) {
        listEl.innerHTML = `<div class="glass-panel" style="padding: 3rem; text-align: center; color: var(--text-muted);">No records found. Adjust your filters or add new expenses!</div>`;
        return;
    }

    // Sort by Date Descending
    filtered.sort((a, b) => b.date.localeCompare(a.date));

    filtered.forEach(e => {
        const item = document.createElement('div');
        item.className = 'glass-panel expense-item';
        
        const splitTagsHTML = e.splitBetween.map(f => `<span class="split-tag">${f.name}</span>`).join('');
        const splitCost = e.amount / e.splitBetween.length;

        const categoryEmojis = {
            food: '🍽️',
            transport: '🚗',
            entertainment: '🎬',
            utilities: '⚡',
            other: '📦'
        };
        const catEmoji = categoryEmojis[e.category] || '💰';

        item.innerHTML = `
            <div class="expense-body">
                <div class="expense-category-icon">${catEmoji}</div>
                <div class="expense-info">
                    <h4>${e.description}</h4>
                    <div class="expense-info-meta">
                        <span>Paid by: <strong>${e.paidBy.name}</strong></span>
                        <span>Date: <strong>${e.date}</strong></span>
                        <span>Category: <strong>${e.category.toUpperCase()}</strong></span>
                    </div>
                    <div class="expense-split-tags">${splitTagsHTML}</div>
                    ${e.notes ? `<p style="font-size: 0.8rem; color: var(--text-muted); margin-top: 0.5rem; font-style: italic;">Note: ${e.notes}</p>`: ''}
                </div>
            </div>
            <div class="expense-cost">
                <div class="expense-val">$${e.amount.toFixed(2)}</div>
                <div class="expense-cost-split">Split: $${splitCost.toFixed(2)} / member</div>
                <!-- Reminders feature -->
                ${e.splitBetween.some(f => f.id !== e.paidBy.id && f.balance < 0) ? `
                    <button class="btn-reminder-bell" onclick="triggerEmailReminder(${e.id})" title="Send email alerts to debtors for this expense">🔔 Remind</button>
                ` : ''}
            </div>
        `;
        listEl.appendChild(item);
    });
}

// Trigger Email Reminder
async function triggerEmailReminder(expenseId) {
    const expense = expenses.find(e => e.id === expenseId);
    if (!expense) return;

    const splitAmount = expense.amount / expense.splitBetween.length;
    const payer = expense.paidBy;

    // Send email alert to each member who owes money
    let sendCount = 0;
    
    for (const debtor of expense.splitBetween) {
        if (debtor.id !== payer.id) {
            try {
                await apiCall('/send-reminder', 'POST', {
                    expenseId: expense.id,
                    debtorId: debtor.id,
                    creditorId: payer.id,
                    amount: splitAmount,
                    description: expense.description,
                    notes: "Debt reminder for " + expense.description
                });
                sendCount++;
            } catch (err) {
                console.error("Alert failed for friend ID: " + debtor.id);
            }
        }
    }

    if (sendCount > 0) {
        showToast(`Reminders sent successfully to ${sendCount} friends!`, 'success');
    } else {
        showToast('No email reminders were sent (ensure email addresses are saved).', 'warning');
    }
}

// Export Ledger as CSV
function exportLedgerCSV() {
    if (expenses.length === 0) {
        showToast('No expense records available to export.', 'warning');
        return;
    }

    let csvContent = "data:text/csv;charset=utf-8,";
    csvContent += "ID,Description,Amount,Paid By,Date,Category,Split Members,Notes\n";

    expenses.forEach(e => {
        const splitNames = e.splitBetween.map(f => f.name).join('; ');
        const notesText = e.notes ? e.notes.replace(/,/g, ' ') : '';
        const row = `${e.id},"${e.description.replace(/"/g, '""')}",${e.amount},"${e.paidBy.name}",${e.date},${e.category},"${splitNames}","${notesText}"`;
        csvContent += row + "\n";
    });

    const encodedUri = encodeURI(csvContent);
    const link = document.createElement("a");
    link.setAttribute("href", encodedUri);
    link.setAttribute("download", `OweBuddy_Ledger_${new Date().toISOString().split('T')[0]}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    showToast('Ledger exported successfully!', 'success');
}

// ================= FRIENDS TAB LOGIC =================
async function loadFriendsData() {
    try {
        await fetchFriends();
        renderFriendsList();
    } catch (err) {
        showToast('Failed to load friends directory.', 'error');
    }
}

function renderFriendsList() {
    const listEl = document.getElementById('friends-list-container');
    listEl.innerHTML = '';

    if (friends.length === 0) {
        listEl.innerHTML = `<div class="glass-panel" style="grid-column: 1 / -1; padding: 3rem; text-align: center; color: var(--text-muted);">Your friends list is currently empty. Add your friends below!</div>`;
        return;
    }

    friends.forEach(f => {
        const item = document.createElement('div');
        item.className = 'glass-panel friend-item';
        
        let balClass = 'friend-bal';
        let balText = 'Settled';
        
        if (f.balance > 0.01) {
            balClass = 'friend-bal positive';
            balText = `Owes you $${f.balance.toFixed(2)}`;
        } else if (f.balance < -0.01) {
            balClass = 'friend-bal negative';
            balText = `You owe $${Math.abs(f.balance).toFixed(2)}`;
        }

        item.innerHTML = `
            <button class="friend-delete-btn" onclick="handleRemoveFriend(${f.id})" title="Delete friend">✕</button>
            <div class="friend-item-details">
                <div class="avatar">${f.name.charAt(0).toUpperCase()}</div>
                <div class="friend-meta">
                    <h4>${f.name}</h4>
                    <p>${f.email ? f.email : 'No email saved'}</p>
                </div>
            </div>
            <div class="${balClass}">${balText}</div>
        `;
        listEl.appendChild(item);
    });
}

async function handleRemoveFriend(friendId) {
    const friend = friends.find(f => f.id === friendId);
    if (!friend) return;
    
    if (Math.abs(friend.balance) > 0.01) {
        showToast(`Cannot delete ${friend.name} while they have an outstanding balance!`, 'error');
        return;
    }

    if (!confirm(`Are you sure you want to delete ${friend.name}?`)) return;

    try {
        await apiCall(`/friends/${friendId}`, 'DELETE');
        showToast(`${friend.name} deleted successfully.`, 'success');
        loadFriendsData();
    } catch (err) {
        showToast(err.message || 'Error deleting friend.', 'error');
    }
}

// ================= SETTLE UP TAB LOGIC =================
async function loadSettleView() {
    try {
        await fetchFriends();
        
        // Populate Custom Settle selections
        const settleFrom = document.getElementById('settlement-from');
        const settleTo = document.getElementById('settlement-to');
        
        settleFrom.innerHTML = '<option value="">Select payer</option>';
        settleTo.innerHTML = '<option value="">Select receiver</option>';

        friends.forEach(f => {
            settleFrom.innerHTML += `<option value="${f.id}">${f.name}</option>`;
            settleTo.innerHTML += `<option value="${f.id}">${f.name}</option>`;
        });

        // Fetch Optimal Settlements
        const optimal = await apiCall('/optimal-settlements');
        renderSuggestedSettlements(optimal);
    } catch (err) {
        showToast('Error loading settle up records.', 'error');
    }
}

function renderSuggestedSettlements(optimal) {
    const listEl = document.getElementById('suggested-settlements-list');
    listEl.innerHTML = '';

    if (optimal.length === 0) {
        listEl.innerHTML = `<div style="text-align: center; color: var(--text-muted); padding: 2rem;">No settlements recommended. Group is fully reconciled!</div>`;
        return;
    }

    optimal.forEach(opt => {
        const item = document.createElement('div');
        item.className = 'glass-panel suggested-item';
        item.innerHTML = `
            <div class="suggested-transfer">
                <span class="suggested-name">${opt.fromFriendName}</span>
                <span class="transfer-arrow">➔</span>
                <span class="suggested-name">${opt.toFriendName}</span>
            </div>
            <div style="display: flex; align-items: center; gap: 1rem;">
                <span class="suggested-amount">$${opt.amount.toFixed(2)}</span>
                <button class="btn btn-primary" style="padding: 0.35rem 0.85rem; font-size: 0.8rem;" 
                    onclick="handleAutoSettle(${opt.fromFriendId}, ${opt.toFriendId}, ${opt.amount})">
                    Settle
                </button>
            </div>
        `;
        listEl.appendChild(item);
    });
}

async function handleAutoSettle(fromId, toId, amount) {
    if (!confirm('Confirm you want to record this reimbursement payment?')) return;
    
    try {
        await apiCall('/settlements', 'POST', {
            fromFriendId: fromId,
            toFriendId: toId,
            amount: amount,
            notes: 'Suggested settlement payment completed',
            sendNotifications: true
        });
        
        showToast('Payment recorded successfully.', 'success');
        loadSettleView();
    } catch (err) {
        showToast('Failed to record settlement payment.', 'error');
    }
}

// Settle up dropdown dependency
document.getElementById('settlement-from').addEventListener('change', (e) => {
    const fromId = e.target.value;
    const settleTo = document.getElementById('settlement-to');
    
    // Select receiver dropdown, disable matching element
    Array.from(settleTo.options).forEach(opt => {
        if (opt.value === fromId) {
            opt.disabled = true;
        } else {
            opt.disabled = false;
        }
    });
});

// ================= STATISTICS CHART RENDERS =================
async function loadStatistics() {
    try {
        expenses = await apiCall('/expenses');
        renderStatsOverview();
        renderStatsCharts();
    } catch (err) {
        showToast('Error loading spending analytics.', 'error');
    }
}

function renderStatsOverview() {
    let totalSpending = 0;
    const categoryTotals = {};
    
    expenses.forEach(e => {
        totalSpending += e.amount;
        categoryTotals[e.category] = (categoryTotals[e.category] || 0) + e.amount;
    });

    document.getElementById('stats-total-spending').innerText = `$${totalSpending.toFixed(2)}`;

    // Top Category
    let topCat = '-';
    let topCatVal = 0;
    for (const cat in categoryTotals) {
        if (categoryTotals[cat] > topCatVal) {
            topCatVal = categoryTotals[cat];
            topCat = cat.toUpperCase();
        }
    }
    document.getElementById('stats-top-category').innerText = topCat;

    // Monthly Average
    const uniqueMonths = new Set(expenses.map(e => e.date.substring(0, 7)));
    const monthsCount = Math.max(1, uniqueMonths.size);
    const avg = totalSpending / monthsCount;
    document.getElementById('stats-monthly-average').innerText = `$${avg.toFixed(2)}`;
}

function renderStatsCharts() {
    const categoryData = { food: 0, transport: 0, entertainment: 0, utilities: 0, other: 0 };
    const monthlyData = {};

    expenses.forEach(e => {
        // Group category
        if (categoryData[e.category] !== undefined) {
            categoryData[e.category] += e.amount;
        } else {
            categoryData.other += e.amount;
        }

        // Group month (YYYY-MM)
        const month = e.date.substring(0, 7);
        monthlyData[month] = (monthlyData[month] || 0) + e.amount;
    });

    // Destroy existing charts to reload
    if (categoryChartObj) categoryChartObj.destroy();
    if (monthlyChartObj) monthlyChartObj.destroy();

    // 1. Pie Chart - Categories
    const ctxCat = document.getElementById('categoryChart').getContext('2d');
    categoryChartObj = new Chart(ctxCat, {
        type: 'doughnut',
        data: {
            labels: ['Food', 'Transport', 'Entertainment', 'Utilities', 'Other'],
            datasets: [{
                data: [categoryData.food, categoryData.transport, categoryData.entertainment, categoryData.utilities, categoryData.other],
                backgroundColor: ['#fbbf24', '#34d399', '#60a5fa', '#f87171', '#c084fc'],
                borderWidth: 0
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'bottom',
                    labels: { color: getComputedStyle(document.body).getPropertyValue('--text-primary').trim() }
                }
            }
        }
    });

    // 2. Bar Chart - Monthly Trends
    const months = Object.keys(monthlyData).sort();
    const values = months.map(m => monthlyData[m]);

    const ctxMonth = document.getElementById('monthlyChart').getContext('2d');
    monthlyChartObj = new Chart(ctxMonth, {
        type: 'bar',
        data: {
            labels: months,
            datasets: [{
                label: 'Monthly Expenses ($)',
                data: values,
                backgroundColor: 'rgba(99, 102, 241, 0.6)',
                borderColor: '#6366f1',
                borderWidth: 2,
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: { color: getComputedStyle(document.body).getPropertyValue('--text-secondary').trim() },
                    grid: { color: 'rgba(255, 255, 255, 0.05)' }
                },
                x: {
                    ticks: { color: getComputedStyle(document.body).getPropertyValue('--text-secondary').trim() },
                    grid: { display: false }
                }
            },
            plugins: {
                legend: { display: false }
            }
        }
    });
}

// ================= GLOBAL FORMS SUBMIT LISTENERS =================
function setupFormListeners() {
    // Add Friend Form
    document.getElementById('add-friend-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const name = document.getElementById('friend-name').value.trim();
        const email = document.getElementById('friend-email').value.trim();

        try {
            await apiCall('/friends', 'POST', { name, email });
            showToast(`Added ${name} successfully!`, 'success');
            document.getElementById('add-friend-form').reset();
            loadFriendsData();
        } catch (err) {
            showToast(err.message || 'Failed to add friend.', 'error');
        }
    });

    // Add Expense Form
    document.getElementById('expense-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const description = document.getElementById('expense-description').value.trim();
        const amount = parseFloat(document.getElementById('expense-amount').value);
        const paidById = parseInt(document.getElementById('expense-paid-by').value);
        const date = document.getElementById('expense-date').value;
        const category = document.getElementById('expense-category').value;
        const notes = document.getElementById('expense-notes').value.trim();
        const sendNotifications = document.getElementById('expense-send-notifications').checked;

        const splitCheckboxes = document.querySelectorAll('input[name="split-friend"]:checked');
        const splitBetweenIds = Array.from(splitCheckboxes).map(c => parseInt(c.value));

        if (splitBetweenIds.length === 0) {
            showToast('Please select at least one friend to split the expense with.', 'warning');
            return;
        }

        try {
            await apiCall('/expenses', 'POST', {
                description,
                amount,
                paidById,
                date,
                splitBetweenIds,
                category,
                notes,
                sendNotifications
            });

            showToast('Expense recorded successfully!', 'success');
            document.getElementById('expense-form').reset();
            
            // Switch back to dashboard
            document.querySelector('.tab-btn[data-tab="dashboard"]').click();
        } catch (err) {
            showToast(err.message || 'Error recording expense.', 'error');
        }
    });

    // Custom Settlement Form
    document.getElementById('settlement-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const fromFriendId = parseInt(document.getElementById('settlement-from').value);
        const toFriendId = parseInt(document.getElementById('settlement-to').value);
        const amount = parseFloat(document.getElementById('settlement-amount').value);
        const notes = document.getElementById('settlement-notes').value.trim();
        const sendNotifications = document.getElementById('settlement-send-notifications').checked;

        if (fromFriendId === toFriendId) {
            showToast('Cannot settle debts between the same person.', 'warning');
            return;
        }

        try {
            await apiCall('/settlements', 'POST', {
                fromFriendId,
                toFriendId,
                amount,
                notes,
                sendNotifications
            });

            showToast('Reimbursement payment recorded!', 'success');
            document.getElementById('settlement-form').reset();
            loadSettleView();
        } catch (err) {
            showToast('Error recording reimbursement.', 'error');
        }
    });

    // Setup helper select all split button
    document.getElementById('select-all-friends-btn').addEventListener('click', toggleSelectAllFriends);

    // Refresh Dashboard button
    document.getElementById('refresh-dashboard-btn').addEventListener('click', loadDashboardData);

    // Expense History Filters
    document.getElementById('apply-filters-btn').addEventListener('click', renderExpenseHistoryList);
    document.getElementById('clear-filters-btn').addEventListener('click', () => {
        document.getElementById('filter-category').value = '';
        document.getElementById('filter-friend').value = '';
        
        // Reset date bounds (last 30 days)
        const today = new Date();
        const thirtyDaysAgo = new Date();
        thirtyDaysAgo.setDate(today.getDate() - 30);
        document.getElementById('filter-date-to').valueAsDate = today;
        document.getElementById('filter-date-from').valueAsDate = thirtyDaysAgo;

        renderExpenseHistoryList();
    });

    // Export CSV
    document.getElementById('export-csv-btn').addEventListener('click', exportLedgerCSV);
}

// ================= ALERT TOAST SYSTEM =================
function showToast(message, type = 'info') {
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    
    let emoji = 'ℹ️';
    if (type === 'success') emoji = '✅';
    if (type === 'error') emoji = '❌';
    if (type === 'warning') emoji = '⚠️';

    toast.innerHTML = `
        <div style="display: flex; align-items: center; gap: 0.75rem;">
            <span>${emoji}</span>
            <span style="font-weight: 500; font-size: 0.9rem;">${message}</span>
        </div>
        <button class="toast-close">✕</button>
    `;

    toastContainer.appendChild(toast);

    const closeBtn = toast.querySelector('.toast-close');
    closeBtn.addEventListener('click', () => {
        toast.style.animation = 'slideInRight 0.3s ease-in reverse forwards';
        setTimeout(() => toast.remove(), 300);
    });

    // Auto-remove after 4 seconds
    setTimeout(() => {
        if (toast.parentNode) {
            toast.style.animation = 'slideInRight 0.3s ease-in reverse forwards';
            setTimeout(() => toast.remove(), 300);
        }
    }, 4000);
}
