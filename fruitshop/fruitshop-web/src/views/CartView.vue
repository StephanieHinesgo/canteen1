<template>
  <div class="cart-page">
    <!-- 顶部 -->
    <header class="header">
      <div class="header-left">
        <button class="plain-btn" @click="goBack">返回</button>
        <span class="title">我的购物车</span>
      </div>
      <div class="header-right">
        <button class="plain-btn danger" @click="logout">退出登录</button>
      </div>
    </header>

    <main class="content">
      <div v-if="loading" class="state-text">加载中...</div>
      <div v-else-if="error" class="state-text error">{{ error }}</div>

      <div v-else>
        <div v-if="items.length === 0" class="state-text empty">
          购物车还是空的，去首页逛逛吧～
        </div>

        <div v-else class="cart-wrapper">
          <table class="cart-table">
            <thead>
            <tr>
              <th width="40">
                <input
                        type="checkbox"
                        :checked="allChecked"
                        @change="toggleAll"
                />
              </th>
              <th>商品信息</th>
              <th width="110">单价</th>
              <th width="130">数量</th>
              <th width="120">小计</th>
              <th width="80">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="item in items" :key="item.id">
              <td>
                <input
                        type="checkbox"
                        v-model="item.checked"
                        @change="updateCheckedSingle(item)"
                />
              </td>
              <td>
                <div class="prod-name">{{ item.productName }}</div>
                <div class="sku" v-if="item.skuName">
                  规格：{{ item.skuName }}
                </div>
              </td>
              <td>￥{{ item.price.toFixed(2) }}</td>
              <td>
                <div class="qty-ctrl">
                  <button
                          class="qty-btn"
                          @click="changeQuantity(item, item.quantity - 1)"
                  >
                    -
                  </button>
                  <span class="qty">{{ item.quantity }}</span>
                  <button
                          class="qty-btn"
                          @click="changeQuantity(item, item.quantity + 1)"
                  >
                    +
                  </button>
                </div>
              </td>
              <td>￥{{ (item.price * item.quantity).toFixed(2) }}</td>
              <td>
                <button class="mini-btn" @click="remove(item.id)">
                  删除
                </button>
              </td>
            </tr>
            </tbody>
          </table>

          <!-- 多餐别提示 -->
          <div v-if="multiMealTypes" class="meal-tip">
            当前勾选的菜品包含多个餐别（例如早餐和晚餐），请分开下单。
          </div>

          <div class="footer">
            <div class="summary">
              已选 {{ checkedCount }} 件商品，合计：
              <span class="total">￥{{ checkedTotal.toFixed(2) }}</span>
            </div>
            <button class="primary-btn" @click="onCheckoutClick">
              去结算
            </button>
          </div>
        </div>
      </div>

      <!-- 选择地址 + 期��送达时间弹窗 -->
      <div v-if="addressDialogVisible" class="dialog-mask">
        <div class="dialog">
          <h3>选择收货地址</h3>
          <div v-if="addressesLoading" class="state-text small">
            地址加载中...
          </div>
          <div v-else-if="addressesError" class="state-text error small">
            {{ addressesError }}
          </div>
          <div v-else>
            <ul class="address-list">
              <li
                      v-for="addr in addresses"
                      :key="addr.id"
                      :class="[
                  'address-item',
                  selectedAddressId === addr.id ? 'selected' : '',
                ]"
                      @click="selectAddress(addr.id)"
              >
                <div class="line">
                  <strong>{{ addr.receiver }}</strong>
                  <span class="phone">{{ addr.phone }}</span>
                  <span v-if="addr.isDefault" class="tag-default">默认</span>
                </div>
                <div class="line">
                  {{ fullAddress(addr) }}
                </div>
              </li>
            </ul>
            <div v-if="addresses.length === 0" class="state-text small">
              暂无地址，请先去「我的地址」页面添加。
            </div>
          </div>

          <!-- 期望送达时间段选择 -->
          <div class="field">
            <label class="field-label">期望送达时间</label>
            <select v-model="selectedDeliverySlot" class="field-select">
              <option
                      v-for="slot in deliverySlots"
                      :key="slot.value"
                      :value="slot.value"
              >
                {{ slot.label }}
              </option>
            </select>
          </div>

          <div class="dialog-actions">
            <button class="plain-btn" @click="closeAddressDialog">取消</button>
            <button
                    class="primary-btn"
                    :disabled="
                !selectedAddressId || submitting || !selectedDeliverySlot
              "
                    @click="confirmCheckout"
            >
              {{ submitting ? '提交中...' : '使用该地址结算' }}
            </button>
          </div>

          <div class="dialog-footer-tip">
            想管理地址？请到「我的地址」页面。
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref, computed } from 'vue';
  import { useRouter } from 'vue-router';
  import {
    fetchMyCart,
    deleteCartItem,
    updateCartChecked,
    updateCartQuantity,
    checkout,
  } from '@/api/cart';
  import type { CartItem, CheckoutRequest } from '@/api/cart';
  import { fetchMyAddresses, type Address } from '@/api/address';
  import { useUserStore } from '@/stores/user';

  const router = useRouter();
  const userStore = useUserStore();

  const items = ref<CartItem[]>([]);
  const loading = ref(false);
  const error = ref('');

  const loadCart = async () => {
    loading.value = true;
    error.value = '';
    try {
      const resp = await fetchMyCart();
      if (resp.data.code === 0) {
        items.value = (resp.data.data || []).map((it) => ({
          ...it,
          checked: it.checked ?? true,
        }));
      } else {
        error.value = resp.data.message || '加载失败';
      }
    } catch (e: any) {
      const msg = e?.response?.data?.message || '请求出错';
      error.value = msg;
      if (e?.response?.status === 401 || e?.response?.status === 403) {
        userStore.clear();
        router.push('/login');
      }
    } finally {
      loading.value = false;
    }
  };

  const logout = () => {
    userStore.clear();
    router.push('/user');
  };

  const goBack = () => {
    router.push('/user');
  };

  const allChecked = computed(
    () => items.value.length > 0 && items.value.every((it) => it.checked),
  );

  const checkedItems = computed(() => items.value.filter((it) => it.checked));

  const checkedCount = computed(() =>
    checkedItems.value.reduce((sum, it) => sum + it.quantity, 0),
  );

  const checkedTotal = computed(() =>
    checkedItems.value.reduce((sum, it) => sum + it.price * it.quantity, 0),
  );

  // 当前勾选商品涉及到的餐别集合
  type MealType = 'BREAKFAST' | 'LUNCH' | 'DINNER';

  const activeMealTypes = computed<MealType[]>(() => {
    const set = new Set<MealType>();
    for (const it of checkedItems.value) {
      if (
        it.mealType === 'BREAKFAST' ||
        it.mealType === 'LUNCH' ||
        it.mealType === 'DINNER'
      ) {
        set.add(it.mealType);
      }
    }
    return Array.from(set);
  });

  // 是否勾选了多种餐别：多餐别不允许一次结算
  const multiMealTypes = computed(() => activeMealTypes.value.length > 1);

  const toggleAll = async (e: Event) => {
    const target = e.target as HTMLInputElement;
    const checked = target.checked;
    const ids = items.value.map((it) => it.id);
    if (ids.length === 0) return;

    try {
      await updateCartChecked(ids, checked);
      items.value.forEach((it) => {
        it.checked = checked;
      });
    } catch (err: any) {
      alert(err?.response?.data?.message || '更新失败');
    }
  };

  const updateCheckedSingle = async (item: CartItem) => {
    try {
      await updateCartChecked([item.id], !!item.checked);
    } catch (err: any) {
      alert(err?.response?.data?.message || '更新失败');
    }
  };

  const changeQuantity = async (item: CartItem, newQty: number) => {
    if (newQty <= 0) {
      if (confirm('数量为 0，是否删除该商品？')) {
        await remove(item.id);
      }
      return;
    }
    const oldQty = item.quantity;
    item.quantity = newQty;
    try {
      const resp = await updateCartQuantity(item.id, newQty);
      if (resp.data.code !== 0) {
        item.quantity = oldQty;
        alert(resp.data.message || '数量更新失败');
      }
    } catch (e: any) {
      item.quantity = oldQty;
      alert(e?.response?.data?.message || '数量更新失败');
    }
  };

  const remove = async (id: number) => {
    if (!confirm('确定要删除这一项吗？')) return;
    try {
      const resp = await deleteCartItem(id);
      if (resp.data.code === 0) {
        items.value = items.value.filter((it) => it.id !== id);
      } else {
        alert(resp.data.message || '删除失败');
      }
    } catch (e: any) {
      alert(e?.response?.data?.message || '删除失败');
    }
  };

  /**
   * 地址 + 动态送达时间选择
   */
  const addressDialogVisible = ref(false);
  const addresses = ref<Address[]>([]);
  const addressesLoading = ref(false);
  const addressesError = ref('');
  const selectedAddressId = ref<number | null>(null);
  const submitting = ref(false);

  // 动态时间段：对象数组，包含 label / value / start / end / mealType
  interface DeliverySlotOption {
    label: string;
    value: string;
    start: Date;
    end: Date;
    mealType: MealType;
  }

  const deliverySlots = ref<DeliverySlotOption[]>([]);
  const selectedDeliverySlot = ref<string | null>(null);

  /** 工具函数：日期处理 */
  function pad(n: number) {
    return n.toString().padStart(2, '0');
  }

  function formatDate(d: Date) {
    const y = d.getFullYear();
    const m = pad(d.getMonth() + 1);
    const day = pad(d.getDate());
    return `${y}-${m}-${day}`;
  }

  function isSameDate(a: Date, b: Date) {
    return (
      a.getFullYear() === b.getFullYear() &&
      a.getMonth() === b.getMonth() &&
      a.getDate() === b.getDate()
    );
  }

  function createDateWithTime(base: Date, hour: number, minute: number) {
    const d = new Date(base);
    d.setHours(hour, minute, 0, 0);
    return d;
  }

  /**
   * 在指定日期 day 上，为某个餐别生成所有半小时档
   * BREAKFAST: 7-9, LUNCH: 11-13, DINNER: 17-19
   */
  function buildSlotsForMealOnDate(
    day: Date,
    type: MealType,
  ): DeliverySlotOption[] {
    let startHour = 0;
    let endHour = 0;

    if (type === 'BREAKFAST') {
      startHour = 7;
      endHour = 9;
    } else if (type === 'LUNCH') {
      startHour = 11;
      endHour = 13;
    } else if (type === 'DINNER') {
      startHour = 17;
      endHour = 19;
    }

    const slots: DeliverySlotOption[] = [];
    const labelPrefix = isSameDate(day, new Date()) ? '今天' : '明天';

    for (let h = startHour; h < endHour; h++) {
      for (const m of [0, 30]) {
        const start = createDateWithTime(day, h, m);
        const end = createDateWithTime(day, h, m + 30);
        const timeRange = `${pad(h)}:${pad(m)}-${pad(end.getHours())}:${pad(
          end.getMinutes(),
        )}`;

        slots.push({
          start,
          end,
          mealType: type,
          label: `${labelPrefix} ${timeRange}`,
          value: `${formatDate(day)} ${timeRange}`,
        });
      }
    }

    return slots;
  }

  /**
   * 根据当前时间 + 勾选餐别生成所有候选时间段：
   * - 早餐：如果还没过今天 9:00，用今天早餐；否则用明天早餐
   * - 午餐 / 晚餐：生成今天 + 明天的时间段
   */
  function buildAllSlotsForMealTypes(
    types: MealType[],
  ): DeliverySlotOption[] {
    const now = new Date();
    const today = new Date();
    const tomorrow = new Date();
    tomorrow.setDate(today.getDate() + 1);

    const all: DeliverySlotOption[] = [];

    for (const t of types) {
      if (t === 'BREAKFAST') {
        const todayBreakfastEnd = createDateWithTime(today, 9, 0);
        if (now < todayBreakfastEnd) {
          all.push(...buildSlotsForMealOnDate(today, 'BREAKFAST'));
        } else {
          // 已经过了今天早餐时间，生成明天早餐档位
          all.push(...buildSlotsForMealOnDate(tomorrow, 'BREAKFAST'));
        }
      } else {
        // 午餐 / 晚餐：生成今天 + 明天
        all.push(...buildSlotsForMealOnDate(today, t));
        all.push(...buildSlotsForMealOnDate(tomorrow, t));
      }
    }

    return all;
  }

  /**
   * 综合：按餐别生成时间段，并过滤掉“已经来不及”的档位（预留 10 分钟）
   * - 如果没识别出餐别，则默认 LUNCH + DINNER
   */
  function buildSlotsWithFilter(): DeliverySlotOption[] {
    const now = new Date();
    const bufferMinutes = 10;
    const nowPlusBuffer = new Date(now.getTime() + bufferMinutes * 60 * 1000);

    let types = activeMealTypes.value;
    if (types.length === 0) {
      types = ['LUNCH', 'DINNER'];
    }

    const all = buildAllSlotsForMealTypes(types);

    // 过滤掉 start 时间已经早于当前时间 + buffer 的档位
    const filtered = all.filter((slot) => slot.start > nowPlusBuffer);

    // 按时间排序（今天在前，明天在后）
    filtered.sort((a, b) => a.start.getTime() - b.start.getTime());

    return filtered;
  }

  const fullAddress = (addr: Address) => {
    return [addr.province || '', addr.city || '', addr.district || '', addr.detail || '']
      .filter(Boolean)
      .join(' ');
  };

  const openAddressDialog = async () => {
    addressDialogVisible.value = true;
    addressesLoading.value = true;
    addressesError.value = '';

    // 每次打开弹框时，根据当前勾选的餐别和当前时间重新生成时间段
    const slots = buildSlotsWithFilter();
    deliverySlots.value = slots;
    selectedDeliverySlot.value = slots[0]?.value || null;

    selectedAddressId.value = null;
    try {
      const resp = await fetchMyAddresses();
      if (resp.data.code === 0) {
        addresses.value = resp.data.data || [];
        if (addresses.value.length === 0) {
          addressesError.value = '暂无收货地址，请先去「我的地址」页面添加。';
        } else {
          const def = addresses.value.find((a) => a.isDefault);
          selectedAddressId.value = def ? def.id : addresses.value[0].id;
        }
      } else {
        addressesError.value = resp.data.message || '加载地址失败';
      }
    } catch (e: any) {
      addressesError.value = e?.response?.data?.message || '加载地址失败';
    } finally {
      addressesLoading.value = false;
    }
  };

  const closeAddressDialog = () => {
    if (submitting.value) return;
    addressDialogVisible.value = false;
  };

  const selectAddress = (id: number) => {
    selectedAddressId.value = id;
  };

  const onCheckoutClick = async () => {
    if (checkedItems.value.length === 0) {
      alert('请先勾选要结算的商品');
      return;
    }

    if (multiMealTypes.value) {
      alert('同一订单只能包含同一餐别的菜品，请分开下单（例如早餐和晚餐分成两单）。');
      return;
    }

    await openAddressDialog();
  };

  const confirmCheckout = async () => {
    if (!selectedAddressId.value) {
      alert('请先选择一个地址');
      return;
    }
    if (!selectedDeliverySlot.value) {
      alert('请先选择期望送达时间');
      return;
    }
    const data: CheckoutRequest = {
      addressId: selectedAddressId.value,
      deliverySlot: selectedDeliverySlot.value,
    };
    submitting.value = true;
    try {
      const resp = await checkout(data);
      if (resp.data.code === 0) {
        const orderId = resp.data.data;
        if (orderId) {
          addressDialogVisible.value = false;
          router.push(`/orders/${orderId}`);
        } else {
          alert('结算成功，但未获取到订单号');
        }
      } else {
        alert(resp.data.message || '结算失败');
      }
    } catch (e: any) {
      alert(e?.response?.data?.message || '结算失败');
    } finally {
      submitting.value = false;
    }
  };

  onMounted(loadCart);
</script>

<style scoped>
  .cart-page {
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

  .state-text.small {
    margin: 8px 0;
    font-size: 12px;
  }

  /* 购物车表格 */
  .cart-wrapper {
    background: #ffffff;
    border-radius: 12px;
    border: 1px solid #ebeef5;
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.04);
    padding: 10px 12px 12px;
  }

  .cart-table {
    width: 100%;
    border-collapse: collapse;
    font-size: 13px;
    color: #303133;
  }

  .cart-table th,
  .cart-table td {
    border-bottom: 1px solid #f2f3f5;
    padding: 8px 6px;
    text-align: left;
  }

  .cart-table thead th {
    font-weight: 500;
    color: #909399;
    background: #fafafa;
  }

  .prod-name {
    font-size: 13px;
    color: #303133;
  }

  .sku {
    font-size: 12px;
    color: #909399;
    margin-top: 2px;
  }

  .qty-ctrl {
    display: inline-flex;
    align-items: center;
    border-radius: 999px;
    border: 1px solid #dcdfe6;
    overflow: hidden;
  }

  .qty-btn {
    width: 26px;
    height: 24px;
    border: none;
    background: #f5f7fa;
    cursor: pointer;
    font-size: 14px;
  }

  .qty {
    display: inline-block;
    min-width: 26px;
    text-align: center;
    font-size: 13px;
  }

  /* 多餐别提示 */
  .meal-tip {
    margin-top: 6px;
    font-size: 12px;
    color: #f56c6c;
  }

  /* 底部结算条 */
  .footer {
    margin-top: 10px;
    padding-top: 8px;
    border-top: 1px solid #f2f3f5;
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .summary {
    font-size: 13px;
    color: #606266;
  }

  .total {
    color: #f56c6c;
    font-weight: 600;
    margin-left: 4px;
  }

  .primary-btn {
    padding: 7px 20px;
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

  .mini-btn {
    padding: 4px 10px;
    border-radius: 999px;
    border: 1px solid #dcdfe6;
    background: #ffffff;
    font-size: 12px;
    cursor: pointer;
  }

  /* 地址弹窗 */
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
    background: #ffffff;
    padding: 16px 18px 14px;
    border-radius: 12px;
    width: 420px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.25);
  }

  .dialog h3 {
    margin: 0 0 8px;
    font-size: 15px;
    color: #303133;
  }

  .address-list {
    list-style: none;
    padding: 0;
    margin: 8px 0;
    max-height: 260px;
    overflow-y: auto;
  }

  .address-item {
    border: 1px solid #ebeef5;
    border-radius: 8px;
    padding: 6px 8px;
    margin-bottom: 6px;
    cursor: pointer;
    transition: all 0.15s ease;
  }

  .address-item:hover {
    border-color: #409eff;
  }

  .address-item.selected {
    border-color: #409eff;
    background: #ecf5ff;
  }

  .address-item .line {
    margin-bottom: 2px;
    font-size: 13px;
    color: #606266;
  }

  .phone {
    margin-left: 8px;
  }

  .tag-default {
    margin-left: 8px;
    padding: 2px 6px;
    background: #f56c6c;
    color: #fff;
    border-radius: 999px;
    font-size: 12px;
  }

  .field {
    margin-top: 8px;
    font-size: 13px;
    display: flex;
    align-items: center;
    gap: 6px;
  }

  .field-label {
    color: #606266;
    white-space: nowrap;
  }

  .field-select {
    flex: 1;
    height: 30px;
    border-radius: 6px;
    border: 1px solid #dcdfe6;
    padding: 0 8px;
    font-size: 13px;
  }

  .dialog-actions {
    margin-top: 10px;
    display: flex;
    justify-content: flex-end;
    gap: 8px;
  }

  .dialog-footer-tip {
    margin-top: 6px;
    font-size: 12px;
    color: #909399;
  }
</style>