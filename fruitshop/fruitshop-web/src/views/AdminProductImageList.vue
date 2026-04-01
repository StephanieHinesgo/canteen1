<template>
  <div class="admin-images">
    <div class="header-row">
      <h2>图片管理</h2>
      <span class="sub">当前商品 ID：{{ productId }}</span>
    </div>

    <section class="toolbar">
      <button class="plain-btn" @click="goBack">返回商品列表</button>
      <button class="primary-btn" @click="openCreateDialog">新增图片</button>
    </section>

    <section class="content">
      <div v-if="loading" class="state-text">加载中...</div>
      <div v-else-if="error" class="state-text error">{{ error }}</div>

      <div v-else>
        <div v-if="images.length === 0" class="state-text empty">
          暂无图片，点击右上角「新增图片」添加～
        </div>

        <div v-else class="table-wrapper">
          <table class="table">
            <thead>
              <tr>
                <th width="60">ID</th>
                <th width="120">预览</th>
                <th>URL</th>
                <th width="80">排序值</th>
                <th width="200">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="img in images" :key="img.id">
                <td>#{{ img.id }}</td>
                <td>
                  <img :src="resolveImageUrl(img.url)" alt="" class="thumb" />
                </td>
                <td class="url-cell">{{ img.url }}</td>
                <td>{{ img.sortOrder }}</td>
                <td>
                  <button class="mini-btn" @click="openEditDialog(img)">编辑</button>
                  <button class="mini-btn danger" @click="onDelete(img.id)">删除</button>
                  <button class="mini-btn primary" @click="onSetCover(img.id)">设为封面</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </section>

    <!-- 新增 / 编辑 图片对话框 -->
    <div v-if="showDialog" class="dialog-mask">
      <div class="dialog">
        <h3>{{ editingId ? '编辑图片' : '新增图片' }}</h3>
        <div class="form">
          <label>
            图片 URL
            <input
              v-model="form.url"
              type="text"
              placeholder="例如 apple1.jpg 或 /uploads/apple1.jpg"
            />
          </label>
          <label>
            排序值
            <input v-model.number="form.sortOrder" type="number" />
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
  getImagesByProduct,
  createImage,
  updateImage,
  deleteImage,
  setImageAsCover,
  type AdminProductImage,
  type AdminProductImageRequest,
} from '@/api/adminImage';

const route = useRoute();
const router = useRouter();

const productId = computed(() => Number(route.params.productId));

const images = ref<AdminProductImage[]>([]);
const loading = ref(false);
const error = ref('');

const showDialog = ref(false);
const editingId = ref<number | null>(null);
const form = ref<AdminProductImageRequest>({
  url: '',
  sortOrder: 0,
});

const loadImages = async () => {
  if (!productId.value) return;
  loading.value = true;
  error.value = '';
  try {
    const resp = await getImagesByProduct(productId.value);
    if (resp.data.code === 0) {
      images.value = resp.data.data || [];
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
    url: '',
    sortOrder: 0,
  };
  showDialog.value = true;
};

const openEditDialog = (img: AdminProductImage) => {
  editingId.value = img.id;
  form.value = {
    url: img.url,
    sortOrder: img.sortOrder,
  };
  showDialog.value = true;
};

const closeDialog = () => {
  showDialog.value = false;
};

const normalizeUrl = (input: string): string => {
  let url = input.trim();
  if (!url) return '';
  if (url.startsWith('http://') || url.startsWith('https://')) return url;
  if (url.startsWith('/')) return url;
  return `/uploads/${url}`;
};

const resolveImageUrl = (url: string) => normalizeUrl(url);

const submitForm = async () => {
  const normalized = normalizeUrl(form.value.url);
  if (!normalized) {
    alert('图片 URL 不能为空');
    return;
  }
  if (normalized.length > 1024) {
    alert('图片 URL 太长，请检查是否为正确的路径');
    return;
  }

  form.value.url = normalized;

  try {
    if (editingId.value) {
      const resp = await updateImage(editingId.value, form.value);
      if (resp.data.code === 0) {
        alert('修改成功');
      } else {
        alert(resp.data.message || '修改失败');
        return;
      }
    } else {
      const resp = await createImage(productId.value, form.value);
      if (resp.data.code === 0) {
        alert('创建成功');
      } else {
        alert(resp.data.message || '创建失败');
        return;
      }
    }
    showDialog.value = false;
    loadImages();
  } catch (e: any) {
    alert(e?.response?.data?.message || (editingId.value ? '修改失败' : '创建失败'));
  }
};

const onDelete = async (id: number) => {
  if (!confirm(`确认删除图片 ${id} 吗？`)) return;
  try {
    const resp = await deleteImage(id);
    if (resp.data.code === 0) {
      alert('删除成功');
      loadImages();
    } else {
      alert(resp.data.message || '删除失败');
    }
  } catch (e: any) {
    alert(e?.response?.data?.message || '删除失败');
  }
};

const onSetCover = async (imageId: number) => {
  if (!productId.value) return;
  if (!confirm(`确认将图片 ${imageId} 设为该商品的封面图吗？`)) return;

  try {
    const resp = await setImageAsCover(productId.value, imageId);
    if (resp.data.code === 0) {
      alert('已设为封面');
    } else {
      alert(resp.data.message || '设置封面失败');
    }
  } catch (e: any) {
    alert(e?.response?.data?.message || '设置封面失败');
  }
};

const goBack = () => {
  router.push('/admin/products');
};

onMounted(loadImages);
</script>

<style scoped>
.admin-images {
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

.thumb {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 6px;
}

.url-cell {
  max-width: 320px;
  word-break: break-all;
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
  border-color: #409eff;
  color: #409eff;
}

.mini-btn.danger {
  border-color: #f56c6c;
  color: #f56c6c;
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

.form input {
  margin-top: 4px;
  padding: 6px 8px;
  border-radius: 6px;
  border: 1px solid #dcdfe6;
  font-size: 13px;
}

.dialog-actions {
  margin-top: 10px;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>