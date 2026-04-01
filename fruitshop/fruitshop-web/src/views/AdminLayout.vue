<template>
  <div class="admin-layout">
    <!-- 顶部栏 -->
    <header class="header">
      <div class="header-left">
        <div class="logo">食</div>
        <div class="title-group">
          <div class="title">校园食堂 · 管理后台</div>
          <div class="subtitle">订餐 · 菜品 · 分类 · 用户 · 评价 一站式管理</div>
        </div>
      </div>
      <div class="header-right">
        <span class="admin-info">
          管理员：{{ userStore.userInfo?.username }}
        </span>
        <button class="plain-btn danger" @click="logout">退出登录</button>
      </div>
    </header>

    <!-- 主体 -->
    <div class="body">
      <!-- 侧边菜单 -->
      <aside class="sidebar">
        <ul>
          <li
                  :class="{ active: isActive('/admin') }"
                  @click="goOrders"
          >
            <span class="icon">📦</span>
            <span>订单管理</span>
          </li>
          <li
                  :class="{ active: isActive('/admin/users') }"
                  @click="goUsers"
          >
            <span class="icon">👤</span>
            <span>用户管理</span>
          </li>
          <li
                  :class="{ active: isActive('/admin/products') }"
                  @click="goProducts"
          >
            <span class="icon">🍱</span>
            <span>菜品管理</span>
          </li>
          <li
                  :class="{ active: isActive('/admin/categories') }"
                  @click="goCategories"
          >
            <span class="icon">📂</span>
            <span>分类管理</span>
          </li>
          <li
                  :class="{ active: isActive('/admin/reviews') }"
                  @click="goReviews"
          >
            <span class="icon">⭐</span>
            <span>评价管理</span>
          </li>
        </ul>
      </aside>

      <!-- 右侧内容区 -->
      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { useRouter, useRoute } from 'vue-router';
  import { useUserStore } from '@/stores/user';

  const router = useRouter();
  const route = useRoute();
  const userStore = useUserStore();

  const isActive = (path: string) => {
    if (path === '/admin') {
      return route.path === '/admin' || route.path.startsWith('/admin/orders');
    }
    return route.path === path || route.path.startsWith(path + '/');
  };

  const goOrders = () => {
    router.push('/admin');
  };

  const goCategories = () => {
    router.push('/admin/categories');
  };

  const goUsers = () => {
    router.push('/admin/users');
  };

  const goProducts = () => {
    router.push('/admin/products');
  };

  const goReviews = () => {
    router.push('/admin/reviews');
  };

  const logout = () => {
    userStore.clear();
    router.push('/user');
  };
</script>

<style scoped>
  .admin-layout {
    height: 100vh;
    display: flex;
    flex-direction: column;
    background: #f5f7fa;
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'PingFang SC',
      'Microsoft YaHei', sans-serif;
  }

  /* 顶部栏 */
  .header {
    height: 60px;
    padding: 0 20px;
    background: #202834;
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: space-between;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.25);
    position: relative;
    z-index: 10;
  }

  .header-left {
    display: flex;
    align-items: center;
  }

  .logo {
    width: 32px;
    height: 32px;
    border-radius: 10px;
    background: linear-gradient(135deg, #ffb347, #ff6b6b);
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 700;
    margin-right: 10px;
  }

  .title-group .title {
    font-size: 16px;
    font-weight: 500;
  }

  .title-group .subtitle {
    font-size: 12px;
    color: #c0c4cc;
    margin-top: 2px;
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 10px;
  }

  .admin-info {
    font-size: 13px;
    color: #e5eaf3;
  }

  /* 顶部按钮 */
  .plain-btn {
    padding: 5px 12px;
    border-radius: 999px;
    border: 1px solid #4c5c6e;
    background: transparent;
    color: #e5eaf3;
    font-size: 13px;
    cursor: pointer;
    transition: all 0.15s ease;
  }

  .plain-btn:hover {
    border-color: #ffb347;
    background: rgba(255, 180, 71, 0.16);
  }

  .plain-btn.danger {
    border-color: #f56c6c;
    color: #fbc4c4;
  }

  .plain-btn.danger:hover {
    background: rgba(245, 108, 108, 0.18);
  }

  /* 主体 */
  .body {
    flex: 1;
    display: flex;
    min-height: 0;
  }

  /* 侧边栏 */
  .sidebar {
    width: 200px;
    background: #ffffff;
    border-right: 1px solid #e4e7ed;
    box-shadow: 2px 0 6px rgba(0, 0, 0, 0.04);
  }

  .sidebar ul {
    list-style: none;
    margin: 0;
    padding: 10px 0;
  }

  .sidebar li {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 10px 16px;
    margin: 0 8px;
    border-radius: 8px;
    cursor: pointer;
    font-size: 14px;
    color: #606266;
    transition: all 0.15s ease;
  }

  .sidebar li .icon {
    width: 18px;
    text-align: center;
  }

  .sidebar li:hover {
    background: #fff3e0;
    color: #ff6b6b;
  }

  .sidebar li.active {
    background: linear-gradient(135deg, #ffb347, #ff6b6b);
    color: #ffffff;
  }

  /* 内容区 */
  .content {
    flex: 1;
    padding: 16px 18px;
    overflow: auto;
    background: #f5f7fa;
  }
</style>