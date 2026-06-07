<template>
    <div class="gameview-playground" scroll = no>
        <GameWaiting v-if="$store.state.game.status === 'waiting'"/>
        <PlayGround v-if="$store.state.game.status === 'playing'"/>
        <GameMatching v-if = "$store.state.game.status === 'matching_waiting'"/>
        <GameOver v-if = "$store.state.game.status === 'over'"/>
    </div>
</template>

<script>
import GameWaiting from '@/components/GameWaiting.vue'
import GameMatching from '@/components/GameMatching.vue'
import GameOver from '@/components/GameOver.vue'
import PlayGround from '@/components/PlayGround.vue'
import { onMounted, onUnmounted } from 'vue';
import { useStore } from 'vuex';
import { setOpImg } from '@/assets/script/config';
import router from '@/router';

export default{
    components: {
        PlayGround,
        GameWaiting,
        GameMatching,
        GameOver,
    },
    setup() {
        const store = useStore();
        const socketUrl = `ws://127.0.0.1:4000/websocket/${store.state.user.token}/`;

        let socket = null;
        store.commit("updateLoser","none");

        if (store.state.user.user_status === "0") {
            onMounted(() => {
                router.push({name : 'admin_home_index'});
            })
        } else {
            console.log(store.state.user.gameParameter)
            onMounted(() => {
                socket = new WebSocket(socketUrl);
                socket.onopen = () => {
                    console.log("connection");
                    store.commit("updateSocket", socket);
                }
                socket.onmessage = msg => {
                    const data = JSON.parse(msg.data);
                    if (data.event === "success_matching") {
                        store.commit("updateStartWhere", data.left_or_right);
                        store.commit("updateOpponent",{
                            opponent_userid : data.opponent_userid,
                            opponent_username : data.opponent_username,
                            opponent_photo : data.opponent_photo,
                        });
                        store.commit("setOpTankSkin", {...data});
                        
                        setOpImg(data.opskinId);

                        store.commit("updateWater_Wall_Map",data.water_wall_map);
                        setTimeout(() => {
                            store.commit("updateStatus", "playing");
                        }, 2000)
                        store.commit("updateMode", "muti");
                    }
                }
                socket.onclose = () => {
                    console.log("disconnection");
                    store.commit("updateStatus", "waiting");
                }
            });
            onUnmounted(() => {
                socket.close();
                store.commit("updateStatus","waiting");
            });
        }



    }
}

</script>

<style scoped>
div.gameview-playground{
    width: 70vw;
    height: 90vh;
    margin: 20px auto;
    overflow-y: hidden;
}
</style>