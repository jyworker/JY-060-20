<template>
  <NavBar/>
  <router-view/>   
</template>

<script>
import NavBar from '@/components/NavBar.vue'
import "bootstrap/dist/css/bootstrap.min.css"
import "bootstrap/dist/js/bootstrap"
import { onMounted } from 'vue';
import { useStore } from 'vuex';
import $ from 'jquery';

export default{
  components:{
    NavBar
  },
  setup(){
    const store = useStore();
    onMounted(() => {
      $.ajax({
            url: "http://127.0.0.1:4000/api/user/getWebInfo/",
            type: "get",
            success(resp){
              if (resp.success_message === "success") {
                  store.commit("updateWebMessage", {
                      ...resp,
                  });
                  document.documentElement.style.setProperty('--background_img_url', "url("+resp.background+")");
              }
            }
          });
    })
  },
}

</script>

<style> 
* {
    margin: 0;
    padding: 0;
}
:root {
  --background_img_url: url("https://cdn.acwing.com/media/article/image/2024/04/03/121373_5c679686f1-background.png");
}
body{
  background-image: var(--background_img_url);
  background-size: cover;
  overflow-y: hidden;
}
</style>
