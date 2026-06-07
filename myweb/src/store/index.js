import { createStore } from 'vuex'
import ModuleGame from "./game";
import ModuleUser from "./user";
import ModuleEnemy from "./enemy";
import ModuleTankSkin from "./tankskin";

export default createStore({
  state: {
    title: "",
    background: "",
  },
  getters: {
  },
  mutations: {
    updateWebMessage(state, resp) {state.title = resp.title; state.background = resp.background;},
    updateWebTitle(state, title) {state.title = title;},
    updateWebBackground(state, background) {state.background = background;}
  },
  actions: {
  },
  modules: {
    game: ModuleGame,
    user: ModuleUser,
    enemy : ModuleEnemy,
    tankskin: ModuleTankSkin,
  }
})
