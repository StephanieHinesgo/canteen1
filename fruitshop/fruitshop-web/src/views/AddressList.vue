<template>
  <div class="address-page">
    <header class="header">
      <div class="header-left">
        <button class="plain-btn" @click="goBack">返回</button>
        <span class="title">我的收货地址</span>
      </div>
      <div class="header-right">
        <button class="plain-btn danger" @click="logout">退出登录</button>
      </div>
    </header>

    <main class="content">
      <div class="toolbar">
        <button class="primary-btn" @click="openCreate">新增地址</button>
      </div>

      <div v-if="loading" class="state-text">加载中...</div>
      <div v-else-if="error" class="state-text error">{{ error }}</div>
      <div v-else>
        <div v-if="addresses.length === 0" class="state-text empty">
          还没有收货地址，点击「新增地址」添加一个吧～
        </div>

        <ul v-else class="address-list">
          <li
            v-for="addr in addresses"
            :key="addr.id"
            class="address-item"
          >
            <div class="address-main">
              <div class="line">
                <strong class="receiver">{{ addr.receiver }}</strong>
                <span class="phone">{{ addr.phone }}</span>
                <span v-if="addr.isDefault" class="tag-default">默认</span>
              </div>
              <div class="line">
                {{ fullAddress(addr) }}
              </div>
            </div>
            <div class="address-actions">
              <button class="mini-btn" @click="openEdit(addr)">编辑</button>
              <button class="mini-btn" @click="remove(addr.id)">删除</button>
              <button
                v-if="!addr.isDefault"
                class="mini-btn primary"
                @click="makeDefault(addr.id)"
              >
                设为默认
              </button>
            </div>
          </li>
        </ul>
      </div>

      <!-- 新增/编辑地址弹窗 -->
      <div v-if="dialogVisible" class="dialog-mask">
        <div class="dialog">
          <h3>{{ editingAddress ? '编辑地址' : '新增地址' }}</h3>
          <div class="dialog-body">
            <div class="form-row">
              <label>收货人</label>
              <input v-model="form.receiver" type="text" placeholder="请输入收货人姓名" />
            </div>
            <div class="form-row">
              <label>手机号</label>
              <input v-model="form.phone" type="text" placeholder="请输入手机号" />
            </div>
            <div class="form-row">
              <label>省份</label>
              <input v-model="form.province" type="text" placeholder="如：浙江省" />
            </div>
            <div class="form-row">
              <label>城市</label>
              <input v-model="form.city" type="text" placeholder="如：杭州市" />
            </div>
            <div class="form-row">
              <label>区/县</label>
              <input v-model="form.district" type="text" placeholder="如：滨江区" />
            </div>
            <div class="form-row">
              <label>详细地址</label>
              <input v-model="form.detail" type="text" placeholder="街道、门牌号等详细信息" />
            </div>
            <div class="form-row checkbox-row">
              <label></label>
              <label class="checkbox-label">
                <input type="checkbox" v-model="form.isDefault" />
                设为默认地址
              </label>
            </div>
          </div>

          <div class="dialog-actions">
            <button class="plain-btn" @click="closeDialog">取消</button>
            <button class="primary-btn" @click="submit" :disabled="saving">
              {{ saving ? '保存中...' : '保存' }}
            </button>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import {
  fetchMyAddresses,
  createAddress,
  updateAddress,
  deleteAddress,
  setDefaultAddress,
} from '@/api/address';
import type { Address, AddressSaveRequest } from '@/api/address';
import { useUserStore } from '@/stores/user';

const router = useRouter();
const userStore = useUserStore();

const addresses = ref<Address[]>([]);
const loading = ref(false);
const error = ref('');

const dialogVisible = ref(false);
const saving = ref(false);
const editingAddress = ref<Address | null>(null);

const form = ref<AddressSaveRequest>({
  receiver: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detail: '',
  isDefault: false,
});

const load = async () => {
  loading.value = true;
  error.value = '';
  try {
    const resp = await fetchMyAddresses();
    if (resp.data.code === 0) {
      addresses.value = resp.data.data || [];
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

const fullAddress = (addr: Address) => {
  return [addr.province || '', addr.city || '', addr.district || '', addr.detail || '']
    .filter(Boolean)
    .join(' ');
};

const logout = () => {
  userStore.clear();
  router.push('/user');
};

const goBack = () => {
  router.push('/user');
};

const openCreate = () => {
  editingAddress.value = null;
  form.value = {
    receiver: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detail: '',
    isDefault: addresses.value.length === 0,
  };
  dialogVisible.value = true;
};

const openEdit = (addr: Address) => {
  editingAddress.value = addr;
  form.value = {
    receiver: addr.receiver,
    phone: addr.phone,
    province: addr.province || '',
    city: addr.city || '',
    district: addr.district || '',
    detail: addr.detail,
    isDefault: addr.isDefault,
  };
  dialogVisible.value = true;
};

const closeDialog = () => {
  if (saving.value) return;
  dialogVisible.value = false;
};

const submit = async () => {
  if (!form.value.receiver || !form.value.phone || !form.value.detail) {
    alert('收货人、手机号、详细地址不能为空');
    return;
  }

  saving.value = true;
  try {
    if (editingAddress.value) {
      const resp = await updateAddress(editingAddress.value.id, form.value);
      if (resp.data.code !== 0) {
        alert(resp.data.message || '更新失败');
        return;
      }
    } else {
      const resp = await createAddress(form.value);
      if (resp.data.code !== 0) {
        alert(resp.data.message || '新增失败');
        return;
      }
    }
    dialogVisible.value = false;
    await load();
  } catch (e: any) {
    alert(e?.response?.data?.message || '保存失败');
  } finally {
    saving.value = false;
  }
};

const remove = async (id: number) => {
  if (!confirm('确定要删除这个地址吗？')) return;
  try {
    const resp = await deleteAddress(id);
    if (resp.data.code === 0) {
      addresses.value = addresses.value.filter((a) => a.id !== id);
    } else {
      alert(resp.data.message || '删除失败');
    }
  } catch (e: any) {
    alert(e?.response?.data?.message || '删除失败');
  }
};

const makeDefault = async (id: number) => {
  try {
    const resp = await setDefaultAddress(id);
    if (resp.data.code === 0) {
      await load();
    } else {
      alert(resp.data.message || '设置默认失败');
    }
  } catch (e: any) {
    alert(e?.response?.data?.message || '设置默认失败');
  }
};

onMounted(load);
</script>

<style scoped>
.address-page {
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
  align-items: center;
  gap: 8px;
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

.toolbar {
  margin-bottom: 10px;
}

.primary-btn {
  padding: 6px 16px;
  border-radius: 999px;
  border: none;
  background: #409eff;
  color: #ffffff;
  font-size: 14px;
  cursor: pointer;
  box-shadow: 0 6px 14px rgba(64, 158, 255, 0.25);
  transition: all 0.15s ease;
}

.primary-btn:hover {
  background: #3a8ee6;
}

.state-text {
  margin: 16px 0;
  font-size: 13px;
  color: #909399;
  text-align: center;
}

.state-text.error {
  color: #f56c6c;
}

.state-text.empty {
  color: #c0c4cc;
}

/* 地址列表 */
.address-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.address-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid #ebeef5;
  background: #ffffff;
  margin-bottom: 8px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.02);
}

.address-main .line {
  margin-bottom: 4px;
}

.receiver {
  font-size: 14px;
  color: #303133;
}

.phone {
  margin-left: 10px;
  font-size: 13px;
  color: #606266;
}

.tag-default {
  margin-left: 8px;
  padding: 2px 6px;
  background: #f56c6c;
  color: #fff;
  border-radius: 999px;
  font-size: 12px;
}

.address-actions {
  text-align: right;
}

.mini-btn {
  display: block;
  width: 72px;
  padding: 4px 0;
  border-radius: 999px;
  border: 1px solid #dcdfe6;
  background: #ffffff;
  font-size: 12px;
  color: #606266;
  cursor: pointer;
  margin-bottom: 4px;
  transition: all 0.15s ease;
}

.mini-btn:hover {
  border-color: #409eff;
  color: #409eff;
}

.mini-btn.primary {
  border-color: #67c23a;
  color: #67c23a;
}

/* 弹窗 */
.dialog-mask {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.dialog {
  width: 420px;
  background: #ffffff;
  border-radius: 12px;
  padding: 16px 18px 14px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.25);
}

.dialog h3 {
  margin: 0 0 10px;
  font-size: 15px;
  color: #303133;
}

.dialog-body {
  max-height: 360px;
  overflow-y: auto;
}

.form-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  font-size: 13px;
}

.form-row label {
  width: 70px;
  color: #606266;
}

.form-row input {
  flex: 1;
  padding: 7px 10px;
  border-radius: 8px;
  border: 1px solid #dcdfe6;
  font-size: 13px;
  outline: none;
  box-sizing: border-box;
  background-color: #fdfefe;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

.form-row input:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.15);
}

.checkbox-row {
  align-items: center;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #606266;
}

.dialog-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 10px;
}
</style>