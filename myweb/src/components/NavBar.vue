<template>
<nav class="navbar navbar-expand-lg navbar-light bg-light">
  <div class="container">
    <router-link class="navbar-brand" :to="{name:'home'}">{{ store.state.title }}</router-link>
    <div class="collapse navbar-collapse" id="navbarText">
      <ul class="navbar-nav me-auto mb-2 mb-lg-0" >
        <li class="nav-item" v-if = "$store.state.user.user_status !== '0'">
          <router-link :class=" route_name == 'game_index' ? 'nav-link active': 'nav-link'" :to="{name:'game_index'}">首页</router-link>
        </li>
        <li class="nav-item" v-if = "$store.state.user.user_status !== '0'">
          <router-link :class=" route_name == 'record_index' ? 'nav-link active': 'nav-link'" :to="{name:'record_index'}">对局列表</router-link>
        </li>
        <li class="nav-item" v-if = "$store.state.user.user_status !== '0'">
          <router-link :class=" route_name == 'ranklist_index' ? 'nav-link active': 'nav-link'" :to="{name:'ranklist_index'}">排行榜</router-link>
        </li>
        <li class="nav-item" v-if = "$store.state.user.user_status !== '0'">
          <router-link :class=" route_name == 'skinstore_index' ? 'nav-link active': 'nav-link'" :to="{name:'skinstore_index'}">皮肤商城</router-link>
        </li>
        <li class="nav-item" v-if = "$store.state.user.user_status !== '0'">
          <router-link :class=" route_name == 'skillstore_index' ? 'nav-link active': 'nav-link'" :to="{name:'skillstore_index'}">特殊技能</router-link>
        </li>
        <li class="nav-item">
          <router-link :class=" route_name == 'helpview_index' ? 'nav-link active': 'nav-link'" :to="{name:'helpview_index'}">最近更新</router-link>
        </li>
      </ul>
      <ul class="navbar-nav" v-if = "$store.state.user.is_login">
        <li class="nav-item dropdown">
          <a class="nav-link dropdown-toggle" href="#" id="navbarDropdown" role="button" data-bs-toggle="dropdown" aria-expanded="false">
            {{ $store.state.user.username }}
          </a>
          <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
            <li><router-link class="dropdown-item" :to="{name:'space_index'}">个人中心</router-link></li>
            <li><a class="dropdown-item" href="#" @click="exit_click">退出</a></li>
          </ul>
        </li>
      </ul>
      <ul class="navbar-nav" v-else-if = "!$store.state.user.pulling_info">      
        <li class="nav-item">
          <div class="navbar-nav-login-add-register-btn">
            <router-link class="nav-lick" :to = "{name: 'user_account_login'}" role="button"> 
            登录
            </router-link>
          </div>
        </li>   
        &nbsp;/&nbsp; 
        <li class="nav-item">
          <div class="navbar-nav-login-add-register-btn">
            <router-link class="nav-lick" :to = "{name: 'user_account_register'}" role="button"> 
            注册
            </router-link>
          </div>
        </li>
      </ul>
    </div>
  </div>
</nav>
</template>

<script>
import { useRoute } from "vue-router";
import { computed } from "vue";//实时计算
import { useStore } from "vuex";

export default{
  setup() {
    const store = useStore();
    const route = useRoute();
    let route_name = computed(() => route.name);//得到当前的是在哪个页面

    const exit_click = () => {
      store.dispatch("logout");
    }    

    return {
      store,
      route_name,
      exit_click,
    }
  }
}

</script>

<style scoped>
div.navbar-nav-login-add-register-btn > a {
  color:#212529;
  text-decoration: none;
}

</style>
