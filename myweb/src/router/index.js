import { createRouter, createWebHistory } from 'vue-router'
import GameView from '@/views/game/GameView'
import RecordView from '@/views/record/RecordView'
import RankListView from '@/views/ranklist/RankListView'
import NotFound from '../views/error/NotFound'
import UserAccountLoginView from '@/views/user/account/UserAccountLoginView';
import UserAccountRegisterView from '@/views/user/account/UserAccountRegisterView';
import PersonalSpaceView from '@/views/user/personCenter/PersonalSpaceView';
import UserAdminHomeView from '@/views/user/admin/UserAdminHomeView';

import store from '@/store/index'
import SkinStore from '@/views/store/SkinStore.vue'
import SkillStore from '@/views/skill/SkillStore.vue'
import HelpView from '@/views/help/HelpView.vue'

const routes = [
  {
    path: "/",
    name: "home",
    redirect: "/game/",
    meta: {
      requestAuth: true,
    }
  },
  {
    path: "/admin/home/",
    name: "admin_home_index",
    component: UserAdminHomeView,
    meta: {
      requestAuth: true,
    }
  },
  {
    path: "/game/",
    name: "game_index",
    component: GameView,
    meta: {
      requestAuth: true,
    }
  },
  {
    path: "/record/",
    name: "record_index",
    component: RecordView,
    meta: {
      requestAuth: true,
    }
  },
  {
    path: "/ranklist/",
    name: "ranklist_index",
    component: RankListView,
    meta: {
      requestAuth: true,
    }
  },
  {
    path: "/skinstore/",
    name: "skinstore_index",
    component: SkinStore,
    meta: {
      requestAuth: true,
    }
  },
  {
    path: "/skillstore/",
    name: "skillstore_index",
    component: SkillStore,
    meta: {
      requestAuth: true,
    }
  },
  {
    path: "/helpview/",
    name: "helpview_index",
    component: HelpView,
    meta: {
      requestAuth: true,
    }
  },
  {
    path: "/space/",
    name: "space_index",
    component: PersonalSpaceView,
    meta: {
      requestAuth: true,
    }
  },
  {
    path: "/user/account/login/",
    name : "user_account_login",
    component: UserAccountLoginView,
    meta: {
      requestAuth: false,
    }
  },
  {
    path: "/user/account/register/",
    name: "user_account_register",
    component: UserAccountRegisterView,
    meta: {
      requestAuth: false,
    }
  },
  {
    path: "/404/",
    name: "404",
    component: NotFound,
    meta: {
      requestAuth: false,
    }
  },
  {
    path: "/:catchAll(.*)",
    redirect: "/404/"
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach ((to, from, next) => {
  if (to.meta.requestAuth && !store.state.user.is_login) {
    next({name: "user_account_login"});
  } else {
    next();
  }
});

export default router
