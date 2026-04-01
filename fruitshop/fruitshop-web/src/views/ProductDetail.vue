<template>
  <div class="product-detail-page">
    <!-- 顶部条：返回 + 标题 + 操作 -->
    <header class="header">
      <div class="header-left">
        <button class="plain-btn" @click="goBack">返回</button>
        <span class="title">商品详情</span>
      </div>
      <div class="header-right">
        <!-- 已登录：显示购物车 + 退出 -->
        <template v-if="userStore.isLoggedIn">
          <button class="plain-btn" @click="goCart">购物车</button>
          <button class="plain-btn danger" @click="logout">退出</button>
        </template>
        <!-- 未登录：只显示登录 / 注册 -->
        <template v-else>
          <button class="plain-btn" @click="goLogin">登录</button>
          <button class="plain-btn" @click="goRegister">注册</button>
        </template>
      </div>
    </header>

    <main class="content">
      <div v-if="loading" class="state-text">加载中...</div>
      <div v-else-if="error" class="state-text error">{{ error }}</div>

      <div v-else-if="product" class="detail-layout">
        <!-- 左：图片区域 -->
        <section class="image-section">
          <div v-if="imageList.length > 0" class="main-image">
            <img :src="imageList[currentIndex]" :alt="product.name" />
            <button
                    v-if="imageList.length > 1"
                    class="nav-btn prev"
                    @click="prevImage"
            >
              ‹
            </button>
            <button
                    v-if="imageList.length > 1"
                    class="nav-btn next"
                    @click="nextImage"
            >
              ›
            </button>
          </div>
          <div v-else class="no-image">
            暂无图片
          </div>

          <div v-if="imageList.length > 1" class="thumb-list">
            <div
                    v-for="(img, index) in imageList"
                    :key="index"
                    class="thumb-item"
                    :class="{ active: index === currentIndex }"
                    @click="goImage(index)"
            >
              <img :src="img" :alt="product.name + ' ' + (index + 1)" />
            </div>
          </div>
        </section>

        <!-- 右：商品信息区域 -->
        <section class="info-section">
          <h1 class="name">{{ product.name }}</h1>
          <div class="meta">
            <span class="price">￥{{ displayPrice.toFixed(2) }}</span>
            <span class="meta-tag">库存：{{ currentStockText }}</span>
          </div>

          <p class="desc">
            {{ product.description || '新鲜优选水果，产地直发，为你挑选每一颗好果。' }}
          </p>

          <div v-if="product.skus && product.skus.length > 0" class="sku-section">
            <h3>选择规格</h3>
            <div class="sku-list">
              <button
                      v-for="sku in product.skus"
                      :key="sku.id"
                      :class="['sku-btn', sku.id === selectedSkuId ? 'active' : '']"
                      @click="selectSku(sku.id)"
              >
                <span class="sku-name">{{ sku.skuName }}</span>
                <span class="sku-sub">
                  ￥{{ sku.price.toFixed(2) }} · 库存 {{ sku.stock }}
                </span>
              </button>
            </div>
          </div>

          <div class="actions">
            <button class="primary-btn" @click="addToCartClick">
              加入购物车
            </button>
          </div>
        </section>
      </div>

      <!-- 评价区：无论是否登录，都展示其他用户的评价（只读） -->
      <section v-if="product" class="reviews">
        <div class="reviews-header">
          <h2>用户评价</h2>
        </div>

        <div v-if="reviewsLoading" class="state-text small">评价加载中...</div>
        <div v-else-if="reviewsError" class="state-text error small">
          {{ reviewsError }}
        </div>
        <div v-else>
          <div v-if="reviews.length === 0" class="state-text empty small">
            暂无评价，期待第一条评价～
          </div>
          <ul v-else class="review-list">
            <li v-for="r in reviews" :key="r.id" class="review-item">
              <div class="review-top">
                <span class="user">用户 ID：{{ r.userId }}</span>
                <span class="rating">评分：{{ r.rating }} 星</span>
                <span class="time">{{ formatTime(r.createdAt) }}</span>
              </div>
              <div class="review-content" v-if="r.content">
                {{ r.content }}
              </div>
            </li>
          </ul>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref, computed } from 'vue';
  import { useRoute, useRouter } from 'vue-router';
  import { useUserStore } from '@/stores/user';
  import { fetchProductFullDetail, type ProductDetail } from '@/api/product';
  import { addToCart } from '@/api/cart';
  import { fetchProductReviews } from '@/api/review';
  import type { Review } from '@/api/review';

  const route = useRoute();
  const router = useRouter();
  const userStore = useUserStore();

  const product = ref<ProductDetail | null>(null);
  const selectedSkuId = ref<number | null>(null);

  const loading = ref(false);
  const error = ref('');

  // 轮播相关
  const imageList = ref<string[]>([]);
  const currentIndex = ref(0);

  const reviews = ref<Review[]>([]);
  const reviewsLoading = ref(false);
  const reviewsError = ref('');

  const loadProduct = async () => {
    loading.value = true;
    error.value = '';
    try {
      const id = Number(route.params.id);
      const resp = await fetchProductFullDetail(id);

      if (resp.data.code === 0) {
        product.value = resp.data.data;

        const imgs: string[] = [];
        if (product.value.images && product.value.images.length > 0) {
          imgs.push(...product.value.images);
        } else if (product.value.coverUrl) {
          imgs.push(product.value.coverUrl);
        }
        imageList.value = imgs;
        currentIndex.value = 0;

        if (product.value.skus && product.value.skus.length > 0) {
          selectedSkuId.value = product.value.skus[0].id;
        }
      } else {
        error.value = resp.data.message || '商品加载失败';
      }
    } catch (e: any) {
      error.value = e?.response?.data?.message || '请求出错';
    } finally {
      loading.value = false;
    }
  };

  const loadReviews = async () => {
    reviewsLoading.value = true;
    reviewsError.value = '';
    try {
      const id = Number(route.params.id);
      const resp = await fetchProductReviews(id);
      if (resp.data.code === 0) {
        reviews.value = resp.data.data || [];
      } else {
        reviewsError.value = resp.data.message || '加载评价失败';
      }
    } catch (e: any) {
      reviewsError.value = e?.response?.data?.message || '加载评价失败';
    } finally {
      reviewsLoading.value = false;
    }
  };

  const displayPrice = computed(() => {
    if (!product.value) return 0;
    const sku = product.value.skus?.find((s) => s.id === selectedSkuId.value);
    return sku ? sku.price : product.value.price;
  });

  const currentStockText = computed(() => {
    if (!product.value) return '-';
    const sku = product.value.skus?.find((s) => s.id === selectedSkuId.value);
    if (sku) return sku.stock;
    return '多规格';
  });

  const selectSku = (id: number) => {
    selectedSkuId.value = id;
  };

  const addToCartClick = async () => {
    if (!product.value) return;

    // 未登录先跳登录页
    if (!userStore.isLoggedIn) {
      alert('请先登录或注册后再加入购物车');
      router.push('/login');
      return;
    }

    try {
      const resp = await addToCart(
        product.value.id,
        1,
        selectedSkuId.value || undefined,
      );
      if (resp.data.code === 0) {
        alert('已加入购物车');
      } else {
        alert(resp.data.message || '加入购物车失败');
      }
    } catch (e: any) {
      alert(e?.response?.data?.message || '加入购物车失败');
    }
  };

  const formatTime = (t: string) => t.replace('T', ' ').slice(0, 16);

  const goBack = () => {
    router.back();
  };

  const goCart = () => {
    router.push('/cart');
  };

  const goLogin = () => {
    router.push('/login');
  };

  const goRegister = () => {
    router.push('/login');
  };

  const logout = () => {
    userStore.clear();
    router.push('/user');
  };

  // 轮播控制
  const prevImage = () => {
    if (imageList.value.length <= 1) return;
    currentIndex.value =
      (currentIndex.value - 1 + imageList.value.length) % imageList.value.length;
  };

  const nextImage = () => {
    if (imageList.value.length <= 1) return;
    currentIndex.value = (currentIndex.value + 1) % imageList.value.length;
  };

  const goImage = (index: number) => {
    if (index < 0 || index >= imageList.value.length) return;
    currentIndex.value = index;
  };

  onMounted(async () => {
    await loadProduct();
    await loadReviews();
  });
</script>

<style scoped>
  /* 保持你原来的样式，这里就不重复解释了 */
  .product-detail-page {
    min-height: 100vh;
    background: #f5f7fa;
    padding-bottom: 32px;
  }
  .header {
    max-width: 960px;
    margin: 0 auto;
    padding: 14px 16px 8px;
    display: flex;
    align-items: center;
    justify-content: space-between;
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
    max-width: 960px;
    margin: 0 auto;
    padding: 8px 16px 0;
  }
  .state-text {
    text-align: center;
    margin: 32px 0 16px;
    font-size: 14px;
    color: #909399;
  }
  .state-text.error {
    color: #f56c6c;
  }
  .state-text.small {
    margin-top: 16px;
    font-size: 13px;
  }
  .detail-layout {
    display: flex;
    gap: 24px;
    padding: 16px;
    border-radius: 14px;
    background: #ffffff;
    border: 1px solid #ebeef5;
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.04);
  }
  .image-section {
    width: 340px;
  }
  .main-image {
    position: relative;
    width: 100%;
    padding-top: 100%;
    border-radius: 12px;
    overflow: hidden;
    background: #f5f7fa;
  }
  .main-image img {
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  .nav-btn {
    position: absolute;
    top: 50%;
    transform: translateY(-50%);
    width: 28px;
    height: 40px;
    border: none;
    background: rgba(0, 0, 0, 0.35);
    color: #fff;
    cursor: pointer;
    border-radius: 0 6px 6px 0;
  }
  .nav-btn.prev {
    left: 0;
    border-radius: 6px 0 0 6px;
  }
  .nav-btn.next {
    right: 0;
  }
  .thumb-list {
    display: flex;
    gap: 8px;
    margin-top: 10px;
  }
  .thumb-item {
    width: 56px;
    height: 56px;
    border-radius: 8px;
    overflow: hidden;
    border: 2px solid transparent;
    cursor: pointer;
    background: #f5f7fa;
    transition: border-color 0.15s ease, transform 0.1s ease;
  }
  .thumb-item:hover {
    transform: translateY(-1px);
  }
  .thumb-item.active {
    border-color: #409eff;
  }
  .thumb-item img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  .no-image {
    width: 100%;
    height: 260px;
    border-radius: 12px;
    border: 1px dashed #dcdfe6;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #c0c4cc;
  }
  .info-section {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 10px;
  }
  .name {
    margin: 0;
    font-size: 22px;
    color: #303133;
    font-weight: 600;
  }
  .meta {
    display: flex;
    align-items: baseline;
    gap: 10px;
  }
  .price {
    font-size: 24px;
    color: #f56c6c;
    font-weight: 600;
  }
  .meta-tag {
    font-size: 12px;
    color: #909399;
    padding: 2px 8px;
    border-radius: 999px;
    background: #f5f7fa;
  }
  .desc {
    margin: 4px 0 8px;
    font-size: 13px;
    color: #606266;
    line-height: 1.6;
  }
  .sku-section h3 {
    margin: 8px 0 6px;
    font-size: 14px;
    color: #303133;
  }
  .sku-list {
    display: flex;
    flex-direction: column;
    gap: 6px;
  }
  .sku-btn {
    padding: 7px 10px;
    border-radius: 8px;
    border: 1px solid #dcdfe6;
    background: #f8fafc;
    cursor: pointer;
    text-align: left;
    transition: all 0.15s ease;
  }
  .sku-btn:hover {
    border-color: #409eff;
    background: #ecf5ff;
  }
  .sku-btn.active {
    border-color: #409eff;
    background: #edf5ff;
    box-shadow: 0 4px 12px rgba(64, 158, 255, 0.18);
  }
  .sku-name {
    display: block;
    font-size: 13px;
    color: #303133;
  }
  .sku-sub {
    display: block;
    margin-top: 2px;
    font-size: 12px;
    color: #909399;
  }
  .actions {
    margin-top: 12px;
  }
  .primary-btn {
    padding: 9px 24px;
    border-radius: 999px;
    border: none;
    background: #409eff;
    color: #ffffff;
    font-size: 15px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.15s ease;
    box-shadow: 0 8px 18px rgba(64, 158, 255, 0.26);
  }
  .primary-btn:hover {
    background: #3a8ee6;
  }
  .primary-btn:active {
    transform: translateY(1px);
    box-shadow: 0 4px 10px rgba(64, 158, 255, 0.2);
  }
  .reviews {
    max-width: 960px;
    margin: 18px auto 0;
    padding: 12px 16px 16px;
    border-radius: 14px;
    background: #ffffff;
    border: 1px solid #ebeef5;
  }
  .reviews-header h2 {
    margin: 0 0 8px;
    font-size: 16px;
    color: #303133;
  }
  .review-list {
    list-style: none;
    margin: 4px 0 0;
    padding: 0;
  }
  .review-item {
    padding: 10px 0;
    border-bottom: 1px solid #f2f3f5;
  }
  .review-item:last-child {
    border-bottom: none;
  }
  .review-top {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    align-items: center;
    margin-bottom: 4px;
  }
  .user {
    font-size: 13px;
    color: #606266;
  }
  .rating {
    font-size: 13px;
    color: #f59a23;
  }
  .time {
    font-size: 12px;
    color: #c0c4cc;
  }
  .review-content {
    font-size: 13px;
    color: #606266;
    line-height: 1.5;
  }
  .state-text.empty {
    color: #c0c4cc;
  }
  @media (max-width: 768px) {
    .detail-layout {
      flex-direction: column;
    }
    .image-section {
      width: 100%;
    }
  }
</style>