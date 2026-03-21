const API_BASE_URL = 'http://localhost:8080/api';

const CURRENT_EMPLOYEE_ID = 1;

const appState = {
    checkinStatus: {
        checkedIn: false,
        checkedOut: false,
        checkinTime: null,
        checkoutTime: null
    },
    leaveBalance: {
        annual: 5,
        sick: 3,
        personal: 0
    },
    leaveApplications: [],
    checkinHistory: [],
    currentMethod: 'face'
};

const elements = {
    navItems: document.querySelectorAll('.nav-item'),
    pages: document.querySelectorAll('.page'),
    checkinBtn: document.getElementById('checkinBtn'),
    checkoutBtn: document.getElementById('checkoutBtn'),
    checkinTime: document.getElementById('checkinTime'),
    checkoutTime: document.getElementById('checkoutTime'),
    checkinStatus: document.getElementById('checkinStatus'),
    checkoutStatus: document.getElementById('checkoutStatus'),
    todayDate: document.getElementById('todayDate'),
    leaveForm: document.getElementById('leaveForm'),
    leaveStatusList: document.getElementById('leaveStatusList'),
    recordList: document.getElementById('recordList'),
    modal: document.getElementById('checkinModal'),
    modalClose: document.getElementById('modalClose'),
    modalMessage: document.getElementById('modalMessage'),
    modalTime: document.getElementById('modalTime'),
    toast: document.getElementById('toast'),
    toastMessage: document.getElementById('toastMessage'),
    mobileToggle: document.getElementById('mobileToggle'),
    navMenu: document.getElementById('navMenu'),
    historyType: document.getElementById('historyType'),
    historyMonth: document.getElementById('historyMonth'),
    startDate: document.getElementById('startDate'),
    endDate: document.getElementById('endDate'),
    leaveDays: document.getElementById('leaveDays'),
    leaveType: document.getElementById('leaveType'),
    methodItems: document.querySelectorAll('.method-item'),
    locationText: document.getElementById('locationText')
};

async function apiRequest(url, options = {}) {
    const defaultOptions = {
        headers: {
            'Content-Type': 'application/json'
        }
    };
    
    const response = await fetch(API_BASE_URL + url, { ...defaultOptions, ...options });
    const data = await response.json();
    
    if (data.code !== 200) {
        throw new Error(data.message || '请求失败');
    }
    
    return data.data;
}

async function initApp() {
    setTodayDate();
    bindEvents();
    await loadTodayRecord();
    await loadLeaveBalance();
    await loadLeaveApplications();
    await loadHistory();
    setDefaultDates();
}

async function loadTodayRecord() {
    try {
        const record = await apiRequest(`/attendance/today?employeeId=${CURRENT_EMPLOYEE_ID}`);
        
        if (record && record.checkinTime) {
            appState.checkinStatus.checkedIn = true;
            appState.checkinStatus.checkinTime = record.checkinTime;
            
            elements.checkinTime.textContent = record.checkinTime;
            elements.checkinStatus.textContent = record.checkinStatus === 'late' ? '迟到' : '已打卡';
            elements.checkinStatus.className = record.checkinStatus === 'late' ? 'status-text not-checked' : 'status-text checked';
            elements.checkinBtn.disabled = true;
            elements.checkoutBtn.disabled = false;
        }
        
        if (record && record.checkoutTime) {
            appState.checkinStatus.checkedOut = true;
            appState.checkinStatus.checkoutTime = record.checkoutTime;
            
            elements.checkoutTime.textContent = record.checkoutTime;
            elements.checkoutStatus.textContent = record.checkoutStatus === 'early' ? '早退' : '已打卡';
            elements.checkoutStatus.className = record.checkoutStatus === 'early' ? 'status-text not-checked' : 'status-text checked';
            elements.checkoutBtn.disabled = true;
        }
    } catch (error) {
        console.log('加载今日打卡记录:', error.message);
    }
}

async function loadLeaveBalance() {
    try {
        const balance = await apiRequest(`/leave/balance?employeeId=${CURRENT_EMPLOYEE_ID}`);
        
        appState.leaveBalance.annual = balance.annualRemaining || 0;
        appState.leaveBalance.sick = balance.sickRemaining || 0;
        appState.leaveBalance.personal = balance.personalUsed || 0;
        
        updateLeaveBalanceDisplay();
    } catch (error) {
        console.log('加载假期余额:', error.message);
    }
}

async function loadLeaveApplications() {
    try {
        const applications = await apiRequest(`/leave/list?employeeId=${CURRENT_EMPLOYEE_ID}`);
        
        appState.leaveApplications = applications.map(app => ({
            id: app.id,
            type: app.leaveTypeName,
            typeKey: app.leaveType,
            startDate: app.startDate,
            endDate: app.endDate,
            days: app.days,
            reason: app.reason,
            status: app.status,
            isEmergency: app.isEmergency
        }));
        
        renderLeaveStatus();
    } catch (error) {
        console.log('加载请假申请:', error.message);
    }
}

async function loadHistory() {
    try {
        const month = elements.historyMonth.value || getCurrentMonth();
        const records = await apiRequest(`/attendance/history?employeeId=${CURRENT_EMPLOYEE_ID}&month=${month}`);
        
        appState.checkinHistory = records.map(record => ({
            id: record.id,
            date: record.attendanceDate,
            type: 'checkin',
            checkinTime: record.checkinTime || '--:--',
            checkoutTime: record.checkoutTime || '--:--',
            status: record.checkinStatus || 'normal'
        }));
        
        renderRecordList();
        await loadStats(month);
    } catch (error) {
        console.log('加载历史记录:', error.message);
    }
}

async function loadStats(month) {
    try {
        const stats = await apiRequest(`/attendance/stats?employeeId=${CURRENT_EMPLOYEE_ID}&month=${month}`);
        
        document.querySelector('.stat-item:nth-child(1) .stat-value').textContent = stats.normalDays || 0;
        document.querySelector('.stat-item:nth-child(2) .stat-value').textContent = stats.lateDays || 0;
        document.querySelector('.stat-item:nth-child(3) .stat-value').textContent = stats.earlyDays || 0;
        document.querySelector('.stat-item:nth-child(4) .stat-value').textContent = stats.leaveDays || 0;
        document.querySelector('.stat-item:nth-child(5) .stat-value').textContent = stats.absentDays || 0;
    } catch (error) {
        console.log('加载统计数据:', error.message);
    }
}

function getCurrentMonth() {
    const now = new Date();
    return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
}

function updateLeaveBalanceDisplay() {
    const annualBalance = document.querySelector('.balance-card:nth-child(1) .balance-number');
    const sickBalance = document.querySelector('.balance-card:nth-child(2) .balance-number');
    const personalUsed = document.querySelector('.balance-card:nth-child(3) .balance-number');
    
    if (annualBalance) {
        annualBalance.innerHTML = appState.leaveBalance.annual + '<span class="balance-unit">天</span>';
    }
    if (sickBalance) {
        sickBalance.innerHTML = appState.leaveBalance.sick + '<span class="balance-unit">天</span>';
    }
    if (personalUsed) {
        personalUsed.innerHTML = appState.leaveBalance.personal + '<span class="balance-unit">天</span>';
    }
}

function setTodayDate() {
    const today = new Date();
    const options = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' };
    elements.todayDate.textContent = today.toLocaleDateString('zh-CN', options);
}

function setDefaultDates() {
    const today = new Date();
    const tomorrow = new Date(today);
    tomorrow.setDate(tomorrow.getDate() + 1);

    const formatDate = (date) => {
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        return `${year}-${month}-${day}`;
    };

    elements.startDate.value = formatDate(today);
    elements.endDate.value = formatDate(tomorrow);
    calculateLeaveDays();
}

function bindEvents() {
    elements.navItems.forEach(item => {
        item.addEventListener('click', (e) => {
            e.preventDefault();
            const page = item.dataset.page;
            switchPage(page);
        });
    });

    elements.checkinBtn.addEventListener('click', handleCheckin);
    elements.checkoutBtn.addEventListener('click', handleCheckout);

    elements.leaveForm.addEventListener('submit', handleLeaveSubmit);

    elements.startDate.addEventListener('change', calculateLeaveDays);
    elements.endDate.addEventListener('change', calculateLeaveDays);

    elements.modalClose.addEventListener('click', closeModal);
    elements.modal.addEventListener('click', (e) => {
        if (e.target === elements.modal) closeModal();
    });

    elements.mobileToggle.addEventListener('click', () => {
        elements.navMenu.classList.toggle('active');
    });

    elements.methodItems.forEach(item => {
        item.addEventListener('click', () => {
            elements.methodItems.forEach(i => i.classList.remove('active'));
            item.classList.add('active');
            const input = item.querySelector('input');
            if (input) {
                appState.currentMethod = input.value;
            }
        });
    });

    elements.historyType.addEventListener('change', renderRecordList);
    elements.historyMonth.addEventListener('change', loadHistory);
}

function switchPage(pageName) {
    elements.navItems.forEach(item => {
        item.classList.remove('active');
        if (item.dataset.page === pageName) {
            item.classList.add('active');
        }
    });

    elements.pages.forEach(page => {
        page.classList.remove('active');
        if (page.id === `${pageName}-page`) {
            page.classList.add('active');
        }
    });

    elements.navMenu.classList.remove('active');
    
    if (pageName === 'history') {
        loadHistory();
    } else if (pageName === 'leave') {
        loadLeaveApplications();
        loadLeaveBalance();
    }
}

async function handleCheckin() {
    const now = new Date();
    const timeStr = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' });

    elements.checkinBtn.disabled = true;

    try {
        const requestData = {
            employeeId: CURRENT_EMPLOYEE_ID,
            method: appState.currentMethod,
            latitude: 39.9042,
            longitude: 116.4074,
            location: '北京市朝阳区科技园区A座'
        };

        if (appState.currentMethod === 'face') {
            requestData.faceData = 'simulated_face_data';
        } else if (appState.currentMethod === 'fingerprint') {
            requestData.fingerprintData = 'simulated_fingerprint_data';
        } else if (appState.currentMethod === 'qrcode') {
            requestData.qrcodeData = 'simulated_qrcode_data';
        }

        const result = await apiRequest('/attendance/checkin', {
            method: 'POST',
            body: JSON.stringify(requestData)
        });

        appState.checkinStatus.checkedIn = true;
        appState.checkinStatus.checkinTime = result.checkinTime;

        elements.checkinTime.textContent = result.checkinTime;
        elements.checkinStatus.textContent = result.isLate ? '迟到' : '已打卡';
        elements.checkinStatus.className = result.isLate ? 'status-text not-checked' : 'status-text checked';
        elements.checkoutBtn.disabled = false;

        elements.modalMessage.textContent = result.message;
        elements.modalTime.textContent = result.checkinTime;
        elements.modal.classList.add('active');

        await loadHistory();
    } catch (error) {
        elements.checkinBtn.disabled = false;
        showToast(error.message || '打卡失败，请重试');
    }
}

async function handleCheckout() {
    const now = new Date();
    const timeStr = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' });

    elements.checkoutBtn.disabled = true;

    try {
        const requestData = {
            employeeId: CURRENT_EMPLOYEE_ID,
            method: appState.currentMethod,
            latitude: 39.9042,
            longitude: 116.4074,
            location: '北京市朝阳区科技园区A座'
        };

        const result = await apiRequest('/attendance/checkout', {
            method: 'POST',
            body: JSON.stringify(requestData)
        });

        appState.checkinStatus.checkedOut = true;
        appState.checkinStatus.checkoutTime = result.checkoutTime;

        elements.checkoutTime.textContent = result.checkoutTime;
        elements.checkoutStatus.textContent = result.isEarly ? '早退' : '已打卡';
        elements.checkoutStatus.className = result.isEarly ? 'status-text not-checked' : 'status-text checked';

        elements.modalMessage.textContent = result.message;
        elements.modalTime.textContent = result.checkoutTime;
        elements.modal.classList.add('active');

        await loadHistory();
    } catch (error) {
        elements.checkoutBtn.disabled = false;
        showToast(error.message || '打卡失败，请重试');
    }
}

function closeModal() {
    elements.modal.classList.remove('active');
}

function calculateLeaveDays() {
    const start = new Date(elements.startDate.value);
    const end = new Date(elements.endDate.value);

    if (start && end && end >= start) {
        const diffTime = Math.abs(end - start);
        const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24)) + 1;
        elements.leaveDays.value = diffDays + ' 天';
        return diffDays;
    } else {
        elements.leaveDays.value = '';
        return 0;
    }
}

async function handleLeaveSubmit(e) {
    e.preventDefault();

    const leaveType = elements.leaveType.value;
    const startDate = elements.startDate.value;
    const endDate = elements.endDate.value;
    const reason = document.getElementById('leaveReason').value;
    const emergencyContact = document.getElementById('emergencyContact').value;
    const isEmergency = document.getElementById('isEmergency').checked;

    if (!leaveType || !startDate || !endDate || !reason) {
        showToast('请填写完整的请假信息');
        return;
    }

    const days = calculateLeaveDays();
    if (days <= 0) {
        showToast('请选择有效的请假日期');
        return;
    }

    try {
        await apiRequest('/leave/apply', {
            method: 'POST',
            body: JSON.stringify({
                employeeId: CURRENT_EMPLOYEE_ID,
                leaveType: leaveType,
                startDate: startDate,
                endDate: endDate,
                reason: reason,
                emergencyContact: emergencyContact,
                isEmergency: isEmergency
            })
        });

        showToast(isEmergency ? '紧急请假申请已提交，请等待审批' : '请假申请已提交，请等待审批');

        elements.leaveForm.reset();
        setDefaultDates();
        document.getElementById('isEmergency').checked = false;

        await loadLeaveApplications();
        await loadLeaveBalance();
    } catch (error) {
        showToast(error.message || '提交失败，请重试');
    }
}

async function cancelLeaveApplication(applicationId) {
    try {
        await apiRequest(`/leave/cancel/${applicationId}?employeeId=${CURRENT_EMPLOYEE_ID}`, {
            method: 'POST'
        });

        showToast('申请已撤销，假期余额已恢复');
        
        await loadLeaveApplications();
        await loadLeaveBalance();
    } catch (error) {
        showToast(error.message || '撤销失败，请重试');
    }
}

function renderLeaveStatus() {
    const statusMap = {
        'pending': { text: '待审批', class: 'status-pending' },
        'approved': { text: '已批准', class: 'status-approved' },
        'rejected': { text: '已拒绝', class: 'status-rejected' },
        'cancelled': { text: '已撤销', class: 'status-cancelled' }
    };

    const approvalStepsMap = {
        'pending': [
            { step: '提交申请', status: 'done' },
            { step: '领导审批', status: 'current' },
            { step: 'HR备案', status: 'pending' }
        ],
        'approved': [
            { step: '提交申请', status: 'done' },
            { step: '领导审批', status: 'done' },
            { step: 'HR备案', status: 'done' }
        ],
        'rejected': [
            { step: '提交申请', status: 'done' },
            { step: '领导审批', status: 'rejected' },
            { step: 'HR备案', status: 'pending' }
        ],
        'cancelled': [
            { step: '提交申请', status: 'done' },
            { step: '领导审批', status: 'cancelled' },
            { step: 'HR备案', status: 'cancelled' }
        ]
    };

    elements.leaveStatusList.innerHTML = appState.leaveApplications.map(app => {
        const steps = approvalStepsMap[app.status];
        const emergencyTag = app.isEmergency ? '<span class="emergency-tag">紧急</span>' : '';
        const cancelButton = app.status === 'pending' 
            ? `<button class="btn-cancel" onclick="cancelLeaveApplication(${app.id})">撤销</button>` 
            : '';
        
        return `
            <div class="status-item">
                <div class="status-item-info">
                    <h4>${app.type} ${emergencyTag}</h4>
                    <div class="status-item-meta">
                        <span>📅 ${app.startDate} 至 ${app.endDate}</span>
                        <span>⏱ ${app.days}天</span>
                    </div>
                    <div class="approval-steps">
                        ${steps.map((step, index) => `
                            <div class="step ${step.status}">
                                <span class="step-number">${index + 1}</span>
                                <span class="step-text">${step.step}</span>
                            </div>
                        `).join('')}
                    </div>
                </div>
                <div class="status-item-actions">
                    <span class="status-badge ${statusMap[app.status].class}">
                        ${statusMap[app.status].text}
                    </span>
                    ${cancelButton}
                </div>
            </div>
        `;
    }).join('');
}

function renderRecordList() {
    const typeFilter = elements.historyType.value;
    let filteredRecords = appState.checkinHistory;

    if (typeFilter !== 'all') {
        filteredRecords = appState.checkinHistory.filter(record => record.type === typeFilter);
    }

    const statusMap = {
        'normal': { text: '正常', class: 'record-checkin' },
        'late': { text: '迟到', class: '' },
        'early': { text: '早退', class: '' },
        'approved': { text: '请假', class: 'record-leave' }
    };

    elements.recordList.innerHTML = filteredRecords.map(record => {
        if (record.type === 'checkin') {
            return `
                <div class="record-item">
                    <div class="record-item-info">
                        <h4>打卡记录</h4>
                        <div class="record-item-meta">
                            <span>📅 ${record.date}</span>
                            <span>🕐 上班: ${record.checkinTime || '--:--'}</span>
                            <span>🕐 下班: ${record.checkoutTime || '--:--'}</span>
                        </div>
                    </div>
                    <span class="record-type ${statusMap[record.status]?.class || ''}">
                        ${statusMap[record.status]?.text || '正常'}
                    </span>
                </div>
            `;
        } else {
            return `
                <div class="record-item">
                    <div class="record-item-info">
                        <h4>${record.leaveType}</h4>
                        <div class="record-item-meta">
                            <span>📅 ${record.date}</span>
                        </div>
                    </div>
                    <span class="record-type ${statusMap[record.status]?.class || ''}">
                        ${statusMap[record.status]?.text || '请假'}
                    </span>
                </div>
            `;
        }
    }).join('');
}

function showToast(message) {
    elements.toastMessage.textContent = message;
    elements.toast.classList.add('active');

    setTimeout(() => {
        elements.toast.classList.remove('active');
    }, 3000);
}

initApp();
