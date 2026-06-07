<template>
    <div class="matchground">
        <div class="row">
          <div class="col-4">
              <div class="user-photo">
                  <img :src="$store.state.user.photo" alt="">
              </div>
              <div class="user-username">
                  {{ $store.state.user.username }}
              </div>
          </div>
          <div class="col-4">
              <div class="user-select-bot">
                  <select v-model="difficulty" class="form-select" aria-label="Default select example">
                      <option selected value="simple">简单</option>
                      <option value="simple">简单</option>
                      <option value="normal">一般</option>
                      <option value="hard">炼狱</option>
                  </select>
              </div>
          </div>
          <div class="col-4">
              <div v-if="$store.state.game.mode === 'muti'">
                  <div class="user-photo">
                    <img :src="$store.state.game.opponent_photo" alt="">
                  </div>
                  <div class="user-username">
                    {{ $store.state.game.opponent_username }}
                  </div>
              </div>
              <div v-else>
                  <div class="user-photo">
                    <img src="/assets/images/robot/robot.png" alt="">
                  </div>
                  <div class="user-username">
                    机器人
                  </div>
              </div>
          </div>
            <div class="col-12" style="text-align:center; padding-top: 15vh;" >
                <button v-if="$store.state.game.mode === 'muti'" @click="click_match_info" type="button" class="btn btn-warning btn-lg">{{match_btn_info_text}}</button>
                <button v-else @click="click_match_info" type="button" class="btn btn-warning btn-lg">开始游戏</button>
            </div>
        </div>
    </div>
</template>

<script>
import { ref } from 'vue';
import { useStore } from 'vuex';

export default {
    setup() {
        const store = useStore();
        let match_btn_info_text = ref("开始匹配");
        let difficulty = ref("simple");
        const click_match_info = () => {
            store.commit("updateDifficulty", difficulty.value);
            if (store.state.game.mode === "single") {
              store.commit("updateStatus","playing");
            } else {
              if (match_btn_info_text.value === "开始匹配") {
                match_btn_info_text.value = "取消";
                store.state.game.socket.send(JSON.stringify({
                  event : "start-matching",
                  difficulty : difficulty.value
                }));
              }
              else {
                match_btn_info_text.value = "开始匹配";
                store.state.game.socket.send(JSON.stringify({
                  event : "stop-matching"
                }));
                store.commit("updateOpponentDefault")
              }
            }
        }
        return {
            match_btn_info_text,
            click_match_info,
            difficulty,
        }

    }
}

</script>

<style scoped>

div.user-photo{
    text-align: center;
    padding-top: 10vh;
}
div.user-photo > img {
    border-radius: 50%;
    width: 20vh;
}
div.user-username {
    text-align: center;
    font-size: 24px;
    font-weight: 600;
    color: white;
    padding-top: 2vh;
}

div.matchground{
    width:60vw;
    height: 70vh;
    background:rgb(50,50,50,0.5);
    margin: 40px auto;
}

button {
    height: 8vh;
    width: 10vw;
}
div.user-select-bot {
  padding-top: 20vh;
}
div.user-select-bot > select {
  width:60%;
  margin: 0 auto;
}

</style>
