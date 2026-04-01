<template>
  <div class="profile-page">
    <!-- 顶部 -->
    <header class="header">
      <div class="header-left">
        <button class="plain-btn" @click="goBack">返回</button>
        <span class="title">个人中心</span>
      </div>
    </header>

    <main class="content">
      <!-- 基本信息 -->
      <section class="block">
        <div class="block-header">
          <h3>基本信息</h3>
          <p class="block-sub">修改当前登录账号的用户名</p>
        </div>

        <div v-if="userLoading" class="state-text">加载中...</div>
        <div v-else-if="userError" class="state-text error">{{ userError }}</div>
        <div v-else class="card">
          <div class="form-row">
            <label>当前用户名</label>
            <div class="value">{{ currentUsername }}</div>
          </div>
          <div class="form-row">
            <label>新用户名</label>
            <input
              v-model="newUsername"
              placeholder="请输入新的用户名"
            />
          </div>
          <div class="form-row">
            <label></label>
            <button
              class="primary-btn"
              :disabled="savingProfile"
              @click="saveProfile"
            >
              {{ savingProfile ? '保存中...' : '保存用户名' }}
            </button>
          </div>
        </div>
      </section>

      <!-- 修改密码 -->
      <section class="block">
        <div class="block-header">
          <h3>修改密码</h3>
          <p class="block-sub">请妥善保管密码，避免在公共设备上保存密码</p>
        </div>

        <div class="card">
          <div class="form-row">
            <label>原密码</label>
            <input
              v-model="oldPassword"
              type="password"
              placeholder="请输入当前密码"
            />
          </div>
          <div class="form-row">
            <label>新密码</label>
            <input
              v-model="newPassword"
              type="password"
              placeholder="建议不少于 6 位，包含字母和数字"
            />
          </div>
          <div class="form-row">
            <label>确认新密码</label>
            <input
              v-model="confirmPassword"
              type="password"
              placeholder="请再次输入新密码"
            />
          </div>
          <div class="form-row">
            <label></label>
            <button
              class="primary-btn danger"
              :disabled="savingPassword"
              @click="savePassword"
            >
              {{ savingPassword ? '修改中...' : '修改密码' }}
            </button>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { useUserStore } from '@/stores/user';
import { getCurrentUser } from '@/api/auth';
import { updateProfile, changePassword } from '@/api/user';

const router = useRouter();
const userStore = useUserStore();

const currentUsername = ref('');
const newUsername = ref('');

const userLoading = ref(false);
const userError = ref('');
const savingProfile = ref(false);

const oldPassword = ref('');
const newPassword = ref('');
const confirmPassword = ref('');
const savingPassword = ref(false);

const loadUser = async () => {
  userLoading.value = true;
  userError.value = '';
  try {
    const resp = await getCurrentUser();
    if (resp.data.code === 0) {
      currentUsername.value = resp.data.data.username;
      newUsername.value = resp.data.data.username;
    } else {
      userError.value = resp.data.message || '加载用户信息失败';
    }
  } catch (e: any) {
    userError.value = e?.response?.data?.message || '请求出错';
  } finally {
    userLoading.value = false;
  }
};

const saveProfile = async () => {
  if (!newUsername.value.trim()) {
    alert('用户名不能为空');
    return;
  }
  savingProfile.value = true;
  try {
    const resp = await updateProfile({ username: newUsername.value.trim() });
    if (resp.data.code === 0) {
      alert('用户名修改成功，请重新登录或刷新页面');
      if (userStore.userInfo) {
        userStore.userInfo.username = newUsername.value.trim();
      }
      currentUsername.value = newUsername.value.trim();
    } else {
      alert(resp.data.message || '修改失败');
    }
  } catch (e: any) {
    alert(e?.response?.data?.message || '修改失败');
  } finally {
    savingProfile.value = false;
  }
};

const savePassword = async () => {
  if (!oldPassword.value || !newPassword.value || !confirmPassword.value) {
    alert('请填写完整密码信息');
    return;
  }
  if (newPassword.value !== confirmPassword.value) {
    alert('两次输入的新密码不一致');
    return;
  }
  savingPassword.value = true;
  try {
    const resp = await changePassword({
      oldPassword: oldPassword.value,
      newPassword: newPassword.value,
    });
    if (resp.data.code === 0) {
      alert('密码修改成功，请使用新密码重新登录');
      oldPassword.value = '';
      newPassword.value = '';
      confirmPassword.value = '';
      userStore.clear();
      router.push('/login');
    } else {
      alert(resp.data.message || '修改失败');
    }
  } catch (e: any) {
    alert(e?.response?.data?.message || '修改失败');
  } finally {
    savingPassword.value = false;
  }
};

const goBack = () => {
  router.back();
};

onMounted(loadUser);
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 32px;
}

/* 顶部 */
.header {
  max-width: 720px;
  margin: 0 auto;
  padding: 14px 16px 8px;
  display: flex;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.title {
  font-size: 16px;
  color: #303133;
}

/* 顶部按钮 */
.plain-btn {
  padding: 4px 10px;
  font-size: 13px;
  border-radius: 999px;
  border: 1px solid #dcdfe6;
  background: #ffffff;
  color: #606266;
  cursor: pointer;
  transition: all 0.15s ease;
}

.plain-btn:hover {
  border-color: #409eff;
  color: #409eff;
  background: #ecf5ff;
}

/* 内容 */
.content {
  max-width: 720px;
  margin: 0 auto;
  padding: 8px 16px 0;
}

/* 区块 */
.block {
  margin-top: 12px;
}

.block-header h3 {
  margin: 0;
  font-size: 15px;
  color: #303133;
}

.block-sub {
  margin: 3px 0 0;
  font-size: 12px;
  color: #909399;
}

/* 卡片 */
.card {
  margin-top: 8px;
  padding: 14px 16px 10px;
  border-radius: 12px;
  background: #ffffff;
  border: 1px solid #ebeef5;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.03);
}

/* 状态文本 */
.state-text {
  margin-top: 12px;
  font-size: 13px;
  color: #909399;
}

.state-text.error {
  color: #f56c6c;
}

/* 表单行 */
.form-row {
  display: flex;
  align-items: center;
  margin: 8px 0;
}

.form-row label {
  width: 90px;
  font-size: 13px;
  color: #606266;
}

.form-row .value {
  font-size: 14px;
  color: #303133;
}

.form-row input {
  flex: 1;
  max-width: 260px;
  padding: 7px 10px;
  border-radius: 8px;
  border: 1px solid #dcdfe6;
  font-size: 13px;
  outline: none;
  box-sizing: border-box;
  background-color: #fdfefe;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

.form-row input:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.15);
}

/* 按钮 */
.primary-btn {
  padding: 7px 18px;
  border-radius: 999px;
  border: none;
  background: #409eff;
  color: #ffffff;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.15s ease;
  box-shadow: 0 6px 14px rgba(64, 158, 255, 0.25);
}

.primary-btn:hover {
  background: #3a8ee6;
}

.primary-btn:disabled {
  cursor: not-allowed;
  opacity: 0.7;
  box-shadow: none;
}

.primary-btn.danger {
  background: #f56c6c;
  box-shadow: 0 6px 14px rgba(245, 108, 108, 0.25);
}

.primary-btn.danger:hover {
  background: #f4797a;
}

.error {
  color: #f56c6c;
}
</style>