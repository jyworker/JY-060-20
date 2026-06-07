<template>
    <ContentField>
      <div class="accordion" id="accordionPanelsStayOpenExample" style="height: 70vh;">
        <div class="accordion-item" v-for="record in records" :key="record.id">
          <h2 class="accordion-header" id="panelsStayOpen-headingOne111">
            <button :class="record.id === 0 ? 'accordion-button' : 'accordion-button collapsed'" type="button" data-bs-toggle="collapse" :data-bs-target="'#target'+record.id" aria-expanded="true" aria-controls="panelsStayOpen-collapseOne">
              {{ record.createTime }}
            </button>
          </h2>
          <div :id="'target' + record.id" :class="record.id === 0 ? 'accordion-collapse collapse show' : 'accordion-collapse collapse'" aria-labelledby="panelsStayOpen-headingOne">
            <div class="accordion-body">
              <strong>{{ record.title }}</strong> {{record.content}}
            </div>
            <div class="button-delete clearfix" v-if = "$store.state.user.user_status === '0'">
              <button type="button" class="btn btn-outline-danger float-end" style="width: 100px" @click="delete_update_record(record.id)">删除</button>
            </div>
          </div>
        </div>
      </div>
    </ContentField>   
</template>

<script>
import ContentField from '@/components/ContentField.vue'
import {ref} from "vue";
import $ from "jquery";
import {useStore} from "vuex";

export default{
   components: {
       ContentField
   },
   setup() {
     const store = useStore()
     let records = ref([]);
     
     // eslint-disable-next-line no-unused-vars
     let total_records = 0;
     
     const pull_page = () => {
       console.log(2222);
       $.ajax({
         url: "http://127.0.0.1:4000/api/record/recentUpdate/",
         type: "post",
         headers: {
           Authorization: "Bearer " + store.state.user.token,
         },
         data: {
           page : 0
         },
         success(resp) {
           console.log(resp);
           records.value = resp.record;
           total_records = resp.record_count;
         },
       })
     }

     pull_page();
     
     const delete_update_record = (id) => {
       $.ajax({
         url: "http://127.0.0.1:4000/api/admin/delete/recent_update/",
         type: "post",
         headers: {
           Authorization: "Bearer " + store.state.user.token,
         },
         data: {
           id : id
         },
         success(resp) {
           if (resp.success_message === 'success') {
             alert("删除成功");
             pull_page();
           } else {
             alert("删除失败");
           }
         },
       })
     }
     return {
       records,
       delete_update_record
     }
   }
}
</script>

<style scoped>
.accordion{
  overflow-y: scroll;
}
</style>
