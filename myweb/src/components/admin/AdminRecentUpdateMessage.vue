<template>
  <div class="mb-3">
    <label for="exampleFormControlInput1" class="form-label">标题</label>
    <input v-model="title" type="email" class="form-control" id="exampleFormControlInput1" placeholder="写点什么。。。">
  </div>
  <div class="mb-3">
    <label for="exampleFormControlTextarea1" class="form-label">内容</label>
    <textarea v-model="content" class="form-control" id="exampleFormControlTextarea1" rows="3"></textarea>
  </div>  
  <button type="button" class="btn btn-primary" @click="submit">提交</button>
</template>

<script>
import { ref } from "vue";
import $ from 'jquery';
import { useStore } from "vuex";

export default {
  setup() {
    const store = useStore();
    let content = ref('');
    let title = ref('');
    
    const submit = () => {
      
      if (title.value === '' || content.value === '') {
        alert("请填写完整!!!");
      }
      // console.log(title.value, content.value)
      $.ajax({
        url: "http://127.0.0.1:4000/api/admin/create/recent_update/",
        type: "post",
        headers : {
          Authorization: "Bearer " + store.state.user.token,
        },
        data: {
          "title": title.value,
          "content": content.value
        },
        success: function(resp) {
          if (resp.success_message === "success"){
            alert("提交成功!!!")
          } else {
            alert("提交失败!!!")
          }
        }
      })
    }
    
    return {
      content,
      title,
      submit
    }
  }
}


</script>

<style>

</style>