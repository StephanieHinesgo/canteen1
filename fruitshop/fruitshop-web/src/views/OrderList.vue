<template>
  <div class="order-page">
    <!-- 顶部 -->
    <header class="header">
      <div class="header-left">
        <button class="plain-btn" @click="goBack">返回</button>
        <span class="title">我的订单</span>
      </div>
      <div class="header-right">
        <button class="plain-btn danger" @click="logout">退出登录</button>
      </div>
    </header>

    <main class="content">
      <div v-if="loading" class="state-text">加载中...</div>
      <div v-else-if="error" class="state-text error">{{ error }}</div>

      <div v-else>
        <div v-if="orders.length === 0" class="state-text empty">
          暂无订单，赶快去下单订餐吧～
        </div>

        <ul v-else class="order-list">
          <li
                  v-for="o in orders"
                  :key="o.id"
                  class="order-item"
                  @click="goDetail(o.id)"
          >
            <div class="order-top">
              <span class="order-no">订单号：{{ o.id }}</span>
              <span class="status-tag" :data-status="o.status">
                {{ statusText(o.status) }}
              </span>
            </div>
            <div class="order-middle">
              <span>下单时间：{{ o.createdAt }}</span>
            </div>
            <div class="order-middle" v-if="o.deliverySlot">
              <span>期望送达时间：{{ o.deliverySlot }}</span>
            </div>
            <div class="order-bottom">
              <span>实付金额：</span>
              <span class="amount">￥{{ o.payAmount.toFixed(2) }}</span>
            </div>
          </li>
        </ul>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref } from 'vue';
  import { useRouter } from 'vue-router';
  import { fetchMyOrders } from '@/api/order';
  import type { OrderSummary } from '@/api/order';
  import { useUserStore } from '@/stores/user';

  const router = useRouter();
  const userStore = useUserStore();

  const orders = ref<OrderSummary[]>([]);
  const loading = ref(false);
  const error = ref('');

  const load = async () => {
    loading.value = true;
    error.value = '';
    try {
      const resp = await fetchMyOrders();
      if (resp.data.code === 0) {
        orders.value = resp.data.data;
      } else {
        error.value = resp.data.message || '加载失败';
      }
    } catch (e: any) {
      error.value = e?.response?.data?.message || '请求出错';
      if (e?.response?.status === 401 || e?.response?.status === 403) {
        userStore.clear();
        router.push('/login');
      }
    } finally {
      loading.value = false;
    }
  };

  const statusText = (s: number) => {
    switch (s) {
      case 0:
        return '待支付';
      case 1:
        return '已支付';
      case 2:
        return '已送出';
      case 3:
        return '已完成';
      case 4:
        return '已取消';
      default:
        return '未知';
    }
  };

  const goBack = () => {
    router.push('/user');
  };

  const logout = () => {
    userStore.clear();
    router.push('/user');
  };

  const goDetail = (id: number) => {
    router.push(`/orders/${id}`);
  };

  onMounted(load);
</script>

<style scoped>
  .order-page {
    min-height: 100vh;
    background: #f5f7fa;
    padding-bottom: 32px;
  }

  .header {
    max-width: 800px;
    margin: 0 auto;
    padding: 14px 16px 8px;
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .header-left {
    display: flex;
    gap: 8px;
    align-items: center;
  }

  .title {
    font-size: 16px;
    color: #303133;
  }

  .header-right {
    display: flex;
    gap: 8px;
  }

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

  .plain-btn.danger {
    border-color: #f56c6c;
    color: #f56c6c;
  }

  .plain-btn.danger:hover {
    background: #fef0f0;
  }

  .content {
    max-width: 800px;
    margin: 0 auto;
    padding: 8px 16px 0;
  }

  .state-text {
    margin: 18px 0;
    text-align: center;
    font-size: 13px;
    color: #909399;
  }

  .state-text.error {
    color: #f56c6c;
  }

  .state-text.empty {
    color: #c0c4cc;
  }

  /* 订单列表 */
  .order-list {
    list-style: none;
    margin: 0;
    padding: 0;
  }

  .order-item {
    padding: 10px 12px;
    border-radius: 10px;
    border: 1px solid #ebeef5;
    background: #ffffff;
    margin-bottom: 8px;
    cursor: pointer;
    box-shadow: 0 4px 10px rgba(0, 0, 0, 0.02);
    transition: box-shadow 0.15s ease, transform 0.1s ease, border-color 0.15s ease;
  }

  .order-item:hover {
    transform: translateY(-2px);
    border-color: #dcdfe6;
    box-shadow: 0 8px 18px rgba(0, 0, 0, 0.06);
  }

  .order-top {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .order-no {
    font-size: 13px;
    color: #606266;
  }

  .status-tag {
    font-size: 12px;
    padding: 2px 8px;
    border-radius: 999px;
    border: 1px solid #dcdfe6;
    color: #606266;
  }

  .status-tag[data-status='0'] {
    border-color: #e6a23c;
    color: #e6a23c;
    background: #fdf6ec;
  }

  .status-tag[data-status='1'],
  .status-tag[data-status='2'] {
    border-color: #409eff;
    color: #409eff;
    background: #ecf5ff;
  }

  .status-tag[data-status='3'] {
    border-color: #67c23a;
    color: #67c23a;
    background: #f0f9eb;
  }

  .status-tag[data-status='4'] {
    border-color: #c0c4cc;
    color: #909399;
    background: #f4f4f5;
  }

  .order-middle {
    margin-top: 4px;
    font-size: 12px;
    color: #909399;
  }

  .order-bottom {
    margin-top: 6px;
    font-size: 13px;
    color: #606266;
  }

  .amount {
    color: #f56c6c;
    font-weight: 600;
  }
</style>