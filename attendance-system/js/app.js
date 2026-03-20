// API基础地址
const API_BASE_URL = 'http://localhost:8081/api';

// 当前用户ID（实际应用中应从登录态获取）
const CURRENT_USER_ID = 1;

// 应用状态管理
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
    checkinHistory: []
};

// DOM元素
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

// API调用工具函数
async function apiRequest(url, options = {}) {
    try {
        const response = await fetch(`${API_BASE_URL}${url}`, {
            headers: {
                'Content-Type': 'application/json',
                ...options.headers
            },
            ...options
        });
        return await response.json();
    } catch (error) {
        console.error('API请求失败:', error);
        return { code: 500, message: '网络请求失败' };
    }
}

// 获取当前选中的打卡方式
function getSelectedCheckinMethod() {
    const selected = document.querySelector('input[name="checkinMethod"]:checked');
    return selected ? selected.value : 'face';
}

// 获取当前位置信息（模拟）
function getCurrentLocation() {
    return {
        latitude: 39.9042,
        longitude: 116.4074,
        address: '北京市朝阳区科技园区A座'
    };
}

// 初始化应用
async function initApp() {
    setTodayDate();
    bindEvents();
    setDefaultDates();
    
    // 从后端加载数据
    await loadInitialData();
}

// 加载初始数据
async function loadInitialData() {
    // 加载今日打卡状态
    await loadTodayCheckinStatus();
    
    // 加载假期余额
    await loadLeaveBalance();
    
    // 加载请假申请列表
    await loadLeaveApplications();
    
    // 加载打卡历史记录
    await loadCheckinHistory();
    
    // 更新UI显示
    updateLeaveBalanceDisplay();
    renderLeaveStatus();
    renderRecordList();
}

// 加载今日打卡状态
async function loadTodayCheckinStatus() {
    const result = await apiRequest(`/attendance/today/${CURRENT_USER_ID}`);
    
    if (result.code === 200 && result.data) {
        const record = result.data;
        if (record.checkinTime) {
            appState.checkinStatus.checkedIn = true;
            appState.checkinStatus.checkinTime = record.checkinTime;
            elements.checkinTime.textContent = record.checkinTime;
            elements.checkinStatus.textContent = record.checkinStatus === 'late' ? '迟到' : '已打卡';
            elements.checkinStatus.className = record.checkinStatus === 'late' ? 'status-text not-checked' : 'status-text checked';
            elements.checkinBtn.disabled = true;
            elements.checkoutBtn.disabled = false;
        }
        if (record.checkoutTime) {
            appState.checkinStatus.checkedOut = true;
            appState.checkinStatus.checkoutTime = record.checkoutTime;
            elements.checkoutTime.textContent = record.checkoutTime;
            elements.checkoutStatus.textContent = record.checkoutStatus === 'early' ? '早退' : '已打卡';
            elements.checkoutStatus.className = record.checkoutStatus === 'early' ? 'status-text not-checked' : 'status-text checked';
            elements.checkoutBtn.disabled = true;
        }
    }
}

// 加载假期余额
async function loadLeaveBalance() {
    const result = await apiRequest(`/leave/balance/${CURRENT_USER_ID}`);
    
    if (result.code === 200 && result.data) {
        const balance = result.data;
        appState.leaveBalance.annual = balance.annualLeave || 0;
        appState.leaveBalance.sick = balance.sickLeave || 0;
        appState.leaveBalance.personal = balance.personalLeaveUsed || 0;
    }
}

// 加载请假申请列表
async function loadLeaveApplications() {
    const result = await apiRequest(`/leave/applications/${CURRENT_USER_ID}`);
    
    if (result.code === 200 && result.data) {
        appState.leaveApplications = result.data.map(app => ({
            ...app,
            type: getLeaveTypeName(app.leaveType),
            typeKey: app.leaveType
        }));
    }
}

// 加载打卡历史记录
async function loadCheckinHistory() {
    const result = await apiRequest(`/attendance/history/${CURRENT_USER_ID}`);
    
    if (result.code === 200 && result.data) {
        appState.checkinHistory = result.data.map(record => ({
            date: record.attendanceDate,
            type: record.status === 'leave' ? 'leave' : 'checkin',
            checkinTime: record.checkinTime || '--:--',
            checkoutTime: record.checkoutTime || '--:--',
            status: record.status,
            leaveType: record.status === 'leave' ? '请假' : null
        }));
    }
}

// 获取请假类型名称
function getLeaveTypeName(typeKey) {
    const typeMap = {
        'annual': '年假',
        'sick': '病假',
        'personal': '事假',
        'marriage': '婚假',
        'maternity': '产假',
        'funeral': '丧假'
    };
    return typeMap[typeKey] || typeKey;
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

// 设置今天日期
function setTodayDate() {
    const today = new Date();
    const options = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' };
    elements.todayDate.textContent = today.toLocaleDateString('zh-CN', options);
}

// 设置默认日期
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

// 绑定事件
function bindEvents() {
    // 导航切换
    elements.navItems.forEach(item => {
        item.addEventListener('click', (e) => {
            e.preventDefault();
            const page = item.dataset.page;
            switchPage(page);
        });
    });

    // 打卡按钮
    elements.checkinBtn.addEventListener('click', handleCheckin);
    elements.checkoutBtn.addEventListener('click', handleCheckout);

    // 表单提交
    elements.leaveForm.addEventListener('submit', handleLeaveSubmit);

    // 日期变化计算天数
    elements.startDate.addEventListener('change', calculateLeaveDays);
    elements.endDate.addEventListener('change', calculateLeaveDays);

    // 弹窗关闭
    elements.modalClose.addEventListener('click', closeModal);
    elements.modal.addEventListener('click', (e) => {
        if (e.target === elements.modal && closeModal());
    });

    // 移动端菜单
    elements.mobileToggle.addEventListener('click', () => {
        elements.navMenu.classList.toggle('active');
    });

    // 打卡方式选择
    elements.methodItems.forEach(item => {
        item.addEventListener('click', () => {
            elements.methodItems.forEach(i => i.classList.remove('active'));
            item.classList.add('active');
        });
    });

    // 历史记录筛选
    elements.historyType.addEventListener('change', () => renderRecordList());
    elements.historyMonth.addEventListener('change', () => renderRecordList());
}

// 页面切换
function switchPage(pageName) {
    // 更新导航状态
    elements.navItems.forEach(item => {
        item.classList.remove('active');
        if (item.dataset.page === pageName) {
            item.classList.add('active');
        }
    });

    // 更新页面显示
    elements.pages.forEach(page => {
        page.classList.remove('active');
        if (page.id === `${pageName}-page`) {
            page.classList.add('active');
        }
    });

    // 关闭移动端菜单
    elements.navMenu.classList.remove('active');
}

// 上班打卡
async function handleCheckin() {
    const checkinMethod = getSelectedCheckinMethod();
    const location = getCurrentLocation();
    
    // 更新位置显示
    elements.locationText.textContent = location.address;
    
    const requestData = {
        employeeId: CURRENT_USER_ID,
        checkinMethod: checkinMethod,
        latitude: location.latitude,
        longitude: location.longitude,
        location: location.address
    };
    
    const result = await apiRequest('/attendance/checkin', {
        method: 'POST',
        body: JSON.stringify(requestData)
    });
    
    if (result.code === 200) {
        const record = result.data;
        const timeStr = record.checkinTime;
        
        appState.checkinStatus.checkedIn = true;
        appState.checkinStatus.checkinTime = timeStr;
        
        // 更新UI
        elements.checkinTime.textContent = timeStr;
        const isLate = record.checkinStatus === 'late';
        elements.checkinStatus.textContent = isLate ? '迟到' : '已打卡';
        elements.checkinStatus.className = isLate ? 'status-text not-checked' : 'status-text checked';
        elements.checkinBtn.disabled = true;
        elements.checkoutBtn.disabled = false;
        
        // 显示成功弹窗
        elements.modalMessage.textContent = isLate ? '您已迟到，但已完成上班打卡' : '您已成功完成上班打卡';
        elements.modalTime.textContent = timeStr;
        elements.modal.classList.add('active');
        
        // 刷新历史记录
        await loadCheckinHistory();
        renderRecordList();
    } else {
        showToast(result.message || '打卡失败');
    }
}

// 下班打卡
async function handleCheckout() {
    const checkinMethod = getSelectedCheckinMethod();
    const location = getCurrentLocation();
    
    // 更新位置显示
    elements.locationText.textContent = location.address;
    
    const requestData = {
        employeeId: CURRENT_USER_ID,
        checkinMethod: checkinMethod,
        latitude: location.latitude,
        longitude: location.longitude,
        location: location.address
    };
    
    const result = await apiRequest('/attendance/checkout', {
        method: 'POST',
        body: JSON.stringify(requestData)
    });
    
    if (result.code === 200) {
        const record = result.data;
        const timeStr = record.checkoutTime;
        
        appState.checkinStatus.checkedOut = true;
        appState.checkinStatus.checkoutTime = timeStr;
        
        // 更新UI
        elements.checkoutTime.textContent = timeStr;
        const isEarly = record.checkoutStatus === 'early';
        elements.checkoutStatus.textContent = isEarly ? '早退' : '已打卡';
        elements.checkoutStatus.className = isEarly ? 'status-text not-checked' : 'status-text checked';
        elements.checkoutBtn.disabled = true;
        
        // 显示成功弹窗
        elements.modalMessage.textContent = isEarly ? '您已早退，但已完成下班打卡' : '您已成功完成下班打卡';
        elements.modalTime.textContent = timeStr;
        elements.modal.classList.add('active');
        
        // 刷新历史记录
        await loadCheckinHistory();
        renderRecordList();
    } else {
        showToast(result.message || '打卡失败');
    }
}

// 关闭弹窗
function closeModal() {
    elements.modal.classList.remove('active');
}

// 计算请假天数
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

// 请假申请提交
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

    const requestData = {
        employeeId: CURRENT_USER_ID,
        leaveType: leaveType,
        startDate: startDate,
        endDate: endDate,
        days: days,
        reason: reason,
        emergencyContact: emergencyContact,
        isEmergency: isEmergency
    };

    const result = await apiRequest('/leave/apply', {
        method: 'POST',
        body: JSON.stringify(requestData)
    });

    if (result.code === 200) {
        showToast(isEmergency ? '紧急请假申请已提交，请等待审批' : '请假申请已提交，请等待审批');

        // 刷新数据
        await loadLeaveBalance();
        await loadLeaveApplications();
        await loadCheckinHistory();
        updateLeaveBalanceDisplay();
        renderLeaveStatus();
        renderRecordList();

        elements.leaveForm.reset();
        setDefaultDates();
        document.getElementById('isEmergency').checked = false;
    } else {
        showToast(result.message || '申请提交失败');
    }
}

async function cancelLeaveApplication(applicationId) {
    const app = appState.leaveApplications.find(a => a.id === applicationId);
    
    if (!app) {
        showToast('申请不存在');
        return;
    }
    
    if (app.status !== 'pending') {
        showToast('只能撤销待审批的申请');
        return;
    }

    const result = await apiRequest(`/leave/cancel/${applicationId}`, {
        method: 'POST'
    });

    if (result.code === 200) {
        // 刷新数据
        await loadLeaveBalance();
        await loadLeaveApplications();
        await loadCheckinHistory();
        updateLeaveBalanceDisplay();
        renderLeaveStatus();
        renderRecordList();
        showToast('申请已撤销，假期余额已恢复');
    } else {
        showToast(result.message || '撤销失败');
    }
}

// 渲染请假状态列表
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

// 渲染历史记录列表
async function renderRecordList() {
    const typeFilter = elements.historyType.value;
    const monthFilter = elements.historyMonth.value;
    
    // 从后端加载指定月份的数据
    const result = await apiRequest(`/attendance/history/${CURRENT_USER_ID}/month/${monthFilter}`);
    
    let records = [];
    if (result.code === 200 && result.data) {
        records = result.data.map(record => ({
            date: record.attendanceDate,
            type: record.status === 'leave' ? 'leave' : 'checkin',
            checkinTime: record.checkinTime || '--:--',
            checkoutTime: record.checkoutTime || '--:--',
            status: record.status,
            leaveType: record.status === 'leave' ? '请假' : null
        }));
    }
    
    // 类型筛选
    let filteredRecords = records;
    if (typeFilter !== 'all') {
        filteredRecords = records.filter(record => record.type === typeFilter);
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
                            <span>🕐 上班: ${record.checkinTime}</span>
                            <span>🕐 下班: ${record.checkoutTime}</span>
                        </div>
                    </div>
                    <span class="record-type ${statusMap[record.status].class}">
                        ${statusMap[record.status].text}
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
                    <span class="record-type ${statusMap[record.status].class}">
                        ${statusMap[record.status].text}
                    </span>
                </div>
            `;
        }
    }).join('');
}

// 添加打卡历史
function addCheckinHistory(type, time, status) {
    const today = new Date().toISOString().split('T')[0];
    appState.checkinHistory.unshift({
        date: today,
        type: 'checkin',
        checkinTime: time,
        checkoutTime: '--:--',
        status: status
    });
    renderRecordList();
}

// 更新打卡历史
function updateCheckinHistory(time, status) {
    if (appState.checkinHistory.length > 0 && appState.checkinHistory[0].type === 'checkin') {
        appState.checkinHistory[0].checkoutTime = time;
        appState.checkinHistory[0].status = status;
        renderRecordList();
    }
}

// 显示Toast提示
function showToast(message) {
    elements.toastMessage.textContent = message;
    elements.toast.classList.add('active');

    setTimeout(() => {
        elements.toast.classList.remove('active');
    }, 3000);
}

// 启动应用
initApp();
