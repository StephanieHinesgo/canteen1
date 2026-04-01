<template>
  <div class="user-page">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-left">
        <div class="brand">
          <div class="logo">食</div>
          <div class="brand-text">
            <h1>校园食堂在线点餐</h1>
            <p v-if="userStore.isLoggedIn">
              欢迎你，{{ userStore.userInfo?.username }}
            </p>
            <p v-else>
              你好，欢迎使用校园食堂在线点餐系统～
            </p>
          </div>
        </div>
      </div>
      <div class="header-right">
        <!-- 已登录：显示完整导航 -->
        <template v-if="userStore.isLoggedIn">
          <button class="nav-btn" @click="goCart">购物车</button>
          <button class="nav-btn" @click="goOrders">我的订单</button>
          <button class="nav-btn" @click="goAddresses">我的地址</button>
          <button class="nav-btn" @click="goProfile">个人中心</button>
          <button class="nav-btn danger" @click="logout">退出</button>
        </template>
        <!-- 未登录：只显示登录/注册按钮 -->
        <template v-else>
          <button class="nav-btn" @click="goLogin">登录</button>
          <button class="nav-btn" @click="goRegister">注册</button>
        </template>
      </div>
    </header>

    <!-- 搜索与分类筛选 -->
    <section class="filters">
      <div class="search-wrapper">
        <span class="search-icon">🔍</span>
        <input
                v-model="keyword"
                class="search-input"
                placeholder="搜索菜品名称或描述，如“鸡排饭”“粥”"
                @keyup.enter="handleSearch"
        />
        <button class="search-btn" @click="handleSearch">搜索</button>
      </div>

      <!-- 分类：餐别 + 子分类 -->
      <div class="category-filter">
        <div class="category-header">
          <span class="category-title">按餐别筛选</span>
        </div>

        <!-- 第一行：餐别入口 -->
        <div class="category-row meal-row">
          <button
                  class="category-tag"
                  :class="{ active: selectedMealRootId === 0 && selectedCategoryId === 0 }"
                  @click="selectMealRoot(0)"
          >
            全部餐别
          </button>
          <button
                  v-for="m in mealRoots"
                  :key="m.id"
                  class="category-tag"
                  :class="{ active: selectedMealRootId === m.id }"
                  @click="selectMealRoot(m.id)"
          >
            {{ m.name }}
          </button>
        </div>

        <!-- 第二行：当前餐别的子分类 -->
        <div class="category-row child-row" v-if="childCategories.length">
          <button
                  v-for="c in childCategories"
                  :key="c.id"
                  class="category-tag child"
                  :class="{ active: selectedCategoryId === c.id }"
                  @click="selectCategory(c.id)"
          >
            {{ c.name }}
          </button>
        </div>
      </div>
    </section>

    <!-- 内容区 -->
    <main class="content">
      <div class="content-header">
        <h2>推荐菜品</h2>
        <span class="content-sub">
          精选 {{ pageInfo.totalElements }} 道校园食堂菜品
        </span>
      </div>

      <div v-if="loading" class="state-text">加载中...</div>
      <div v-else-if="error" class="state-text error">{{ error }}</div>

      <div v-else>
        <div v-if="products.length === 0" class="state-text empty">
          暂无符合条件的菜品，试试换个关键词或分类～
        </div>

        <div v-else class="product-list">
          <div
                  v-for="p in products"
                  :key="p.id"
                  class="product-card"
                  @click="goDetail(p.id)"
          >
            <div class="cover">
              <img
                      v-if="p.coverUrl"
                      :src="resolveImageUrl(p.coverUrl)"
                      :alt="p.name"
              />
              <div v-else class="cover-placeholder">
                <span>暂无图片</span>
              </div>
            </div>
            <div class="product-body">
              <h3 class="product-name" :title="p.name">{{ p.name }}</h3>
              <p class="product-desc" :title="p.description || ''">
                {{ p.description || '食堂新鲜出品，欢迎选购～' }}
              </p>
              <div class="product-footer">
                <span class="price" v-if="p.price !== undefined">
                  ￥{{ p.price.toFixed(2) }}
                </span>
                <button class="detail-btn" @click.stop="goDetail(p.id)">
                  查看详情
                </button>
              </div>
            </div>
          </div>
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
    </main>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref, computed } from 'vue';
  import { useRouter } from 'vue-router';
  import { useUserStore } from '@/stores/user';
  import { searchProducts, fetchCategories } from '@/api/product';
  import type { Product, Category, PageResponse } from '@/api/product';

  const router = useRouter();
  const userStore = useUserStore();

  const products = ref<Product[]>([]);
  const categories = ref<Category[]>([]);
  const loading = ref(false);
  const error = ref('');

  const keyword = ref('');

  // 当前选中的实际筛选分类 id（传给后端的 categoryId）
  // 0 表示不过滤分类
  const selectedCategoryId = ref<number>(0);

  // 当前选中的餐别顶级分类 id（早餐=7, 午餐=8, 晚餐=9），0 表示“全部餐别”
  const selectedMealRootId = ref<number>(0);

  const pageInfo = ref<PageResponse<Product>>({
    content: [],
    totalElements: 0,
    totalPages: 0,
    page: 0,
    size: 12,
  });

  const goProfile = () => {
    router.push('/profile');
  };

  const goOrders = () => {
    router.push('/orders');
  };

  const goCart = () => {
    router.push('/cart');
  };

  const goAddresses = () => {
    router.push('/addresses');
  };

  const logout = () => {
    userStore.clear();
    router.push('/user');
  };

  const goLogin = () => {
    router.push('/login');
  };

  // 注册也跳到登录页，登录页里切换到“注册”Tab
  const goRegister = () => {
    router.push('/login');
  };

  // 顶级分类（parentId 为 null）
  const rootCategories = computed(() =>
    categories.value.filter((c) => c.parentId === null),
  );

  // 餐别根分类：早餐/午餐/晚餐
  const mealRoots = computed(() =>
    rootCategories.value.filter((c) =>
      ['早餐', '午餐', '晚餐'].includes(c.name),
    ),
  );

  // 当前餐别的子分类列表
  const childCategories = computed(() => {
    if (!selectedMealRootId.value) return [];
    return categories.value.filter(
      (c) => c.parentId === selectedMealRootId.value,
    );
  });

  const loadCategories = async () => {
    try {
      const resp = await fetchCategories();
      if (resp.data.code === 0) {
        const all = resp.data.data || [];
        // 只保留早餐/午餐/晚餐及其子分类
        categories.value = all.filter((c) => {
          if (['早餐', '午餐', '晚餐'].includes(c.name) && c.parentId === null) {
            return true;
          }
          if (c.parentId != null) {
            const parent = all.find((p) => p.id === c.parentId);
            if (parent && ['早餐', '午餐', '晚餐'].includes(parent.name)) {
              return true;
            }
          }
          return false;
        });
      }
    } catch {
      // 分类加载失败不阻断页面
    }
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

      // 优先按子分类精确筛选
      if (selectedCategoryId.value && selectedCategoryId.value > 0) {
        params.categoryId = selectedCategoryId.value;
      } else if (selectedMealRootId.value && selectedMealRootId.value > 0) {
        // 没选子分类，但选了餐别（早餐/午餐/晚餐）→ 使用 rootCategoryId 聚合筛选
        params.rootCategoryId = selectedMealRootId.value;
      }

      const resp = await searchProducts(params);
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

  const handleSearch = () => {
    loadProducts(0);
  };

  // 选择餐别（早餐/午餐/晚餐）
  const selectMealRoot = (id: number) => {
    selectedMealRootId.value = id;
    // 全部餐别：清空分类筛选；具体餐别：只记住餐别，不设子分类 id
    selectedCategoryId.value = 0;
    loadProducts(0);
  };

  // 选择具体子分类
  const selectCategory = (id: number) => {
    selectedCategoryId.value = id;
    loadProducts(0);
  };

  const changePage = (page: number) => {
    loadProducts(page);
  };

  const goDetail = (id: number) => {
    router.push(`/product/${id}`);
  };

  onMounted(async () => {
    await loadCategories();
    await loadProducts(0);
  });

  /**
   * 图片路径解析：
   * - http/https：外链，直接用
   * - 以 / 开头：认为是项目根路径下的静态资源（如 /uploads/apple1.jpg）
   * - 其他：当作文件名，自动拼到 /uploads/ 下
   */
  const resolveImageUrl = (url: string | null) => {
    if (!url) return '';
    const u = url.trim();
    if (u.startsWith('http://') || u.startsWith('https://')) return u;
    if (u.startsWith('/')) return u;
    return `/uploads/${u}`;
  };
</script>

<style scoped>
  .user-page {
    min-height: 100vh;
    background: #f5f7fa;
    padding-bottom: 32px;
  }

  /* 顶部导航 */
  .header {
    max-width: 1120px;
    margin: 0 auto;
    padding: 14px 16px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .brand {
    display: flex;
    align-items: center;
  }

  .logo {
    width: 34px;
    height: 34px;
    border-radius: 12px;
    background: linear-gradient(135deg, #ffb347, #ff6b6b);
    color: #fff;
    font-size: 18px;
    font-weight: 700;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 10px;
  }

  .brand-text h1 {
    margin: 0;
    font-size: 18px;
    color: #303133;
  }

  .brand-text p {
    margin: 2px 0 0;
    font-size: 12px;
    color: #909399;
  }

  .header-right {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
  }

  .nav-btn {
    padding: 6px 10px;
    font-size: 13px;
    border-radius: 999px;
    border: 1px solid #dcdfe6;
    background: #ffffff;
    cursor: pointer;
    color: #606266;
    transition: all 0.15s ease;
  }

  .nav-btn:hover {
    border-color: #ff6b6b;
    color: #ff6b6b;
    background: #fff5f2;
  }

  .nav-btn.danger {
    border-color: #f56c6c;
    color: #f56c6c;
  }

  .nav-btn.danger:hover {
    background: #fef0f0;
  }

  /* 筛选区域 */
  .filters {
    max-width: 1120px;
    margin: 4px auto 12px;
    padding: 0 16px;
  }

  .search-wrapper {
    display: flex;
    align-items: center;
    background: #ffffff;
    border-radius: 10px;
    padding: 6px 6px 6px 12px;
    box-shadow: 0 4px 10px rgba(0, 0, 0, 0.04);
    margin-bottom: 10px;
    border: 1px solid #e4e7ed;
  }

  .search-icon {
    font-size: 16px;
    margin-right: 6px;
  }

  .search-input {
    flex: 1;
    border: none;
    outline: none;
    font-size: 14px;
    padding: 4px 6px;
    background: transparent;
  }

  .search-input::placeholder {
    color: #c0c4cc;
  }

  .search-btn {
    border: none;
    border-radius: 8px;
    padding: 6px 14px;
    background: #ff6b6b;
    color: #fff;
    font-size: 14px;
    cursor: pointer;
    white-space: nowrap;
  }

  .search-btn:hover {
    background: #ff4d4f;
  }

  /* 分类区域 */
  .category-filter {
    margin-top: 10px;
    padding-left: 4px;
  }

  .category-header {
    display: flex;
    align-items: center;
    margin-bottom: 4px;
  }

  .category-title {
    font-size: 13px;
    color: #909399;
  }

  .category-row {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }

  .meal-row {
    margin-top: 4px;
    margin-bottom: 6px;
  }

  .child-row {
    margin-left: 2px;
  }

  .category-tag {
    padding: 4px 12px;
    border-radius: 999px;
    border: 1px solid #e4e7ed;
    background: #ffffff;
    font-size: 13px;
    color: #606266;
    cursor: pointer;
    transition: all 0.15s ease;
  }

  .category-tag:hover {
    border-color: #ffb347;
    color: #ff6b6b;
  }

  .category-tag.active {
    background: linear-gradient(135deg, #ffb347, #ff6b6b);
    border-color: transparent;
    color: #ffffff;
  }

  .category-tag.child {
    font-size: 12px;
    padding: 3px 10px;
    border-radius: 999px;
    background: #fff7eb;
    border-color: #f5dab2;
    color: #606266;
  }

  .category-tag.child.active {
    background: #ffe4c4;
    border-color: #ffb347;
    color: #e65b00;
  }

  /* 主内容 */
  .content {
    max-width: 1120px;
    margin: 4px auto 0;
    padding: 0 16px;
  }

  .content-header {
    display: flex;
    align-items: baseline;
    gap: 8px;
    margin: 8px 0 12px;
  }

  .content-header h2 {
    margin: 0;
    font-size: 18px;
    color: #303133;
  }

  .content-sub {
    font-size: 12px;
    color: #909399;
  }

  /* 状态文本 */
  .state-text {
    text-align: center;
    margin-top: 40px;
    color: #909399;
    font-size: 14px;
  }

  .state-text.error {
    color: #f56c6c;
  }

  .state-text.empty {
    color: #c0c4cc;
  }

  /* 商品列表 */
  .product-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
    gap: 14px;
  }

  .product-card {
    background: #ffffff;
    border-radius: 12px;
    overflow: hidden;
    border: 1px solid #ebeef5;
    cursor: pointer;
    display: flex;
    flex-direction: column;
    transition: transform 0.15s ease, box-shadow 0.15s ease, border-color 0.15s ease;
  }

  .product-card:hover {
    transform: translateY(-3px);
    border-color: #ffd1b3;
    box-shadow: 0 8px 18px rgba(255, 107, 107, 0.15);
  }

  .cover {
    width: 100%;
    height: 150px;
    overflow: hidden;
    background: #f5f7fa;
  }

  .cover img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .cover-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #c0c4cc;
    font-size: 13px;
  }

  .product-body {
    padding: 10px 10px 8px;
    display: flex;
    flex-direction: column;
    gap: 4px;
  }

  .product-name {
    margin: 0;
    font-size: 14px;
    color: #303133;
    font-weight: 500;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .product-desc {
    margin: 0;
    font-size: 12px;
    color: #909399;
    height: 32px;
    overflow: hidden;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }

  .product-footer {
    margin-top: 4px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .price {
    color: #f56c6c;
    font-weight: 600;
    font-size: 14px;
  }

  .detail-btn {
    padding: 4px 10px;
    border-radius: 999px;
    border: 1px solid #ffb347;
    background: #ffffff;
    color: #e65b00;
    font-size: 12px;
    cursor: pointer;
    transition: all 0.15s ease;
  }

  .detail-btn:hover {
    background: #fff3e0;
  }

  /* 分页 */
  .pagination {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 12px;
    margin-top: 18px;
  }

  .page-btn {
    padding: 4px 10px;
    font-size: 13px;
    border-radius: 6px;
    border: 1px solid #dcdfe6;
    background: #ffffff;
    cursor: pointer;
  }

  .page-btn:hover:not(:disabled) {
    border-color: #ff6b6b;
    color: #ff6b6b;
  }

  .page-btn:disabled {
    cursor: not-allowed;
    color: #c0c4cc;
  }

  .page-info {
    font-size: 13px;
    color: #909399;
  }

  /* 小屏适配 */
  @media (max-width: 640px) {
    .header {
      flex-direction: column;
      align-items: flex-start;
      gap: 8px;
    }
    .header-right {
      width: 100%;
      justify-content: flex-start;
    }
  }
</style>