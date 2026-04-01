<template>
  <div class="admin-review-page">
    <div class="header-row">
      <h2>评价管理</h2>
      <span class="sub">查看并管理用户对商品的评价内容与展示状态</span>
    </div>

    <!-- 筛选条件 -->
    <div class="filters">
      <input
        v-model="query.productId"
        type="number"
        placeholder="商品 ID"
      />
      <input
        v-model="query.userId"
        type="number"
        placeholder="用户 ID"
      />
      <select v-model.number="query.rating">
        <option :value="0">全部评分</option>
        <option v-for="n in 5" :key="n" :value="n">{{ n }} 星</option>
      </select>
      <select v-model.number="query.status">
        <option :value="-1">全部状态</option>
        <option :value="0">正常</option>
        <option :value="1">隐藏</option>
      </select>
      <button class="search-btn" @click="load(0)">查询</button>
    </div>

    <div v-if="loading" class="state-text">加载中...</div>
    <div v-else-if="error" class="state-text error">{{ error }}</div>

    <div v-else>
      <div v-if="reviews.length === 0" class="state-text empty">
        暂无评价记录
      </div>

      <div v-else class="table-wrapper">
        <table class="table">
          <thead>
            <tr>
              <th width="60">ID</th>
              <th width="160">商品</th>
              <th width="80">用户ID</th>
              <th width="60">评分</th>
              <th>内容</th>
              <th width="80">状态</th>
              <th width="160">时间</th>
              <th width="110">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="r in reviews" :key="r.id">
              <td>#{{ r.id }}</td>
              <td>
                {{ r.productId }}
                <span v-if="r.productName" class="product-name">
                  （{{ r.productName }}）
                </span>
              </td>
              <td>{{ r.userId }}</td>
              <td>{{ r.rating }} 星</td>
              <td class="content-cell">
                <span>{{ r.content || '（无内容）' }}</span>
              </td>
              <td>
                <span
                  class="status-tag"
                  :data-hidden="r.status === 1 ? '1' : '0'"
                >
                  {{ r.status === 0 ? '正常' : '已隐藏' }}
                </span>
              </td>
              <td>{{ formatTime(r.createdAt) }}</td>
              <td>
                <button
                  v-if="r.status === 0"
                  class="mini-btn danger"
                  @click="changeStatus(r, 1)"
                >
                  隐藏
                </button>
                <button
                  v-else
                  class="mini-btn primary"
                  @click="changeStatus(r, 0)"
                >
                  恢复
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
          @click="load(pageInfo.page - 1)"
        >
          上一页
        </button>
        <span class="page-info">
          第 {{ pageInfo.page + 1 }} / {{ pageInfo.totalPages }} 页
        </span>
        <button
          class="page-btn"
          :disabled="pageInfo.page + 1 >= pageInfo.totalPages"
          @click="load(pageInfo.page + 1)"
        >
          下一页
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import {
  fetchAdminReviews,
  updateReviewStatus,
  type AdminReview,
  type ReviewPageResponse,
} from '@/api/adminReview';

const reviews = ref<AdminReview[]>([]);
const loading = ref(false);
const error = ref('');

const pageInfo = ref<ReviewPageResponse>({
  content: [],
  totalElements: 0,
  totalPages: 0,
  page: 0,
  size: 10,
});

const query = ref({
  productId: '' as any,
  userId: '' as any,
  rating: 0,
  status: -1,
});

const buildParams = (page: number) => {
  const params: any = {
    page,
    size: pageInfo.value.size,
  };
  if (query.value.productId) {
    params.productId = Number(query.value.productId);
  }
  if (query.value.userId) {
    params.userId = Number(query.value.userId);
  }
  if (query.value.rating && query.value.rating > 0) {
    params.rating = query.value.rating;
  }
  if (query.value.status !== -1) {
    params.status = query.value.status;
  }
  return params;
};

const load = async (page = 0) => {
  loading.value = true;
  error.value = '';
  try {
    const resp = await fetchAdminReviews(buildParams(page));
    if (resp.data.code === 0) {
      const data = resp.data.data;
      reviews.value = data.content;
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

const changeStatus = async (r: AdminReview, status: number) => {
  const text = status === 1 ? '隐藏' : '恢复';
  if (!confirm(`确认要${text}该条评价吗？`)) return;
  try {
    const resp = await updateReviewStatus(r.id, status);
    if (resp.data.code === 0) {
      alert(`${text}成功`);
      await load(pageInfo.value.page);
    } else {
      alert(resp.data.message || `${text}失败`);
    }
  } catch (e: any) {
    alert(e?.response?.data?.message || `${text}失败`);
  }
};

const formatTime = (t: string) => t.replace('T', ' ').slice(0, 16);

onMounted(() => load(0));
</script>

<style scoped>
.admin-review-page {
  background: #ffffff;
  padding: 16px 18px 18px;
  border-radius: 12px;
  border: 1px solid #ebeef5;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.03);
  max-width: 1000px;
  margin: 0 auto;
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

/* 筛选 */
.filters {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 10px;
}

.filters input,
.filters select {
  padding: 5px 8px;
  border-radius: 6px;
  border: 1px solid #dcdfe6;
  font-size: 13px;
  outline: none;
}

.search-btn {
  padding: 6px 14px;
  border-radius: 8px;
  border: none;
  background: #409eff;
  color: #ffffff;
  font-size: 13px;
  cursor: pointer;
}

/* 状态文本 */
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
  vertical-align: top;
}

.table thead th {
  background: #fafafa;
  color: #909399;
  font-weight: 500;
}

.product-name {
  font-size: 12px;
  color: #909399;
}

.content-cell {
  max-width: 320px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 评价状态标签 */
.status-tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 999px;
  border: 1px solid #dcdfe6;
  font-size: 12px;
}

.status-tag[data-hidden='0'] {
  border-color: #67c23a;
  color: #67c23a;
  background: #f0f9eb;
}

.status-tag[data-hidden='1'] {
  border-color: #f56c6c;
  color: #f56c6c;
  background: #fef0f0;
}

/* 操作按钮 */
.mini-btn {
  padding: 4px 8px;
  border-radius: 999px;
  border: 1px solid #dcdfe6;
  background: #ffffff;
  font-size: 12px;
  cursor: pointer;
  margin-right: 4px;
}

.mini-btn.primary {
  border-color: #67c23a;
  color: #67c23a;
}

.mini-btn.danger {
  border-color: #f56c6c;
  color: #f56c6c;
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