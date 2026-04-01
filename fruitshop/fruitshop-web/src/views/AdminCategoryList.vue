<template>
  <div class="admin-categories">
    <div class="header-row">
      <h2>分类管理</h2>
      <span class="sub">维护前台展示的商品分类结构</span>
    </div>

    <section class="toolbar">
      <button class="primary-btn" @click="openCreateDialog">新增分类</button>
    </section>

    <section class="content">
      <div v-if="loading" class="state-text">加载中...</div>
      <div v-else-if="error" class="state-text error">{{ error }}</div>

      <div v-else>
        <div v-if="categories.length === 0" class="state-text empty">
          暂无分类，请先新增几条分类～
        </div>

        <div v-else class="table-wrapper">
          <table class="table">
            <thead>
              <tr>
                <th width="60">ID</th>
                <th>名称</th>
                <th width="90">上级ID</th>
                <th width="90">排序值</th>
                <th width="80">状态</th>
                <th width="180">创建时间</th>
                <th width="100">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="c in categories" :key="c.id">
                <td>#{{ c.id }}</td>
                <td>{{ c.name }}</td>
                <td>{{ c.parentId ?? '-' }}</td>
                <td>{{ c.sortOrder }}</td>
                <td>
                  <span class="status-tag" :data-enabled="c.status ? '1' : '0'">
                    {{ c.status ? '启用' : '禁用' }}
                  </span>
                </td>
                <td>{{ formatTime(c.createdAt) }}</td>
                <td>
                  <button class="mini-btn" @click="openEditDialog(c)">编辑</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </section>

    <!-- 新增 / 编辑 分类对话框 -->
    <div v-if="showDialog" class="dialog-mask">
      <div class="dialog">
        <h3>{{ editingId ? '编辑分类' : '新增分类' }}</h3>
        <div class="form">
          <label>
            名称
            <input v-model="form.name" type="text" placeholder="例如：时令鲜果" />
          </label>
          <label>
            上级分类 ID（可为空）
            <input
              v-model.number="form.parentId"
              type="number"
              placeholder="留空表示顶级分类"
            />
          </label>
          <label>
            排序值
            <input v-model.number="form.sortOrder" type="number" />
          </label>
          <label>
            状态
            <select v-model="form.status">
              <option :value="true">启用</option>
              <option :value="false">禁用</option>
            </select>
          </label>
        </div>
        <div class="dialog-actions">
          <button class="primary-btn" @click="submitForm">
            {{ editingId ? '保存修改' : '创建' }}
          </button>
          <button class="plain-btn" @click="closeDialog">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import {
  getAdminCategories,
  createCategory,
  updateCategory,
  type AdminCategory,
  type AdminCategoryRequest,
} from '@/api/adminCategory';

const categories = ref<AdminCategory[]>([]);
const loading = ref(false);
const error = ref('');

const showDialog = ref(false);
const editingId = ref<number | null>(null);
const form = ref<AdminCategoryRequest>({
  parentId: null,
  name: '',
  sortOrder: 0,
  status: true,
});

const formatTime = (t: string) => {
  if (!t) return '';
  return t.replace('T', ' ').slice(0, 19);
};

const loadCategories = async () => {
  loading.value = true;
  error.value = '';
  try {
    const resp = await getAdminCategories();
    if (resp.data.code === 0) {
      categories.value = resp.data.data;
    } else {
      error.value = resp.data.message || '加载失败';
    }
  } catch (e: any) {
    error.value = e?.response?.data?.message || '请求出错';
  } finally {
    loading.value = false;
  }
};

const openCreateDialog = () => {
  editingId.value = null;
  form.value = {
    parentId: null,
    name: '',
    sortOrder: 0,
    status: true,
  };
  showDialog.value = true;
};

const openEditDialog = (c: AdminCategory) => {
  editingId.value = c.id;
  form.value = {
    parentId: c.parentId ?? null,
    name: c.name,
    sortOrder: c.sortOrder,
    status: c.status,
  };
  showDialog.value = true;
};

const closeDialog = () => {
  showDialog.value = false;
};

const submitForm = async () => {
  if (!form.value.name.trim()) {
    alert('分类名称不能为空');
    return;
  }
  if (form.value.parentId === 0) {
    form.value.parentId = null;
  }

  try {
    if (editingId.value) {
      const resp = await updateCategory(editingId.value, form.value);
      if (resp.data.code === 0) {
        alert('修改成功');
      } else {
        alert(resp.data.message || '修改失败');
        return;
      }
    } else {
      const resp = await createCategory(form.value);
      if (resp.data.code === 0) {
        alert('创建成功');
      } else {
        alert(resp.data.message || '创建失败');
        return;
      }
    }
    showDialog.value = false;
    loadCategories();
  } catch (e: any) {
    alert(e?.response?.data?.message || (editingId.value ? '修改失败' : '创建失败'));
  }
};

onMounted(loadCategories);
</script>

<style scoped>
.admin-categories {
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

.toolbar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 10px;
}

.primary-btn {
  padding: 6px 14px;
  border-radius: 8px;
  border: none;
  background: #409eff;
  color: #ffffff;
  font-size: 13px;
  cursor: pointer;
}

/* 内容与表格 */
.content {
  margin-top: 4px;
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

/* 对话框 */
.dialog-mask {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.dialog {
  background: #ffffff;
  padding: 16px 18px 14px;
  border-radius: 12px;
  width: 420px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.25);
}

.dialog h3 {
  margin: 0 0 10px;
  font-size: 15px;
  color: #303133;
}

.form label {
  display: flex;
  flex-direction: column;
  margin-bottom: 8px;
  font-size: 13px;
  color: #606266;
}

.form input,
.form select {
  margin-top: 4px;
  padding: 6px 8px;
  border-radius: 6px;
  border: 1px solid #dcdfe6;
  font-size: 13px;
  outline: none;
}

.dialog-actions {
  margin-top: 10px;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.plain-btn {
  padding: 6px 12px;
  border-radius: 999px;
  border: 1px solid #dcdfe6;
  background: #ffffff;
  font-size: 13px;
  cursor: pointer;
  color: #606266;
}
</style>