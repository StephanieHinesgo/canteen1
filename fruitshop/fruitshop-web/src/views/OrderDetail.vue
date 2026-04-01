<template>
  <div class="order-detail-page">
    <!-- 顶部 -->
    <header class="header">
      <div class="header-left">
        <button class="plain-btn" @click="goBack">返回</button>
        <span class="title">订单详情</span>
      </div>
    </header>

    <main class="content">
      <div v-if="loading" class="state-text">加载中...</div>
      <div v-else-if="error" class="state-text error">{{ error }}</div>

      <div v-else-if="order">
        <!-- 订单基础信息 -->
        <section class="block">
          <div class="block-header">
            <h3>订单信息</h3>
          </div>
          <div class="card">
            <div class="row">
              <label>订单号</label>
              <div class="value">#{{ order.id }}</div>
            </div>
            <div class="row">
              <label>下单时间</label>
              <div class="value">{{ order.createdAt }}</div>
            </div>
            <div class="row" v-if="order.deliverySlot">
              <label>期望送达时间</label>
              <div class="value">{{ order.deliverySlot }}</div>
            </div>
            <div class="row">
              <label>订单状态</label>
              <div class="value">
                <span class="status-tag" :data-status="order.status">
                  {{ statusText(order.status) }}
                </span>
              </div>
            </div>
            <div class="row">
              <label>总金额</label>
              <div class="value">￥{{ order.totalAmount.toFixed(2) }}</div>
            </div>
            <div class="row">
              <label>实付金额</label>
              <div class="value highlight">￥{{ order.payAmount.toFixed(2) }}</div>
            </div>

            <div v-if="order.addressReceiver" class="row">
              <label>收货人</label>
              <div class="value">
                {{ order.addressReceiver }}（{{ order.addressPhone }}）
              </div>
            </div>
            <div v-if="order.addressFullAddress" class="row">
              <label>收货地址</label>
              <div class="value">{{ order.addressFullAddress }}</div>
            </div>

            <!-- 操作按钮区域 -->
            <div class="actions">
              <template v-if="order.status === 0">
                <button class="primary-btn" :disabled="paying" @click="doPay">
                  {{ paying ? '支付中...' : '去支付' }}
                </button>
                <button
                        class="plain-btn danger"
                        :disabled="canceling"
                        @click="doCancel"
                >
                  {{ canceling ? '取消中...' : '取消订单' }}
                </button>
              </template>

              <template v-else-if="order.status === 2">
                <button class="primary-btn" :disabled="confirming" @click="doConfirm">
                  {{ confirming ? '确认中...' : '确认收货' }}
                </button>
              </template>
            </div>
          </div>
        </section>

        <!-- 商品列表 -->
        <section class="block">
          <div class="block-header">
            <h3>商品列表</h3>
          </div>
          <div class="card">
            <table class="items">
              <thead>
              <tr>
                <th>商品</th>
                <th>规格</th>
                <th width="100">单价</th>
                <th width="80">数量</th>
                <th width="110">小计</th>
                <th v-if="order.status === 3" width="100">评价</th>
              </tr>
              </thead>
              <tbody>
              <tr
                      v-for="it in order.items"
                      :key="it.productId + '-' + (it.skuName || '')"
              >
                <td>{{ it.productName }}</td>
                <td>{{ it.skuName || '-' }}</td>
                <td>￥{{ it.price.toFixed(2) }}</td>
                <td>{{ it.quantity }}</td>
                <td>￥{{ (it.price * it.quantity).toFixed(2) }}</td>
                <td v-if="order.status === 3">
                  <button
                          v-if="!isReviewed(it)"
                          class="mini-btn"
                          @click="openReviewDialog(it)"
                  >
                    去评价
                  </button>
                  <span v-else class="reviewed-text">已评价</span>
                </td>
              </tr>
              </tbody>
            </table>
          </div>
        </section>
      </div>
    </main>

    <!-- 评价弹窗 -->
    <div v-if="showReviewDialog" class="review-dialog-mask">
      <div class="review-dialog">
        <h3>评价商品：{{ currentReviewItem?.productName }}</h3>
        <div class="field">
          <label>评分</label>
          <select v-model.number="reviewForm.rating">
            <option v-for="n in 5" :key="n" :value="n">{{ n }} 星</option>
          </select>
        </div>
        <div class="field">
          <label>内容</label>
          <textarea
                  v-model="reviewForm.content"
                  rows="4"
                  placeholder="说说你的就餐感受（可选）"
          />
        </div>
        <div class="dialog-actions">
          <button
                  class="primary-btn"
                  :disabled="submittingReview"
                  @click="submitReview"
          >
            {{ submittingReview ? '提交中...' : '提交评价' }}
          </button>
          <button
                  class="plain-btn"
                  :disabled="submittingReview"
                  @click="closeReviewDialog"
          >
            取消
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref } from 'vue';
  import { useRoute, useRouter } from 'vue-router';
  import {
    fetchOrderDetail,
    payOrder,
    cancelOrder,
    confirmOrder,
  } from '@/api/order';
  import type { OrderDetail, OrderItem } from '@/api/order';
  import { createReview, type ReviewCreateRequest } from '@/api/review';

  const route = useRoute();
  const router = useRouter();

  const order = ref<OrderDetail | null>(null);
  const loading = ref(false);
  const error = ref('');
  const paying = ref(false);
  const canceling = ref(false);
  const confirming = ref(false);

  const load = async () => {
    loading.value = true;
    error.value = '';
    try {
      const id = Number(route.params.id);
      const resp = await fetchOrderDetail(id);
      if (resp.data.code === 0) {
        order.value = resp.data.data;
      } else {
        error.value = resp.data.message || '加载失败';
      }
    } catch (e: any) {
      error.value = e?.response?.data?.message || '请求出错';
    } finally {
      loading.value = false;
    }
  };

  const goBack = () => {
    router.back();
  };

  const statusText = (s: number) => {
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
        return '未知';
    }
  };

  const doPay = async () => {
    if (!order.value) return;
    if (order.value.status !== 0) {
      alert('当前状态不可支付');
      return;
    }
    if (!confirm('确认支付该订单吗？')) return;

    paying.value = true;
    try {
      const resp = await payOrder(order.value.id);
      if (resp.data.code === 0) {
        alert('支付成功');
        await load();
      } else {
        alert(resp.data.message || '支付失败');
      }
    } catch (e: any) {
      alert(e?.response?.data?.message || '支付失败');
    } finally {
      paying.value = false;
    }
  };

  const doCancel = async () => {
    if (!order.value) return;
    if (order.value.status !== 0) {
      alert('当前状态不可取消');
      return;
    }
    if (!confirm('确认取消该订单吗？')) return;

    canceling.value = true;
    try {
      const resp = await cancelOrder(order.value.id);
      if (resp.data.code === 0) {
        alert('取消成功');
        await load();
      } else {
        alert(resp.data.message || '取消失败');
      }
    } catch (e: any) {
      alert(e?.response?.data?.message || '取消失败');
    } finally {
      canceling.value = false;
    }
  };

  const doConfirm = async () => {
    if (!order.value) return;
    if (order.value.status !== 2) {
      alert('当前状态不可确认收货');
      return;
    }
    if (!confirm('确认已经收到餐了吗？')) return;

    confirming.value = true;
    try {
      const resp = await confirmOrder(order.value.id);
      if (resp.data.code === 0) {
        alert('确认成功');
        await load();
      } else {
        alert(resp.data.message || '确认失败');
      }
    } catch (e: any) {
      alert(e?.response?.data?.message || '确认失败');
    } finally {
      confirming.value = false;
    }
  };

  /**
   * 评价相关
   */
  const showReviewDialog = ref(false);
  const submittingReview = ref(false);
  const currentReviewItem = ref<OrderItem | null>(null);
  const reviewedOrderItemIds = ref<Set<number>>(new Set());

  const reviewForm = ref<ReviewCreateRequest>({
    orderId: 0,
    orderItemId: 0,
    productId: 0,
    rating: 5,
    content: '',
  });

  const openReviewDialog = (item: OrderItem) => {
    if (!order.value) return;
    const orderItemId = (item as any).orderItemId ?? (item as any).id;

    reviewForm.value = {
      orderId: order.value.id,
      orderItemId,
      productId: item.productId,
      rating: 5,
      content: '',
    };
    currentReviewItem.value = item;
    showReviewDialog.value = true;
  };

  const closeReviewDialog = () => {
    showReviewDialog.value = false;
    currentReviewItem.value = null;
  };

  const submitReview = async () => {
    if (!order.value) return;
    if (!reviewForm.value.orderItemId || !reviewForm.value.productId) {
      alert('参数不完整');
      return;
    }
    if (reviewForm.value.rating < 1 || reviewForm.value.rating > 5) {
      alert('评分必须是 1~5 星');
      return;
    }

    submittingReview.value = true;
    try {
      const resp = await createReview(reviewForm.value);
      if (resp.data.code === 0) {
        alert('评价成功');
        reviewedOrderItemIds.value.add(reviewForm.value.orderItemId);
        closeReviewDialog();
      } else {
        alert(resp.data.message || '评价失败');
      }
    } catch (e: any) {
      alert(e?.response?.data?.message || '评价失败');
    } finally {
      submittingReview.value = false;
    }
  };

  const isReviewed = (item: OrderItem) => {
    const orderItemId = (item as any).orderItemId ?? (item as any).id;
    return reviewedOrderItemIds.value.has(orderItemId);
  };

  onMounted(load);
</script>

<style scoped>
  .order-detail-page {
    min-height: 100vh;
    background: #f5f7fa;
    padding-bottom: 32px;
  }

  .header {
    max-width: 800px;
    margin: 0 auto;
    padding: 14px 16px 8px;
    display: flex;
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
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.03);
  }

  /* 订单信息行 */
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

  /* 操作按钮 */
  .actions {
    margin-top: 10px;
    display: flex;
    gap: 8px;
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

  .primary-btn:disabled {
    cursor: not-allowed;
    opacity: 0.75;
    box-shadow: none;
  }

  .mini-btn {
    padding: 4px 10px;
    border-radius: 999px;
    border: 1px solid #dcdfe6;
    background: #ffffff;
    font-size: 12px;
    cursor: pointer;
  }

  /* 商品表 */
  .items {
    width: 100%;
    border-collapse: collapse;
    font-size: 13px;
  }

  .items th,
  .items td {
    border-bottom: 1px solid #f2f3f5;
    padding: 7px 6px;
  }

  .items thead th {
    color: #909399;
    font-weight: 500;
    background: #fafafa;
  }

  /* 评价弹窗 */
  .review-dialog-mask {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.4);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 1000;
  }

  .review-dialog {
    width: 380px;
    background: #ffffff;
    border-radius: 10px;
    padding: 16px 18px 14px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
  }

  .review-dialog h3 {
    margin: 0 0 10px;
    font-size: 15px;
    color: #303133;
  }

  .field {
    margin-bottom: 10px;
    font-size: 13px;
  }

  .field label {
    display: inline-block;
    width: 60px;
    color: #606266;
  }

  .field select,
  .field textarea {
    width: calc(100% - 60px);
    font-size: 13px;
    box-sizing: border-box;
  }

  .field textarea {
    resize: vertical;
    padding: 6px 8px;
    border-radius: 6px;
    border: 1px solid #dcdfe6;
    outline: none;
  }

  .dialog-actions {
    margin-top: 8px;
    display: flex;
    justify-content: flex-end;
    gap: 8px;
  }

  .reviewed-text {
    font-size: 12px;
    color: #909399;
  }
</style>