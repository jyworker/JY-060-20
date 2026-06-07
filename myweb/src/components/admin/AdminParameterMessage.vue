<template>
    <div class="tab-pane fade show active" id="home-tab-pane" role="tabpanel" aria-labelledby="home-tab" tabindex="0">
        <table class="table table-striped table-hover" style="text-align: center;">
            <thead>
                <div class="thead-title" style="display: flex;">
                    <div style="width: 15vw;">参数名称</div >
                    <div  style="width: 20vw;">参数</div >
                </div>
            </thead>
            <tbody class="sroll" v-for="record in records" :key="record.skinIdid">    
                <div class="input-group mb-3">
                <span class="input-group-text" style="width: 15vw;">{{ record.name }}</span>
                <input v-model="record.value" type="text" class="form-control" aria-label="Amount (to the nearest dollar)">
                <span class="input-group-text"><button  type="button" class="btn btn-outline-primary"  @click="modifyGameConfige(record)">修改</button></span>
                </div>
            </tbody>
        </table>
    </div>
</template>

<script>
import { ref } from "vue";
import $ from 'jquery';
import { useStore } from "vuex";

export default {
  setup() {
    const store = useStore();
    let records = ref([]);
    
    let gameConfig = store.state.user.gameParameter
    let keys = Object.keys(gameConfig);
    for (let i = 0; i < keys.length; i ++) {
      records.value.push({
        name: keys[i],
        value: gameConfig[keys[i]]
      })
    }
    const modifyGameConfige = (e) => {
      console.log(e)
      let name = e.name;
      let value = e.value;
      gameConfig[name] = value;
      localStorage.getItem("GameConfig", JSON.stringify(gameConfig));
      $.ajax({
        url: "http://127.0.0.1:4000/api/admin/update/game/info/",
        type: "post",
        headers : {
          Authorization: "Bearer " + store.state.user.token,
        },
        data: {
          "name": e.name,
          "value": e.value
        },
        success(resp){
          if (resp.success_message === "success") {
            alert('修改成功！！！');
          } else {
            alert('修改失败！！！')
          }
        },
        error(resp) {
          alert(resp)
        }
      });
    }
    return {
      modifyGameConfige,
      records
    }
  }
}

</script>

<style scoped>
div.content-field{
    margin-top:20px;
}
.tab-pane{
    /* width: 60vw; */
    height: 65vh;
    overflow-y: scroll;
}
</style>