<template>
  <div class="auth-page">
    <div class="auth-bg-decor decor-left"></div>
    <div class="auth-bg-decor decor-right"></div>

    <div class="auth-card">
      <div class="brand">
        <div class="logo">鲜</div>
        <div class="brand-text">
          <h1>鲜果集市</h1>
          <p>新鲜水果 · 轻松到家</p>
        </div>
      </div>

      <div class="tabs">
        <button :class="{ active: mode === 'login' }" @click="switchMode('login')">
          登录
        </button>
        <button :class="{ active: mode === 'register' }" @click="switchMode('register')">
          注册
        </button>
      </div>

      <form class="form" @submit.prevent="handleSubmit">
        <div class="form-item">
          <label>用户名</label>
          <input
            v-model="form.username"
            placeholder="请输入用户名"
            autocomplete="username"
          />
        </div>
        <div class="form-item">
          <label>密码</label>
          <input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            autocomplete="current-password"
          />
          <p class="tip" v-if="mode === 'register'">
            建议不少于 6 位，包含字母和数字
          </p>
        </div>

        <div v-if="error" class="message error">{{ error }}</div>
        <div v-if="success" class="message success">{{ success }}</div>

        <button type="submit" class="primary-btn">
          {{ mode === 'login' ? '登录' : '注册' }}
        </button>

        <div class="helper" v-if="mode === 'login'">
          <span>还没有账号？</span>
          <a href="javascript:;" @click="switchMode('register')">立即注册</a>
        </div>
        <div class="helper" v-else>
          <span>已经有账号？</span>
          <a href="javascript:;" @click="switchMode('login')">去登录</a>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { login, register } from '@/api/auth';
import { useUserStore } from '@/stores/user';

const router = useRouter();
const userStore = useUserStore();

const mode = ref<'login' | 'register'>('login');
const error = ref('');
const success = ref('');

const form = reactive({
  username: '',
  password: '',
});

const switchMode = (m: 'login' | 'register') => {
  mode.value = m;
  error.value = '';
  success.value = '';
};

const handleSubmit = async () => {
  error.value = '';
  success.value = '';

  if (!form.username || !form.password) {
    error.value = '请输入用户名和密码';
    return;
  }

  try {
    if (mode.value === 'register') {
      const resp = await register({ ...form });
      if (resp.data.code !== 0) {
        error.value = resp.data.message || '注册失败';
        return;
      }
      success.value = '注册成功，请使用该账号登录';
      mode.value = 'login';
      return;
    }

    const resp = await login({ ...form });
    if (resp.data.code !== 0) {
      error.value = resp.data.message || '登录失败';
      return;
    }

    const data = resp.data.data;
    userStore.setLoginInfo(data);

    if (data.role === 'ROLE_ADMIN') {
      router.push('/admin');
    } else {
      router.push('/user');
    }
  } catch (e: any) {
    error.value = e?.response?.data?.message || '请求出错，请稍后重试';
  }
};
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  margin: 0;
  padding: 0 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  position: relative;
  overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'PingFang SC',
    'Microsoft YaHei', sans-serif;
}

/* 背景简单装饰圆块 */
.auth-bg-decor {
  position: absolute;
  border-radius: 50%;
  filter: blur(0);
  opacity: 0.18;
  z-index: 0;
}

.decor-left {
  width: 280px;
  height: 280px;
  background: #95d475;
  top: -80px;
  left: -40px;
}

.decor-right {
  width: 320px;
  height: 320px;
  background: #409eff;
  bottom: -120px;
  right: -40px;
}

/* 中间卡片 */
.auth-card {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 380px;
  padding: 28px 26px 24px;
  border-radius: 16px;
  background: #ffffff;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.06);
}

/* 品牌 */
.brand {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.logo {
  width: 38px;
  height: 38px;
  border-radius: 12px;
  background: linear-gradient(135deg, #67c23a, #5cb87a);
  color: #fff;
  font-size: 20px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 10px;
}

.brand-text h1 {
  margin: 0;
  font-size: 19px;
  font-weight: 600;
  color: #303133;
}

.brand-text p {
  margin: 2px 0 0;
  font-size: 12px;
  color: #909399;
}

/* 标签 */
.tabs {
  display: flex;
  gap: 16px;
  margin-bottom: 18px;
  border-bottom: 1px solid #ebeef5;
}

.tabs button {
  border: none;
  background: transparent;
  padding: 8px 0;
  font-size: 14px;
  color: #909399;
  cursor: pointer;
  position: relative;
}

.tabs button.active {
  color: #303133;
  font-weight: 500;
}

.tabs button.active::after {
  content: '';
  position: absolute;
  left: 0;
  bottom: -1px;
  width: 100%;
  height: 2px;
  border-radius: 999px;
  background: #409eff;
}

/* 表单 */
.form {
  margin-top: 6px;
}

.form-item {
  margin-bottom: 16px;
}

label {
  display: block;
  margin-bottom: 6px;
  font-size: 13px;
  color: #606266;
}

input {
  width: 100%;
  padding: 9px 11px;
  border-radius: 8px;
  border: 1px solid #dcdfe6;
  font-size: 14px;
  outline: none;
  box-sizing: border-box;
  background-color: #fdfefe;
  transition: border-color 0.15s ease, box-shadow 0.15s ease, background-color 0.15s ease;
}

input:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.15);
  background-color: #ffffff;
}

.tip {
  margin: 4px 0 0;
  font-size: 12px;
  color: #a0a4ae;
}

/* 提示信息 */
.message {
  padding: 8px 10px;
  border-radius: 6px;
  font-size: 13px;
  margin-bottom: 10px;
}

.message.error {
  background: #fef0f0;
  color: #f56c6c;
  border: 1px solid #fde2e2;
}

.message.success {
  background: #f0f9eb;
  color: #67c23a;
  border: 1px solid #e1f3d8;
}

/* 主按钮 */
.primary-btn {
  width: 100%;
  padding: 9px 0;
  margin-top: 4px;
  border: none;
  border-radius: 999px;
  background: #409eff;
  color: #fff;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.15s ease, box-shadow 0.15s ease, transform 0.1s ease;
  box-shadow: 0 6px 14px rgba(64, 158, 255, 0.25);
}

.primary-btn:hover {
  background: #3a8ee6;
}

.primary-btn:active {
  transform: translateY(1px);
  box-shadow: 0 3px 8px rgba(64, 158, 255, 0.2);
}

/* 底部引导 */
.helper {
  margin-top: 12px;
  font-size: 13px;
  color: #909399;
  text-align: center;
}

.helper a {
  color: #409eff;
  text-decoration: none;
  margin-left: 4px;
}

.helper a:hover {
  text-decoration: underline;
}

/* 小屏优化 */
@media (max-width: 480px) {
  .auth-card {
    padding: 24px 18px 20px;
  }
  .auth-bg-decor {
    display: none;
  }
}
</style>