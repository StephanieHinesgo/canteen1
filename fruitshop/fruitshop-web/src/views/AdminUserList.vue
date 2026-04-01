<template>
  <div class="admin-users">
    <div class="header-row">
      <h2>用户管理</h2>
      <span class="sub">查看并管理平台用户的角色与启用状态</span>
    </div>

    <!-- 筛选区域 -->
    <section class="filters">
      <div class="filter-group">
        <span class="label">角色</span>
        <select v-model="role" @change="loadUsers(0)">
          <option value="">全部</option>
          <option value="ROLE_USER">普通用户</option>
          <option value="ROLE_ADMIN">管理员</option>
        </select>
      </div>

      <div class="filter-group">
        <span class="label">状态</span>
        <select v-model="statusStr" @change="loadUsers(0)">
          <option value="">全部</option>
          <option value="true">启用</option>
          <option value="false">禁用</option>
        </select>
      </div>

      <button class="search-btn" @click="loadUsers(0)">刷新</button>
    </section>

    <section class="content">
      <div v-if="loading" class="state-text">加载中...</div>
      <div v-else-if="error" class="state-text error">{{ error }}</div>

      <div v-else>
        <div v-if="users.length === 0" class="state-text empty">
          暂无用户数据
        </div>

        <div v-else class="table-wrapper">
          <table class="table">
            <thead>
              <tr>
                <th width="70">ID</th>
                <th>用户名</th>
                <th width="110">角色</th>
                <th width="80">状态</th>
                <th width="180">注册时间</th>
                <th width="140">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="u in users" :key="u.id">
                <td>#{{ u.id }}</td>
                <td>{{ u.username }}</td>
                <td>{{ formatRole(u.role) }}</td>
                <td>
                  <span
                    class="status-tag"
                    :data-enabled="u.status ? '1' : '0'"
                  >
                    {{ u.status ? '启用' : '禁用' }}
                  </span>
                </td>
                <td>{{ formatTime(u.createdAt) }}</td>
                <td>
                  <button
                    v-if="!u.status"
                    class="mini-btn primary"
                    @click="onEnable(u.id)"
                  >
                    启用
                  </button>
                  <button
                    v-else
                    class="mini-btn danger"
                    @click="onDisable(u.id)"
                  >
                    禁用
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
import { getAdminUsers, enableUser, disableUser, type AdminUser } from '@/api/adminUser';
import type { PageResponse } from '@/api/product';

const users = ref<AdminUser[]>([]);
const loading = ref(false);
const error = ref('');

const role = ref<string>('ROLE_USER'); // 默认看普通用户
const statusStr = ref<string>(''); // '' | 'true' | 'false'

const pageInfo = ref<PageResponse<AdminUser>>({
  content: [],
  totalElements: 0,
  totalPages: 0,
  page: 0,
  size: 10,
});

const formatRole = (r: string) => {
  switch (r) {
    case 'ROLE_ADMIN':
      return '管理员';
    case 'ROLE_USER':
      return '普通用户';
    default:
      return r;
  }
};

const formatTime = (t: string) => {
  if (!t) return '';
  return t.replace('T', ' ').slice(0, 19);
};

const loadUsers = async (page = 0) => {
  loading.value = true;
  error.value = '';
  try {
    const params: any = {
      page,
      size: pageInfo.value.size,
    };
    if (role.value) params.role = role.value;
    if (statusStr.value === 'true') params.status = true;
    if (statusStr.value === 'false') params.status = false;

    const resp = await getAdminUsers(params);
    if (resp.data.code === 0) {
      const data = resp.data.data;
      users.value = data.content;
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
  loadUsers(page);
};

const onEnable = async (id: number) => {
  if (!confirm(`确认启用用户 ${id} 吗？`)) return;
  try {
    const resp = await enableUser(id);
    if (resp.data.code === 0) {
      alert('启用成功');
      loadUsers(pageInfo.value.page);
    } else {
      alert(resp.data.message || '启用失败');
    }
  } catch (e: any) {
    alert(e?.response?.data?.message || '启用失败');
  }
};

const onDisable = async (id: number) => {
  if (!confirm(`确认禁用用户 ${id} 吗？`)) return;
  try {
    const resp = await disableUser(id);
    if (resp.data.code === 0) {
      alert('禁用成功');
      loadUsers(pageInfo.value.page);
    } else {
      alert(resp.data.message || '禁用失败');
    }
  } catch (e: any) {
    alert(e?.response?.data?.message || '禁用失败');
  }
};

onMounted(() => {
  loadUsers(0);
});
</script>

<style scoped>
.admin-users {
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

.search-btn {
  padding: 6px 14px;
  border-radius: 8px;
  border: none;
  background: #409eff;
  color: #ffffff;
  cursor: pointer;
  font-size: 13px;
}

/* 内容与表格 */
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
  color: #f56c6c;
}

.state-text.empty {
  color: #c0c4cc;
}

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
}

.status-tag[data-enabled='1'] {
  border-color: #67c23a;
  color: #67c23a;
  background: #f0f9eb;
}

.status-tag[data-enabled='0'] {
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