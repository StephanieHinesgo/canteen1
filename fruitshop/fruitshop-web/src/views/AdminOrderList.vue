<template>
  <div class="admin-orders">
    <div class="header-row">
      <h2>订单管理</h2>
      <span class="sub">查看并管理学生订餐订单的支付与送出情况</span>
    </div>

    <!-- 筛选区域 -->
    <section class="filters">
      <div class="filter-group">
        <span class="label">状态</span>
        <select v-model="status" @change="loadOrders(0)">
          <option value="">全部</option>
          <option value="PENDING_PAYMENT">待支付</option>
          <option value="PAID">已支付</option>
          <option value="SHIPPED">已送出</option>
          <option value="COMPLETED">已完成</option>
          <option value="CANCELLED">已取消</option>
        </select>
      </div>

      <div class="filter-group keyword-group">
        <span class="label">关键词</span>
        <input
                v-model="keyword"
                class="keyword-input"
                placeholder="按用户名或订单号搜索"
                @keyup.enter="loadOrders(0)"
        />
      </div>

      <button class="search-btn" @click="loadOrders(0)">搜索</button>
    </section>

    <section class="content">
      <div v-if="loading" class="state-text">加载中...</div>
      <div v-else-if="error" class="state-text error">{{ error }}</div>

      <div v-else>
        <div v-if="orders.length === 0" class="state-text empty">
          暂无订单记录
        </div>

        <div v-else class="table-wrapper">
          <table class="table">
            <thead>
            <tr>
              <th width="80">订单ID</th>
              <th width="120">用户</th>
              <th width="120">金额</th>
              <th width="160">期望送达时间</th>
              <th width="120">状态</th>
              <th>下单时间</th>
              <th width="160">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="o in orders" :key="o.id">
              <td>#{{ o.id }}</td>
              <td>{{ o.username }}</td>
              <td>￥{{ o.totalAmount.toFixed(2) }}</td>
              <td>{{ o.deliverySlot || '-' }}</td>
              <td>
                  <span class="status-tag" :data-status="o.status">
                    {{ formatStatus(o.status) }}
                  </span>
              </td>
              <td>{{ o.createdAt?.replace('T', ' ').slice(0, 16) }}</td>
              <td>
                <button class="mini-btn" @click="viewDetail(o.id)">
                  详情
                </button>
                <button
                        v-if="o.status === 1"
                        class="mini-btn primary"
                        @click="ship(o.id)"
                >
                  标记已送出
                </button>
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <div class="pagination" v-if="pageInfo.totalPages > 1">
          <button
                  class="page-btn"
                  :disabled="pageInfo.page === 0"
                  @click="changePage(pageInfo.page - 1)"
          >
            上一页
          </button>
          <span class="page-info">
            第 {{ pageInfo.page + 1 }} / {{ pageInfo.totalPages }} 页
          </span>
          <button
                  class="page-btn"
                  :disabled="pageInfo.page + 1 >= pageInfo.totalPages"
                  @click="changePage(pageInfo.page + 1)"
          >
            下一页
          </button>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue';
  import { useRouter } from 'vue-router';
  import { getAdminOrders, shipOrder } from '@/api/adminOrder';
  import type { PageResponse } from '@/api/product';

  interface AdminOrder {
    id: number;
    userId: number;
    username: string;
    totalAmount: number;
    payAmount: number;
    status: number;
    createdAt: string;
    deliverySlot?: string | null;
  }

  const router = useRouter();

  const orders = ref<AdminOrder[]>([]);
  const loading = ref(false);
  const error = ref('');

  const status = ref<string>('');
  const keyword = ref<string>('');

  const pageInfo = ref<PageResponse<AdminOrder>>({
    content: [],
    totalElements: 0,
    totalPages: 0,
    page: 0,
    size: 10,
  });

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

  const loadOrders = async (page = 0) => {
    loading.value = true;
    error.value = '';
    try {
      const params: any = {
        page,
        size: pageInfo.value.size,
      };
      if (status.value) params.status = status.value;
      if (keyword.value.trim()) params.keyword = keyword.value.trim();

      const resp = await getAdminOrders(params);
      if (resp.data.code === 0) {
        const data = resp.data.data;
        orders.value = data.content;
        pageInfo.value = data;
      } else {
        error.value = resp.data.message || '加载失败';
      }
    } catch (e: any) {
      error.value = e?.response?.data?.message || '请求出错';
    } finally {
      loading.value = false;
    }
  };

  const changePage = (page: number) => {
    loadOrders(page);
  };

  const viewDetail = (id: number) => {
    router.push(`/admin/orders/${id}`);
  };

  const ship = async (id: number) => {
    if (!confirm(`确认要把订单 ${id} 标记为“已送出”吗？`)) return;
    try {
      const resp = await shipOrder(id);
      if (resp.data.code === 0) {
        alert('操作成功');
        loadOrders(pageInfo.value.page);
      } else {
        alert(resp.data.message || '操作失败');
      }
    } catch (e: any) {
      alert(e?.response?.data?.message || '操作失败');
    }
  };

  onMounted(() => {
    loadOrders(0);
  });
</script>

<style scoped>
  .admin-orders {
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

  /* 筛选器 */
  .filters {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    align-items: center;
    padding: 8px 10px;
    border-radius: 10px;
    background: #f5f7fa;
    margin-bottom: 10px;
  }

  .filter-group {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
  }

  .label {
    color: #606266;
  }

  .filters select {
    height: 30px;
    padding: 0 6px;
    border-radius: 6px;
    border: 1px solid #dcdfe6;
    font-size: 13px;
    outline: none;
  }

  .keyword-group {
    flex: 1;
  }

  .keyword-input {
    flex: 1;
    min-width: 160px;
    height: 30px;
    border-radius: 6px;
    border: 1px solid #dcdfe6;
    padding: 0 8px;
    font-size: 13px;
    outline: none;
  }

  .search-btn {
    padding: 6px 14px;
    border-radius: 8px;
    border: none;
    background: #409eff;
    color: #ffffff;
    cursor: pointer;
    font-size: 13px;
  }

  /* 内容状态 */
  .content {
    margin-top: 6px;
  }

  .state-text {
    margin: 18px 0;
    text-align: center;
    font-size: 13px;
    color: #909399;
  }

  .state-text.error {
    color: #f56c23;
  }

  .state-text.empty {
    color: #c0c4cc;
  }

  /* 表格 */
  .table-wrapper {
    border-radius: 10px;
    border: 1px solid #ebeef5;
    overflow: hidden;
  }

  .table {
    width: 100%;
    border-collapse: collapse;
    font-size: 13px;
  }

  .table th,
  .table td {
    padding: 8px 8px;
    border-bottom: 1px solid #f2f3f5;
  }

  .table thead th {
    background: #fafafa;
    color: #909399;
    font-weight: 500;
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

  /* 操作按钮 */
  .mini-btn {
    padding: 4px 10px;
    border-radius: 999px;
    border: 1px solid #dcdfe6;
    background: #ffffff;
    font-size: 12px;
    cursor: pointer;
    margin-right: 6px;
  }

  .mini-btn.primary {
    border-color: #409eff;
    color: #409eff;
  }

  /* 分页 */
  .pagination {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 12px;
    margin-top: 12px;
  }

  .page-btn {
    padding: 4px 10px;
    border-radius: 6px;
    border: 1px solid #dcdfe6;
    background: #ffffff;
    font-size: 13px;
    cursor: pointer;
  }

  .page-btn:disabled {
    cursor: not-allowed;
    color: #c0c4cc;
  }

  .page-info {
    font-size: 13px;
    color: #909399;
  }
</style>