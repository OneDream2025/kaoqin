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
            typeCode: 'sick',
            startDate: '2026-03-15',
            endDate: '2026-03-16',
            days: 2,
            reason: '感冒发烧，需要在家休息',
            emergencyContact: '',
            isEmergency: false,
            status: 'hr_recorded',
            currentStep: 3,
            createTime: '2026-03-14 10:30'
        },
        {
            id: 2,
            type: '事假',
            typeCode: 'personal',
            startDate: '2026-03-20',
            endDate: '2026-03-20',
            days: 1,
            reason: '处理个人事务',
            emergencyContact: '',
            isEmergency: false,
            status: 'pending',
            currentStep: 1,
            createTime: '2026-03-18 14:20'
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
    locationText: document.getElementById('locationText'),
    annualBalance: null,
    sickBalance: null,
    personalBalance: null
};

// 初始化应用
function initApp() {
    setTodayDate();
    bindEvents();
    renderLeaveStatus();
    renderRecordList();
    setDefaultDates();
    updateBalanceDisplay();
    initMonthSelector();
}

// 初始化月份选择器
function initMonthSelector() {
    const select = elements.historyMonth;
    const now = new Date();
    select.innerHTML = '';
    
    for (let i = 0; i < 12; i++) {
        const date = new Date(now.getFullYear(), now.getMonth() - i, 1);
        const value = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`;
        const text = `${date.getFullYear()}年${date.getMonth() + 1}月`;
        const option = document.createElement('option');
        option.value = value;
        option.textContent = text;
        select.appendChild(option);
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

// 更新假期余额显示
function updateBalanceDisplay() {
    const balanceCards = document.querySelectorAll('.balance-card');
    if (balanceCards.length >= 3) {
        const annualNum = balanceCards[0].querySelector('.balance-number');
        const sickNum = balanceCards[1].querySelector('.balance-number');
        const personalNum = balanceCards[2].querySelector('.balance-number');
        
        if (annualNum) annualNum.textContent = appState.leaveBalance.annual;
        if (sickNum) sickNum.textContent = appState.leaveBalance.sick;
        if (personalNum) personalNum.textContent = appState.leaveBalance.personal;
    }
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
        if (e.target === elements.modal) {
            closeModal();
        }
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
}

// 上班打卡
function handleCheckin() {
    const now = new Date();
    const timeStr = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' });

    appState.checkinStatus.checkedIn = true;
    appState.checkinStatus.checkinTime = timeStr;

    elements.checkinTime.textContent = timeStr;
    elements.checkinStatus.textContent = '已打卡';
    elements.checkinStatus.className = 'status-text checked';
    elements.checkinBtn.disabled = true;
    elements.checkoutBtn.disabled = false;

    const hour = now.getHours();
    const minute = now.getMinutes();
    let isLate = false;
    if (hour > 9 || (hour === 9 && minute > 0)) {
        isLate = true;
        elements.checkinStatus.textContent = '迟到';
        elements.checkinStatus.className = 'status-text not-checked';
    }

    elements.modalMessage.textContent = isLate ? '您已迟到，但已完成上班打卡' : '您已成功完成上班打卡';
    elements.modalTime.textContent = timeStr;
    elements.modal.classList.add('active');

    addCheckinHistory('checkin', timeStr, isLate ? 'late' : 'normal');
}

// 下班打卡
function handleCheckout() {
    const now = new Date();
    const timeStr = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' });

    appState.checkinStatus.checkedOut = true;
    appState.checkinStatus.checkoutTime = timeStr;

    elements.checkoutTime.textContent = timeStr;
    elements.checkoutStatus.textContent = '已打卡';
    elements.checkoutStatus.className = 'status-text checked';
    elements.checkoutBtn.disabled = true;

    const hour = now.getHours();
    let isEarly = false;
    if (hour < 18) {
        isEarly = true;
        elements.checkoutStatus.textContent = '早退';
        elements.checkoutStatus.className = 'status-text not-checked';
    }

    elements.modalMessage.textContent = isEarly ? '您已早退，但已完成下班打卡' : '您已成功完成下班打卡';
    elements.modalTime.textContent = timeStr;
    elements.modal.classList.add('active');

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
    } else {
        elements.leaveDays.value = '';
    }
}

// 检查假期余额
function checkLeaveBalance(typeCode, days) {
    const balance = appState.leaveBalance[typeCode];
    return balance >= days;
}

// 扣除假期余额
function deductLeaveBalance(typeCode, days) {
    if (appState.leaveBalance.hasOwnProperty(typeCode)) {
        appState.leaveBalance[typeCode] -= days;
        updateBalanceDisplay();
    }
}

// 恢复假期余额
function restoreLeaveBalance(typeCode, days) {
    if (appState.leaveBalance.hasOwnProperty(typeCode)) {
        appState.leaveBalance[typeCode] += days;
        updateBalanceDisplay();
    }
}

// 撤销请假申请
function cancelLeaveApplication(id) {
    const app = appState.leaveApplications.find(a => a.id === id);
    if (app && app.status === 'pending') {
        app.status = 'cancelled';
        app.currentStep = 0;
        restoreLeaveBalance(app.typeCode, app.days);
        renderLeaveStatus();
        renderRecordList();
        showToast('申请已撤销，假期余额已恢复');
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
    const isEmergency = document.getElementById('emergencyLeave') ? document.getElementById('emergencyLeave').checked : false;

    if (!leaveType || !startDate || !endDate || !reason) {
        showToast('请填写完整的请假信息');
        return;
    }

    const daysStr = elements.leaveDays.value.replace('天', '').trim();
    const days = parseInt(daysStr) || 1;

    if (['annual', 'sick', 'personal'].includes(leaveType)) {
        if (!checkLeaveBalance(leaveType, days)) {
            const typeNames = { annual: '年假', sick: '病假', personal: '事假' };
            showToast(`${typeNames[leaveType]}余额不足，请调整请假天数`);
            return;
        }
        deductLeaveBalance(leaveType, days);
    }

    const leaveTypeMap = {
        'annual': '年假',
        'sick': '病假',
        'personal': '事假',
        'marriage': '婚假',
        'maternity': '产假',
        'funeral': '丧假'
    };

    const now = new Date();
    const createTime = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')} ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;

    const newApplication = {
        id: Date.now(),
        type: leaveTypeMap[leaveType],
        typeCode: leaveType,
        startDate: startDate,
        endDate: endDate,
        days: days,
        reason: reason,
        emergencyContact: emergencyContact,
        isEmergency: isEmergency,
        status: 'pending',
        currentStep: 1,
        createTime: createTime
    };

    appState.leaveApplications.unshift(newApplication);

    renderLeaveStatus();
    renderRecordList();

    showToast('请假申请已提交，请等待审批');

    elements.leaveForm.reset();
    setDefaultDates();
}

// 渲染审批步骤
function renderApprovalSteps(currentStep, isEmergency) {
    const steps = [
        { num: 1, text: '提交申请' },
        { num: 2, text: '领导审批' },
        { num: 3, text: 'HR备案' }
    ];

    return `
        <div class="approval-steps" style="display: flex; gap: 8px; margin-top: 8px;">
            ${steps.map(step => `
                <div class="step ${step.num <= currentStep ? 'active' : ''}" 
                     style="width: 24px; height: 24px; border-radius: 50%; background: ${step.num <= currentStep ? '#667eea' : '#e2e8f0'}; color: ${step.num <= currentStep ? 'white' : '#999'}; display: flex; align-items: center; justify-content: center; font-size: 12px; font-weight: 600;">
                    ${step.num}
                </div>
            `).join('')}
        </div>
        ${isEmergency ? '<span style="color: #e53e3e; font-size: 12px; margin-top: 4px;">⚠️ 紧急请假</span>' : ''}
    `;
}

// 渲染请假状态列表
function renderLeaveStatus() {
    const statusMap = {
        'pending': { text: '待审批', class: 'status-pending' },
        'approved': { text: '已批准', class: 'status-approved' },
        'rejected': { text: '已拒绝', class: 'status-rejected' },
        'cancelled': { text: '已撤销', class: 'status-cancelled' },
        'hr_recorded': { text: '已备案', class: 'status-approved' }
    };

    elements.leaveStatusList.innerHTML = appState.leaveApplications.map(app => `
        <div class="status-item">
            <div class="status-item-info">
                <h4>${app.type}${app.isEmergency ? ' <span style="color: #e53e3e; font-size: 12px;">(紧急)</span>' : ''}</h4>
                <div class="status-item-meta">
                    <span>📅 ${app.startDate} 至 ${app.endDate}</span>
                    <span>⏱ ${app.days}天</span>
                    <span>📝 提交时间: ${app.createTime}</span>
                </div>
                ${renderApprovalSteps(app.currentStep, app.isEmergency)}
            </div>
            <div style="display: flex; align-items: center; gap: 10px;">
                <span class="status-badge ${statusMap[app.status].class}">
                    ${statusMap[app.status].text}
                </span>
                ${app.status === 'pending' ? `
                    <button onclick="cancelLeaveApplication(${app.id})" 
                            style="padding: 4px 12px; background: #fed7d7; color: #742a2a; border: none; border-radius: 6px; cursor: pointer; font-size: 12px;">
                        撤销
                    </button>
                ` : ''}
            </div>
        </div>
    `).join('');
}

// 渲染历史记录列表
function renderRecordList() {
    const typeFilter = elements.historyType.value;
    const monthFilter = elements.historyMonth.value;
    let filteredRecords = appState.checkinHistory;

    if (typeFilter !== 'all') {
        filteredRecords = appState.checkinHistory.filter(record => record.type === typeFilter);
    }

    if (monthFilter) {
        filteredRecords = filteredRecords.filter(record => 
            record.date && record.date.startsWith(monthFilter)
        );
    }

    const statusMap = {
        'normal': { text: '正常', class: 'record-checkin' },
        'late': { text: '迟到', class: '' },
        'early': { text: '早退', class: '' },
        'approved': { text: '请假', class: 'record-leave' }
    };

    if (filteredRecords.length === 0) {
        elements.recordList.innerHTML = '<div style="text-align: center; padding: 40px; color: #718096;">暂无记录</div>';
        return;
    }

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
