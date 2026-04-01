<template>
  <div class="admin-skus">
    <div class="header-row">
      <h2>规格管理</h2>
      <span class="sub">当前商品 ID：{{ productId }}</span>
    </div>

    <section class="toolbar">
      <button class="plain-btn" @click="goBack">返回商品列表</button>
      <button class="primary-btn" @click="openCreateDialog">新增规格</button>
    </section>

    <section class="content">
      <div v-if="loading" class="state-text">加载中...</div>
      <div v-else-if="error" class="state-text error">{{ error }}</div>

      <div v-else>
        <div v-if="skus.length === 0" class="state-text empty">
          暂无规格，点击右上角「新增规格」添加～
        </div>

        <div v-else class="table-wrapper">
          <table class="table">
            <thead>
              <tr>
                <th width="60">ID</th>
                <th>规格名称</th>
                <th width="100">价格</th>
                <th width="80">库存</th>
                <th width="80">状态</th>
                <th width="80">排序值</th>
                <th width="150">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="s in skus" :key="s.id">
                <td>#{{ s.id }}</td>
                <td>{{ s.skuName || '-' }}</td>
                <td>￥{{ s.price.toFixed(2) }}</td>
                <td>{{ s.stock }}</td>
                <td>
                  <span class="status-tag" :data-enabled="s.status ? '1' : '0'">
                    {{ s.status ? '启用' : '禁用' }}
                  </span>
                </td>
                <td>{{ s.sortOrder }}</td>
                <td>
                  <button class="mini-btn" @click="openEditDialog(s)">编辑</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </section>

    <!-- 新增 / 编辑 SKU 对话框 -->
    <div v-if="showDialog" class="dialog-mask">
      <div class="dialog">
        <h3>{{ editingId ? '编辑规格' : '新增规格' }}</h3>
        <div class="form">
          <label>
            规格名称
            <input v-model="form.skuName" type="text" placeholder="例如 500g / 1kg" />
          </label>
          <label>
            价格
            <input v-model.number="form.price" type="number" step="0.01" />
          </label>
          <label>
            库存
            <input v-model.number="form.stock" type="number" />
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
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import {
  getSkusByProduct,
  createSku,
  updateSku,
  type AdminSku,
  type AdminSkuRequest,
} from '@/api/adminSku';

const route = useRoute();
const router = useRouter();

const productId = computed(() => Number(route.params.productId));

const skus = ref<AdminSku[]>([]);
const loading = ref(false);
const error = ref('');

const showDialog = ref(false);
const editingId = ref<number | null>(null);
const form = ref<AdminSkuRequest>({
  skuName: '',
  price: 0,
  stock: 0,
  status: true,
  sortOrder: 0,
});

const loadSkus = async () => {
  if (!productId.value) return;
  loading.value = true;
  error.value = '';
  try {
    const resp = await getSkusByProduct(productId.value);
    if (resp.data.code === 0) {
      skus.value = resp.data.data || [];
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
    skuName: '',
    price: 0,
    stock: 0,
    status: true,
    sortOrder: 0,
  };
  showDialog.value = true;
};

const openEditDialog = (s: AdminSku) => {
  editingId.value = s.id;
  form.value = {
    skuName: s.skuName || '',
    price: s.price,
    stock: s.stock,
    status: s.status,
    sortOrder: s.sortOrder,
  };
  showDialog.value = true;
};

const closeDialog = () => {
  showDialog.value = false;
};

const submitForm = async () => {
  if (!form.value.price || form.value.price <= 0) {
    alert('价格必须大于 0');
    return;
  }
  if (form.value.stock < 0) {
    alert('库存不能为负数');
    return;
  }

  try {
    if (editingId.value) {
      const resp = await updateSku(editingId.value, form.value);
      if (resp.data.code === 0) {
        alert('修改成功');
      } else {
        alert(resp.data.message || '修改失败');
        return;
      }
    } else {
      const resp = await createSku(productId.value, form.value);
      if (resp.data.code === 0) {
        alert('创建成功');
      } else {
        alert(resp.data.message || '创建失败');
        return;
      }
    }
    showDialog.value = false;
    loadSkus();
  } catch (e: any) {
    alert(e?.response?.data?.message || (editingId.value ? '修改失败' : '创建失败'));
  }
};

const goBack = () => {
  router.push('/admin/products');
};

onMounted(loadSkus);
</script>

<style scoped>
.admin-skus {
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
  justify-content: space-between;
  margin-bottom: 10px;
}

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

/* 按钮 */
.plain-btn {
  padding: 6px 12px;
  border-radius: 999px;
  border: 1px solid #dcdfe6;
  background: #ffffff;
  font-size: 13px;
  cursor: pointer;
  color: #606266;
}

.primary-btn {
  padding: 6px 14px;
  border-radius: 999px;
  border: none;
  background: #409eff;
  color: #ffffff;
  font-size: 13px;
  cursor: pointer;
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
  padding: 4px 8px;
  border-radius: 999px;
  border: 1px solid #dcdfe6;
  background: #ffffff;
  font-size: 12px;
  cursor: pointer;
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
</style>