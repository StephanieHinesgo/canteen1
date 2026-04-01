<template>
  <div class="admin-order-detail" v-if="loaded">
    <div class="header-row">
      <h2>订单详情</h2>
      <span class="sub">查看该订单的金额、期望送达时间与菜品明细</span>
    </div>

    <!-- 基本信息 -->
    <section class="block">
      <div class="block-header">
        <h3>订单信息</h3>
      </div>
      <div class="card">
        <div class="row">
          <label>订单ID</label>
          <div class="value">#{{ detail.id }}</div>
        </div>
        <div class="row">
          <label>订单状态</label>
          <div class="value">
            <span class="status-tag" :data-status="detail.status">
              {{ formatStatus(detail.status) }}
            </span>
          </div>
        </div>
        <div class="row">
          <label>下单时间</label>
          <div class="value">{{ formatTime(detail.createdAt) }}</div>
        </div>
        <div class="row" v-if="detail.deliverySlot">
          <label>期望送达时间</label>
          <div class="value">{{ detail.deliverySlot }}</div>
        </div>
        <div class="row">
          <label>订单金额</label>
          <div class="value">￥{{ detail.totalAmount.toFixed(2) }}</div>
        </div>
        <div class="row">
          <label>实付金额</label>
          <div class="value highlight">￥{{ detail.payAmount.toFixed(2) }}</div>
        </div>
      </div>
    </section>

    <!-- 收货信息 -->
    <section v-if="detail.addressReceiver" class="block">
      <div class="block-header">
        <h3>收货信息</h3>
      </div>
      <div class="card">
        <div class="row">
          <label>收货人</label>
          <div class="value">{{ detail.addressReceiver }}</div>
        </div>
        <div class="row">
          <label>手机号</label>
          <div class="value">{{ detail.addressPhone }}</div>
        </div>
        <div class="row">
          <label>收货地址</label>
          <div class="value">{{ detail.addressFullAddress }}</div>
        </div>
      </div>
    </section>

    <!-- 商品明细 -->
    <section class="block">
      <div class="block-header">
        <h3>菜品明细</h3>
      </div>
      <div class="card">
        <table class="table">
          <thead>
          <tr>
            <th width="90">订单项ID</th>
            <th width="80">菜品ID</th>
            <th>菜品名称</th>
            <th width="140">规格</th>
            <th width="90">单价</th>
            <th width="70">数量</th>
            <th width="100">小计</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="it in detail.items" :key="it.orderItemId">
            <td>{{ it.orderItemId }}</td>
            <td>{{ it.productId }}</td>
            <td>{{ it.productName }}</td>
            <td>{{ it.skuName || '-' }}</td>
            <td>￥{{ it.price.toFixed(2) }}</td>
            <td>{{ it.quantity }}</td>
            <td>￥{{ (it.price * it.quantity).toFixed(2) }}</td>
          </tr>
          <tr v-if="detail.items.length === 0">
            <td colspan="7" class="empty">暂无菜品</td>
          </tr>
          </tbody>
        </table>
      </div>
    </section>

    <div class="actions">
      <button class="plain-btn" @click="goBack">返回订单列表</button>
    </div>
  </div>

  <div v-else class="loading">加载中...</div>
</template>

<script setup lang="ts">
  import { onMounted, ref } from 'vue';
  import { useRoute, useRouter } from 'vue-router';
  import { getAdminOrderDetail, type AdminOrderDetail } from '@/api/adminOrder';

  const route = useRoute();
  const router = useRouter();

  const detail = ref<AdminOrderDetail>({
    id: 0,
    totalAmount: 0,
    payAmount: 0,
    status: 0,
    createdAt: '',
    deliverySlot: null,
    items: [],
    addressReceiver: null,
    addressPhone: null,
    addressFullAddress: null,
  });

  const loaded = ref(false);

  const formatStatus = (s: number) => {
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
        return String(s);
    }
  };

  const formatTime = (t: string) => {
    if (!t) return '';
    return t.replace('T', ' ').slice(0, 19);
  };

  const loadDetail = async () => {
    const id = Number(route.params.id);
    if (!id) {
      alert('订单ID无效');
      router.push('/admin');
      return;
    }

    try {
      const resp = await getAdminOrderDetail(id);
      if (resp.data.code === 0) {
        detail.value = resp.data.data;
      } else {
        alert(resp.data.message || '加载失败');
        router.push('/admin');
      }
    } catch (e: any) {
      alert(e?.response?.data?.message || '请求失败');
      router.push('/admin');
    } finally {
      loaded.value = true;
    }
  };

  const goBack = () => {
    router.push('/admin');
  };

  onMounted(loadDetail);
</script>

<style scoped>
  .admin-order-detail {
    background: #ffffff;
    padding: 16px 18px 18px;
    border-radius: 12px;
    border: 1px solid #ebeef5;
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.03);
  }

  .header-row {
    display: flex;
    align-items: baseline;
    gap: 8px;
    margin-bottom: 10px;
  }

  .header-row h2 {
    margin: 0;
    font-size: 17px;
    color: #303133;
  }

  .header-row .sub {
    font-size: 12px;
    color: #909399;
  }

  /* 区块与卡片 */
  .block {
    margin-top: 10px;
  }

  .block-header h3 {
    margin: 0 0 6px;
    font-size: 15px;
    color: #303133;
  }

  .card {
    padding: 12px 14px 10px;
    border-radius: 12px;
    background: #ffffff;
    border: 1px solid #ebeef5;
  }

  /* 行展示 */
  .row {
    display: flex;
    margin-bottom: 6px;
    font-size: 13px;
  }

  .row label {
    width: 88px;
    color: #909399;
  }

  .row .value {
    flex: 1;
    color: #303133;
  }

  .row .value.highlight {
    color: #f56c6c;
    font-weight: 600;
  }

  /* 状态标签 */
  .status-tag {
    display: inline-block;
    padding: 2px 8px;
    border-radius: 999px;
    border: 1px solid #dcdfe6;
    font-size: 12px;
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

  /* 商品表 */
  .table {
    width: 100%;
    border-collapse: collapse;
    font-size: 13px;
  }

  .table th,
  .table td {
    padding: 7px 6px;
    border-bottom: 1px solid #f2f3f5;
  }

  .table thead th {
    background: #fafafa;
    color: #909399;
    font-weight: 500;
  }

  .empty {
    text-align: center;
    color: #c0c4cc;
    font-size: 13px;
  }

  /* 底部按钮 */
  .actions {
    margin-top: 14px;
    text-align: right;
  }

  .plain-btn {
    padding: 6px 14px;
    border-radius: 999px;
    border: 1px solid #dcdfe6;
    background: #ffffff;
    font-size: 13px;
    color: #606266;
    cursor: pointer;
  }
</style>