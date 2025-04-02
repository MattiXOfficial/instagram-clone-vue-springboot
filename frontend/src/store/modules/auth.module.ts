import AuthService from "../../services/AuthService"; // Vérifie le bon chemin d'import

interface User {
  username: string;
  password: string;
  email: string;
}

interface State {
  status: { loggedIn: boolean };
  user: User | null;
}

const user = JSON.parse(localStorage.getItem("user") || "null");

const state: State = user
  ? { status: { loggedIn: true }, user }
  : { status: { loggedIn: false }, user: null };

const mutations = {
  loginSuccess(state: State, user: User) {
    state.status.loggedIn = true;
    state.user = user;
  },
  loginFailure(state: State) {
    state.status.loggedIn = false;
    state.user = null;
  },
  logout(state: State) {
    state.status.loggedIn = false;
    state.user = null;
  },
  registerSuccess(state: State) {
    state.status.loggedIn = false;
  },
  registerFailure(state: State) {
    state.status.loggedIn = false;
  }
};

const actions = {
  async login({ commit }: any, user: User) {
    try {
      const response = await AuthService.login(user.username, user.password);
      commit("loginSuccess", response);
      return Promise.resolve(response);
    } catch (error) {
      commit("loginFailure");
      return Promise.reject(error);
    }
  },
  logout({ commit }: any) {
    AuthService.logout();
    commit("logout");
  },
  async register({ commit }: any, user: User) {
    try {
      await AuthService.register(user.username, user.email, user.password);
      commit("registerSuccess");
      return Promise.resolve();
    } catch (error) {
      commit("registerFailure");
      return Promise.reject(error);
    }
  }
};

export default {
  namespaced: true,
  state,
  mutations,
  actions
};
