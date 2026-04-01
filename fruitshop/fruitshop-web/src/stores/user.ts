import { defineStore } from 'pinia';
import type { LoginResponse } from '@/api/auth';

interface UserState {
token: string | null;
userInfo: LoginResponse | null;
}

export const useUserStore = defineStore('user', {
state: (): UserState => ({
    token: localStorage.getItem('token'),
    userInfo: null,
  }),

  getters: {
    // 是否已登录：只要本地有 token 就认为已登录
    isLoggedIn: (state) => !!state.token,
  },

  actions: {
    setLoginInfo(payload: LoginResponse) {
      this.token = payload.token;
      this.userInfo = payload;
      if (payload.token) {
        localStorage.setItem('token', payload.token);
      }
    },
    clear() {
      this.token = null;
      this.userInfo = null;
      localStorage.removeItem('token');
    },
  },
});