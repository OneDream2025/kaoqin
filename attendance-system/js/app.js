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
    leaveApplications: [
        {
            id: 1,
            type: '病假',
            typeKey: 'sick',
            startDate: '2026-03-15',
            endDate: '2026-03-16',
            days: 2,
            reason: '感冒发烧，需要在家休息',
            status: 'approved',
            isEmergency: false
        },
        {
            id: 2,
            type: '事假',
            typeKey: 'personal',
            startDate: '2026-03-20',
            endDate: '2026-03-20',
            days: 1,
            reason: '处理个人事务',
            status: 'pending',
            isEmergency: false
        }
    ],
    checkinHistory: [
        { date: '2026-03-18', type: 'checkin', checkinTime: '08:55', checkoutTime: '18:02', status: 'normal' },
        { date: '2026-03-17', type: 'checkin', checkinTime: '09:05', checkoutTime: '18:30', status: 'late' },
        { date: '2026-03-16', type: 'leave', leaveType: '病假', status: 'approved' },
        { date: '2026-03-15', type: 'leave', leaveType: '病假', status: 'approved' },
        { date: '2026-03-14', type: 'checkin', checkinTime: '08:45', checkoutTime: '17:30', status: 'normal' },
        { date: '2026-03-13', type: 'checkin', checkinTime: '08:50', checkoutTime: '18:15', status: 'normal' },
        { date: '2026-03-12', type: 'checkin', checkinTime: '08:58', checkoutTime: '18:00', status: 'normal' },
        { date: '2026-03-11', type: 'checkin', checkinTime: '08:30', checkoutTime: '17:45', status: 'normal' }
    ]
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

// 初始化应用
function initApp() {
    setTodayDate();
    bindEvents();
    updateLeaveBalanceDisplay();
    renderLeaveStatus();
    renderRecordList();
    setDefaultDates();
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
    elements.historyType.addEventListener('change', renderRecordList);
    elements.historyMonth.addEventListener('change', renderRecordList);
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
function handleCheckin() {
    const now = new Date();
    const timeStr = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' });

    appState.checkinStatus.checkedIn = true;
    appState.checkinStatus.checkinTime = timeStr;

    // 更新UI
    elements.checkinTime.textContent = timeStr;
    elements.checkinStatus.textContent = '已打卡';
    elements.checkinStatus.className = 'status-text checked';
    elements.checkinBtn.disabled = true;
    elements.checkoutBtn.disabled = false;

    // 判断是否迟到
    const hour = now.getHours();
    const minute = now.getMinutes();
    let isLate = false;
    if (hour > 9 || (hour === 9 && minute > 0)) {
        isLate = true;
        elements.checkinStatus.textContent = '迟到';
        elements.checkinStatus.className = 'status-text not-checked';
    }

    // 显示成功弹窗
    elements.modalMessage.textContent = isLate ? '您已迟到，但已完成上班打卡' : '您已成功完成上班打卡';
    elements.modalTime.textContent = timeStr;
    elements.modal.classList.add('active');

    // 添加到历史记录
    addCheckinHistory('checkin', timeStr, isLate ? 'late' : 'normal');
}

// 下班打卡
function handleCheckout() {
    const now = new Date();
    const timeStr = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' });

    appState.checkinStatus.checkedOut = true;
    appState.checkinStatus.checkoutTime = timeStr;

    // 更新UI
    elements.checkoutTime.textContent = timeStr;
    elements.checkoutStatus.textContent = '已打卡';
    elements.checkoutStatus.className = 'status-text checked';
    elements.checkoutBtn.disabled = true;

    // 判断是否早退
    const hour = now.getHours();
    let isEarly = false;
    if (hour < 18) {
        isEarly = true;
        elements.checkoutStatus.textContent = '早退';
        elements.checkoutStatus.className = 'status-text not-checked';
    }

    // 显示成功弹窗
    elements.modalMessage.textContent = isEarly ? '您已早退，但已完成下班打卡' : '您已成功完成下班打卡';
    elements.modalTime.textContent = elements.modalTime.textContent = timeStr;
    elements.modal.classList.add('active');

    // 更新历史记录
    updateCheckinHistory(timeStr, isEarly ? 'early' : 'normal');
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
function handleLeaveSubmit(e) {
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

    const leaveTypeMap = {
        'annual': { name: '年假', key: 'annual' },
        'sick': { name: '病假', key: 'sick' },
        'personal': { name: '事假', key: 'personal' },
        'marriage': { name: '婚假', key: 'marriage' },
        'maternity': { name: '产假', key: 'maternity' },
        'funeral': { name: '丧假', key: 'funeral' }
    };

    const typeInfo = leaveTypeMap[leaveType];
    
    if (leaveType === 'annual' || leaveType === 'sick') {
        if (appState.leaveBalance[leaveType] < days) {
            showToast(`${typeInfo.name}余额不足！当前余额：${appState.leaveBalance[leaveType]}天`);
            return;
        }
        appState.leaveBalance[leaveType] -= days;
        updateLeaveBalanceDisplay();
    } else if (leaveType === 'personal') {
        appState.leaveBalance.personal += days;
        updateLeaveBalanceDisplay();
    }

    const newApplication = {
        id: Date.now(),
        type: typeInfo.name,
        typeKey: typeInfo.key,
        startDate: startDate,
        endDate: endDate,
        days: days,
        reason: reason,
        emergencyContact: emergencyContact,
        status: 'pending',
        isEmergency: isEmergency
    };

    appState.leaveApplications.unshift(newApplication);

    renderLeaveStatus();
    renderRecordList();

    showToast(isEmergency ? '紧急请假申请已提交，请等待审批' : '请假申请已提交，请等待审批');

    elements.leaveForm.reset();
    setDefaultDates();
    document.getElementById('isEmergency').checked = false;
}

function cancelLeaveApplication(applicationId) {
    const app = appState.leaveApplications.find(a => a.id === applicationId);
    
    if (!app) {
        showToast('申请不存在');
        return;
    }
    
    if (app.status !== 'pending') {
        showToast('只能撤销待审批的申请');
        return;
    }
    
    if (app.typeKey === 'annual' || app.typeKey === 'sick') {
        appState.leaveBalance[app.typeKey] += app.days;
        updateLeaveBalanceDisplay();
    } else if (app.typeKey === 'personal') {
        appState.leaveBalance.personal -= app.days;
        if (appState.leaveBalance.personal < 0) {
            appState.leaveBalance.personal = 0;
        }
        updateLeaveBalanceDisplay();
    }
    
    app.status = 'cancelled';
    renderLeaveStatus();
    renderRecordList();
    showToast('申请已撤销，假期余额已恢复');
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
