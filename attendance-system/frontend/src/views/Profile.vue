<template>
  <div class="profile-container">
    <el-page-header :content="pageTitle" />
    
    <el-row :gutter="20">
      <!-- 个人信息卡片 -->
      <el-col :span="8">
        <el-card class="info-card" shadow="never">
          <div class="avatar-section">
            <el-avatar :size="100" :src="userStore.userInfo?.avatar">
              {{ userStore.userInfo?.name?.charAt(0) || 'U' }}
            </el-avatar>
            <h2 class="user-name">{{ userStore.userInfo?.name || '未设置' }}</h2>
            <p class="user-department">{{ userStore.userInfo?.department || '未设置' }}</p>
            <el-tag size="small">{{ userStore.userInfo?.position || '员工' }}</el-tag>
          </div>
          
          <el-divider />
          
          <div class="info-list">
            <div class="info-item">
              <span class="info-label">
                <el-icon><User /></el-icon>
                用户名
              </span>
              <span class="info-value">{{ userStore.userInfo?.username || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">
                <el-icon><Message /></el-icon>
                邮箱
              </span>
              <span class="info-value">{{ userStore.userInfo?.email || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">
                <el-icon><Phone /></el-icon>
                电话
              </span>
              <span class="info-value">{{ userStore.userInfo?.phone || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">
                <el-icon><OfficeBuilding /></el-icon>
                所属部门
              </span>
              <span class="info-value">{{ userStore.userInfo?.department || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">
                <el-icon><Suitcase /></el-icon>
                职位
              </span>
              <span class="info-value">{{ userStore.userInfo?.position || '-' }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <!-- 编辑表单和修改密码 -->
      <el-col :span="16">
        <el-tabs v-model="activeTab" class="profile-tabs">
          <el-tab-pane label="编辑资料" name="info">
            <el-card shadow="never">
              <el-form
                ref="profileFormRef"
                :model="profileForm"
                :rules="profileRules"
                label-width="100px"
                label-position="left"
              >
                <el-form-item label="姓名" prop="name">
                  <el-input v-model="profileForm.name" placeholder="请输入姓名" style="width: 300px" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="profileForm.email" placeholder="请输入邮箱" style="width: 300px" />
                </el-form-item>
                <el-form-item label="电话" prop="phone">
                  <el-input v-model="profileForm.phone" placeholder="请输入电话" style="width: 300px" maxlength="11" />
                </el-form-item>
                <el-form-item label="所属部门">
                  <el-input v-model="profileForm.department" disabled style="width: 300px" />
                </el-form-item>
                <el-form-item label="职位">
                  <el-input v-model="profileForm.position" disabled style="width: 300px" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="updateLoading" @click="handleUpdateProfile">
                    保存修改
                  </el-button>
                  <el-button @click="handleResetProfile">重置</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-tab-pane>
          
          <el-tab-pane label="修改密码" name="password">
            <el-card shadow="never">
              <el-form
                ref="passwordFormRef"
                :model="passwordForm"
                :rules="passwordRules"
                label-width="120px"
                label-position="left"
              >
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input
                    v-model="passwordForm.oldPassword"
                    type="password"
                    placeholder="请输入原密码"
                    style="width: 300px"
                    show-password
                  />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input
                    v-model="passwordForm.newPassword"
                    type="password"
                    placeholder="请输入新密码"
                    style="width: 300px"
                    show-password
                  />
                  <p class="form-tip">密码长度为 6-20 位，需包含字母和数字</p>
                </el-form-item>
                <el-form-item label="确认新密码" prop="confirmPassword">
                  <el-input
                    v-model="passwordForm.confirmPassword"
                    type="password"
                    placeholder="请再次输入新密码"
                    style="width: 300px"
                    show-password
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="passwordLoading" @click="handleChangePassword">
                    确认修改
                  </el-button>
                  <el-button @click="handleResetPassword">重置</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-tab-pane>
        </el-tabs>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { employeeApi } from '../api'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'

const pageTitle = '个人中心'
const userStore = useUserStore()

const activeTab = ref('info')
const profileFormRef = ref<FormInstance>()
const passwordFormRef = ref<FormInstance>()
const updateLoading = ref(false)
const passwordLoading = ref(false)

const profileForm = reactive({
  name: '',
  email: '',
  phone: '',
  department: '',
  position: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const profileRules: FormRules = {
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在 2 到 20 个字符之间', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号码', trigger: 'blur' }
  ]
}

const passwordRules: FormRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符之间', trigger: 'blur' },
    { 
      pattern: /^(?=.*[a-zA-Z])(?=.*\d).+$/, 
      message: '密码需包含字母和数字', 
      trigger: 'blur' 
    }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { 
      validator: (_rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const handleUpdateProfile = async () => {
  if (!profileFormRef.value) return
  
  try {
    await profileFormRef.value.validate()
    updateLoading.value = true
    
    await employeeApi.updateProfile({
      name: profileForm.name,
      email: profileForm.email,
      phone: profileForm.phone
    })
    
    if (userStore.userInfo) {
      userStore.userInfo.name = profileForm.name
      userStore.userInfo.email = profileForm.email
      userStore.userInfo.phone = profileForm.phone
    }
    
    ElMessage.success('个人信息更新成功')
  } catch (error) {
    console.error('更新个人信息失败:', error)
  } finally {
    updateLoading.value = false
  }
}

const handleResetProfile = () => {
  loadUserProfile()
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
    passwordLoading.value = true
    
    await employeeApi.changePassword(
      passwordForm.oldPassword,
      passwordForm.newPassword
    )
    
    ElMessage.success('密码修改成功')
    handleResetPassword()
  } catch (error) {
    console.error('修改密码失败:', error)
  } finally {
    passwordLoading.value = false
  }
}

const handleResetPassword = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordFormRef.value?.resetFields()
}

const loadUserProfile = () => {
  if (userStore.userInfo) {
    profileForm.name = userStore.userInfo.name || ''
    profileForm.email = userStore.userInfo.email || ''
    profileForm.phone = userStore.userInfo.phone || ''
    profileForm.department = userStore.userInfo.department || ''
    profileForm.position = userStore.userInfo.position || ''
  }
}

onMounted(() => {
  loadUserProfile()
})
</script>

<style scoped>
.profile-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-card {
  text-align: center;
}

.avatar-section {
  padding: 20px 0;
}

.avatar-section :deep(.el-avatar) {
  font-size: 42px;
  font-weight: 600;
  background: linear-gradient(135deg, #409eff 0%, #36d399 100%);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

.user-name {
  margin: 16px 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.user-department {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #909399;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f5f7fa;
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #909399;
}

.info-label .el-icon {
  font-size: 16px;
}

.info-value {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.profile-tabs :deep(.el-tabs__content) {
  padding: 0;
}

.form-tip {
  margin: 4px 0 0 0;
  font-size: 12px;
  color: #909399;
}
</style>
