// 应用状态管理
const appState = {
    checkinStatus: {
        checkedIn: false,
        checkedOut: false,
        checkinTime: null,
        checkoutTime: null
    },
    // 假期余额
    leaveBalance: {
        annual: { total: 10, used: 5, remaining: 5 },
        sick: { total: 5, used: 2, remaining: 3 },
        personal: { total: 5, used: 2, remaining: 3 }
    },
    // 请假申请记录
    leaveApplications: [
        {
            id: 1,
            type: 'sick',
            typeName: '病假',
            startDate: '2026-03-15',
            endDate: '2026-03-16',
            days: 2,
            reason: '感冒发烧，需要在家休息',
            emergencyContact: '李四 13800138000',
            isUrgent: false,
            status: 'approved',
            approvalSteps: [
                { step: 'submit', name: '提交申请', status: 'completed', time: '2026-03-14 09:00' },
                { step: 'leader', name: '领导审批', status: 'completed', time: '2026-03-14 10:30' },
                { step: 'hr', name: 'HR备案', status: 'completed', time: '2026-03-14 14:00' }
            ]
        },
        {
            id: 2,
            type: 'personal',
            typeName: '事假',
            startDate: '2026-03-20',
            endDate: '2026-03-20',
            days: 1,
            reason: '处理个人事务',
            emergencyContact: '',
            isUrgent: false,
            status: 'pending',
            approvalSteps: [
                { step: 'submit', name: '提交申请', status: 'completed', time: '2026-03-18 16:00' },
                { step: 'leader', name: '领导审批', status: 'pending', time: null },
                { step: 'hr', name: 'HR备案', status: 'pending', time: null }
            ]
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
    // 假期余额元素
    annualBalance: document.getElementById('annualBalance'),
    sickBalance: document.getElementById('sickBalance'),
    personalBalance: document.getElementById('personalBalance')
};

// 初始化应用
function initApp() {
    setTodayDate();
    bindEvents();
    renderLeaveBalance();
    renderLeaveStatus();
    renderRecordList();
    setDefaultDates();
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

    // 请假类型变化检查余额
    elements.leaveType.addEventListener('change', checkLeaveBalance);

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
    elements.modalTime.textContent = timeStr;
    elements.modal.classList.add('active');

    // 更新历史记录
    updateCheckinHistory(timeStr, isEarly ? 'early' : 'normal');
}

// 关闭弹窗
function closeModal() {
    elements.modal.classList.remove('active');
}

// 渲染假期余额
function renderLeaveBalance() {
    const annualEl = document.querySelector('.balance-card:nth-child(1) .balance-number');
    const sickEl = document.querySelector('.balance-card:nth-child(2) .balance-number');
    const personalEl = document.querySelector('.balance-card:nth-child(3) .balance-number');

    if (annualEl) {
        annualEl.innerHTML = `${appState.leaveBalance.annual.remaining}<span class="balance-unit">天</span>`;
    }
    if (sickEl) {
        sickEl.innerHTML = `${appState.leaveBalance.sick.remaining}<span class="balance-unit">天</span>`;
    }
    if (personalEl) {
        personalEl.innerHTML = `${appState.leaveBalance.personal.remaining}<span class="balance-unit">天</span>`;
    }
}

// 检查假期余额
function checkLeaveBalance() {
    const leaveType = elements.leaveType.value;
    const days = parseInt(elements.leaveDays.value) || 0;

    if (!leaveType || days <= 0) return;

    const balanceMap = {
        'annual': appState.leaveBalance.annual.remaining,
        'sick': appState.leaveBalance.sick.remaining,
        'personal': appState.leaveBalance.personal.remaining
    };

    if (balanceMap[leaveType] !== undefined && days > balanceMap[leaveType]) {
        showToast(`警告：您的${getLeaveTypeName(leaveType)}余额不足，仅剩 ${balanceMap[leaveType]} 天`);
    }
}

// 获取请假类型名称
function getLeaveTypeName(type) {
    const typeMap = {
        'annual': '年假',
        'sick': '病假',
        'personal': '事假',
        'marriage': '婚假',
        'maternity': '产假',
        'funeral': '丧假'
    };
    return typeMap[type] || type;
}

// 计算请假天数
function calculateLeaveDays() {
    const start = new Date(elements.startDate.value);
    const end = new Date(elements.endDate.value);

    if (start && end && end >= start) {
        const diffTime = Math.abs(end - start);
        const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24)) + 1;
        elements.leaveDays.value = diffDays + ' 天';
        checkLeaveBalance();
    } else {
        elements.leaveDays.value = '';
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
    const isUrgent = document.getElementById('urgentLeave')?.checked || false;

    if (!leaveType || !startDate || !endDate || !reason) {
        showToast('请填写完整的请假信息');
        return;
    }

    const days = parseInt(elements.leaveDays.value);

    // 检查假期余额（婚假、产假、丧假不检查余额）
    const balanceMap = {
        'annual': appState.leaveBalance.annual.remaining,
        'sick': appState.leaveBalance.sick.remaining,
        'personal': appState.leaveBalance.personal.remaining
    };

    if (balanceMap[leaveType] !== undefined && days > balanceMap[leaveType]) {
        showToast(`您的${getLeaveTypeName(leaveType)}余额不足，无法提交申请`);
        return;
    }

    const now = new Date();
    const timeStr = now.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    }).replace(/\//g, '-');

    const newApplication = {
        id: Date.now(),
        type: leaveType,
        typeName: getLeaveTypeName(leaveType),
        startDate: startDate,
        endDate: endDate,
        days: days,
        reason: reason,
        emergencyContact: emergencyContact,
        isUrgent: isUrgent,
        status: 'pending',
        approvalSteps: [
            { step: 'submit', name: '提交申请', status: 'completed', time: timeStr },
            { step: 'leader', name: '领导审批', status: 'pending', time: null },
            { step: 'hr', name: 'HR备案', status: 'pending', time: null }
        ]
    };

    // 扣除假期余额
    if (balanceMap[leaveType] !== undefined) {
        appState.leaveBalance[leaveType].used += days;
        appState.leaveBalance[leaveType].remaining -= days;
    }

    appState.leaveApplications.unshift(newApplication);

    renderLeaveBalance();
    renderLeaveStatus();
    renderRecordList();

    showToast(isUrgent ? '紧急请假申请已提交，请事后补交证明材料' : '请假申请已提交，请等待审批');

    elements.leaveForm.reset();
    setDefaultDates();
}

// 撤销请假申请
function cancelLeaveApplication(id) {
    const appIndex = appState.leaveApplications.findIndex(app => app.id === id);
    if (appIndex === -1) return;

    const app = appState.leaveApplications[appIndex];

    // 只有待审批的申请可以撤销
    if (app.status !== 'pending') {
        showToast('该申请已审批，无法撤销');
        return;
    }

    // 恢复假期余额
    const balanceMap = {
        'annual': 'annual',
        'sick': 'sick',
        'personal': 'personal'
    };

    if (balanceMap[app.type]) {
        appState.leaveBalance[balanceMap[app.type]].used -= app.days;
        appState.leaveBalance[balanceMap[app.type]].remaining += app.days;
    }

    // 更新申请状态为已撤销
    appState.leaveApplications[appIndex].status = 'cancelled';
    appState.leaveApplications[appIndex].approvalSteps[0].status = 'completed';
    appState.leaveApplications[appIndex].approvalSteps[1].status = 'cancelled';
    appState.leaveApplications[appIndex].approvalSteps[2].status = 'cancelled';

    renderLeaveBalance();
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

    if (!elements.leaveStatusList) return;

    elements.leaveStatusList.innerHTML = appState.leaveApplications.map(app => {
        const status = statusMap[app.status];
        const canCancel = app.status === 'pending';

        // 构建审批流程显示
        const approvalStepsHtml = app.approvalSteps.map((step, index) => {
            let stepClass = '';
            let stepIcon = '';

            if (step.status === 'completed') {
                stepClass = 'step-completed';
                stepIcon = '✓';
            } else if (step.status === 'pending') {
                stepClass = 'step-pending';
                stepIcon = '○';
            } else if (step.status === 'cancelled') {
                stepClass = 'step-cancelled';
                stepIcon = '×';
            }

            return `
                <div class="approval-step ${stepClass}">
                    <span class="step-icon">${stepIcon}</span>
                    <span class="step-name">${step.name}</span>
                    ${step.time ? `<span class="step-time">${step.time}</span>` : ''}
                </div>
            `;
        }).join('<div class="step-arrow">→</div>');

        return `
            <div class="status-item">
                <div class="status-item-info">
                    <h4>${app.typeName} ${app.isUrgent ? '<span class="urgent-tag">紧急</span>' : ''}</h4>
                    <div class="status-item-meta">
                        <span>📅 ${app.startDate} 至 ${app.endDate}</span>
                        <span>⏱ ${app.days}天</span>
                    </div>
                    <div class="approval-flow">
                        ${approvalStepsHtml}
                    </div>
                </div>
                <div class="status-item-actions">
                    <span class="status-badge ${status.class}">${status.text}</span>
                    ${canCancel ? `<button class="btn-cancel" onclick="cancelLeaveApplication(${app.id})">撤销</button>` : ''}
                </div>
            </div>
        `;
    }).join('');
}

// 渲染历史记录列表
function renderRecordList() {
    const typeFilter = elements.historyType ? elements.historyType.value : 'all';
    let filteredRecords = appState.checkinHistory;

    if (typeFilter !== 'all') {
        filteredRecords = appState.checkinHistory.filter(record => record.type === typeFilter);
    }

    const statusMap = {
        'normal': { text: '正常', class: 'record-checkin' },
        'late': { text: '迟到', class: 'record-late' },
        'early': { text: '早退', class: 'record-early' },
        'approved': { text: '请假', class: 'record-leave' }
    };

    if (!elements.recordList) return;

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
