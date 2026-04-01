<template>
  <div class="admin-products">
    <div class="header-row">
      <h2>商品管理</h2>
      <span class="sub">维护商品信息、上下架状态以及规格和图片</span>
    </div>

    <!-- 筛选 -->
    <section class="filters">
      <input
              v-model="keyword"
              class="search-input"
              placeholder="搜索商品名称"
              @keyup.enter="loadProducts(0)"
      />

      <div class="filter-group">
        <span class="label">状态</span>
        <select v-model="statusStr" @change="loadProducts(0)">
          <option value="">全部</option>
          <option value="true">上架</option>
          <option value="false">下架</option>
        </select>
      </div>

      <button class="search-btn" @click="loadProducts(0)">搜索</button>
      <button class="primary-btn" @click="openCreateDialog">新增商品</button>
    </section>

    <!-- 列表 -->
    <section class="content">
      <div v-if="loading" class="state-text">加载中...</div>
      <div v-else-if="error" class="state-text error">{{ error }}</div>

      <div v-else>
        <div v-if="products.length === 0" class="state-text empty">
          暂无商品数据
        </div>

        <div v-else class="table-wrapper">
          <table class="table">
            <thead>
            <tr>
              <th width="60">ID</th>
              <th width="80">封面</th>
              <th>名称</th>
              <th width="100">价格</th>
              <th width="80">状态</th>
              <th width="80">分类ID</th>
              <th width="180">创建时间</th>
              <th width="210">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="p in products" :key="p.id">
              <td>#{{ p.id }}</td>
              <td>
                <div class="cover-cell">
                  <img
                          v-if="p.coverUrl"
                          :src="p.coverUrl"
                          :alt="p.name"
                          class="thumb"
                  />
                  <span v-else class="no-thumb">暂无</span>
                </div>
              </td>
              <td>{{ p.name }}</td>
              <td>￥{{ p.price.toFixed(2) }}</td>
              <td>
                  <span class="status-tag" :data-enabled="p.status ? '1' : '0'">
                    {{ p.status ? '上架' : '下架' }}
                  </span>
              </td>
              <td>{{ p.categoryId }}</td>
              <td>{{ formatTime(p.createdAt) }}</td>
              <td>
                <button class="mini-btn" @click="openEditDialog(p)">编辑</button>
                <button class="mini-btn" @click="goSkuPage(p.id)">规格</button>
                <button class="mini-btn" @click="goImagePage(p.id)">图片</button>
                <button
                        v-if="!p.status"
                        class="mini-btn primary"
                        @click="onEnable(p.id)"
                >
                  上架
                </button>
                <button
                        v-else
                        class="mini-btn danger"
                        @click="onDisable(p.id)"
                >
                  下架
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

    <!-- 新增 / 编辑商品对话框（不再显示状态选择，新增默认下架） -->
    <div v-if="showDialog" class="dialog-mask">
      <div class="dialog">
        <h3>{{ editingId ? '编辑商品' : '新增商品' }}</h3>
        <div class="form">
          <label>
            分类 ID
            <input v-model.number="form.categoryId" type="number" />
          </label>
          <label>
            名称
            <input v-model="form.name" type="text" />
          </label>
          <label>
            描述
            <textarea v-model="form.description" rows="3" />
          </label>
          <label>
            价格
            <input v-model.number="form.price" type="number" step="0.01" />
          </label>
          <label>
            封面 URL
            <input
                    v-model="form.coverUrl"
                    type="text"
                    placeholder="可留空，由图片管理设置封面"
            />
          </label>
          <!-- 状态不在表单里展示，由新增默认下架 + 列表按钮控制 -->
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
  import { useRouter } from 'vue-router';
  import {
    getAdminProducts,
    enableProduct,
    disableProduct,
    createProduct,
    updateProduct,
    type AdminProduct,
    type AdminProductRequest,
  } from '@/api/adminProduct';
  import type { PageResponse } from '@/api/product';

  const router = useRouter();

  const products = ref<AdminProduct[]>([]);
  const loading = ref(false);
  const error = ref('');

  const keyword = ref('');
  const statusStr = ref(''); // '' | 'true' | 'false'

  const pageInfo = ref<PageResponse<AdminProduct>>({
    content: [],
    totalElements: 0,
    totalPages: 0,
    page: 0,
    size: 10,
  });

  const formatTime = (t: string) => {
    if (!t) return '';
    return t.replace('T', ' ').slice(0, 19);
  };

  const loadProducts = async (page = 0) => {
    loading.value = true;
    error.value = '';
    try {
      const params: any = {
        page,
        size: pageInfo.value.size,
      };
      if (keyword.value.trim()) {
        params.keyword = keyword.value.trim();
      }
      if (statusStr.value === 'true') params.status = true;
      if (statusStr.value === 'false') params.status = false;

      const resp = await getAdminProducts(params);
      if (resp.data.code === 0) {
        const data = resp.data.data;
        products.value = data.content;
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
    loadProducts(page);
  };

  const onEnable = async (id: number) => {
    if (!confirm(`确认上架商品 ${id} 吗？`)) return;
    try {
      const resp = await enableProduct(id);
      if (resp.data.code === 0) {
        alert('上架成功');
        loadProducts(pageInfo.value.page);
      } else {
        alert(resp.data.message || '上架失败');
      }
    } catch (e: any) {
      alert(e?.response?.data?.message || '上架失败');
    }
  };

  const onDisable = async (id: number) => {
    if (!confirm(`确认下架商品 ${id} 吗？`)) return;
    try {
      const resp = await disableProduct(id);
      if (resp.data.code === 0) {
        alert('下架成功');
        loadProducts(pageInfo.value.page);
      } else {
        alert(resp.data.message || '下架失败');
      }
    } catch (e: any) {
      alert(e?.response?.data?.message || '下架失败');
    }
  };

  /* 新增 / 编辑对话框：保留 status 字段用于传给后端，但不在 UI 中展示 */
  const showDialog = ref(false);
  const editingId = ref<number | null>(null);
  const form = ref<AdminProductRequest>({
    categoryId: 0,
    name: '',
    description: '',
    price: 0,
    status: false, // 新增默认下架
    coverUrl: '',
  });

  const openCreateDialog = () => {
    editingId.value = null;
    form.value = {
      categoryId: 0,
      name: '',
      description: '',
      price: 0,
      status: false, // 新增默认下架
      coverUrl: '',
    };
    showDialog.value = true;
  };

  const openEditDialog = (p: AdminProduct) => {
    editingId.value = p.id;
    form.value = {
      categoryId: p.categoryId,
      name: p.name,
      description: p.description,
      price: p.price,
      status: p.status, // 保持原状态
      coverUrl: p.coverUrl ?? '',
    };
    showDialog.value = true;
  };

  const closeDialog = () => {
    showDialog.value = false;
  };

  const submitForm = async () => {
    if (!form.value.name.trim()) {
      alert('商品名称不能为空');
      return;
    }
    if (!form.value.categoryId) {
      alert('分类 ID 不能为空');
      return;
    }
    if (!form.value.price || form.value.price <= 0) {
      alert('价格必须大于 0');
      return;
    }

    try {
      if (editingId.value) {
        const resp = await updateProduct(editingId.value, form.value);
        if (resp.data.code === 0) {
          alert('修改成功');
        } else {
          alert(resp.data.message || '修改失败');
          return;
        }
      } else {
        const resp = await createProduct(form.value);
        if (resp.data.code === 0) {
          alert('创建成功');
        } else {
          alert(resp.data.message || '创建失败');
          return;
        }
      }
      showDialog.value = false;
      loadProducts(pageInfo.value.page);
    } catch (e: any) {
      alert(e?.response?.data?.message || (editingId.value ? '修改失败' : '创建失败'));
    }
  };

  /* 跳转规格 / 图片管理 */
  const goSkuPage = (productId: number) => {
    router.push(`/admin/products/${productId}/skus`);
  };

  const goImagePage = (productId: number) => {
    router.push(`/admin/products/${productId}/images`);
  };

  onMounted(() => {
    loadProducts(0);
  });
</script>

<style scoped>
  .admin-products {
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

  /* 筛选 */
  .filters {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 10px;
  }

  .search-input {
    flex: 1;
    padding: 6px 8px;
    border-radius: 6px;
    border: 1px solid #dcdfe6;
    font-size: 13px;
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
    background: #909399;
    color: #ffffff;
    font-size: 13px;
    cursor: pointer;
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

  /* 内容和表格 */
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

  .cover-cell {
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .thumb {
    width: 60px;
    height: 60px;
    object-fit: cover;
    border-radius: 6px;
  }

  .no-thumb {
    font-size: 12px;
    color: #c0c4cc;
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
  .form textarea,
  .form select {
    margin-top: 4px;
    padding: 6px 8px;
    border-radius: 6px;
    border: 1px solid #dcdfe6;
    font-size: 13px;
    outline: none;
    box-sizing: border-box;
  }

  .dialog-actions {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
    margin-top: 10px;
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