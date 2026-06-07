<template>
    <div class="gamemap-hp-enemycount">
        <div class="tank-HP">
            <div class="tank-HP-img">
                <div class="mode-single-playing" v-if="$store.state.game.mode === 'single'">
                    <div class="tank-HP-img-p">HP: </div>
                    <div v-for="id in HpA" :key="id">
                        <img src="@/assets/images/HP/HP.png" alt="">
                    </div>
                </div>
                <div class="mode-mult-playing" v-if = "$store.state.game.mode === 'muti'">
                    <div class="tank-HP-img-me-A">
                        <div class="tank-HP-img-p">{{ A }}:</div>
                        <div v-for="id in HpA" :key="id">
                            <img src="@/assets/images/HP/HP.png" alt="">
                        </div>
                    </div>
                    <div class="tank-HP-img-me_B">
                        <div class="tank-HP-img-p">{{ B }}:</div>
                        <div v-for="id in HpB" :key="id">
                            <img src="@/assets/images/HP/HP.png" alt="">
                        </div>
                    </div>
                </div>
            </div>
        </div>
        <div class="tank-enemy-count">
            敌人数量：{{ $store.state.game.enemy_count }}
        </div>
        <div class="game-over-time">
            剩余时间：{{ parseInt($store.state.game.game_over_time / 60) }} 分 {{$store.state.game.game_over_time % 60}} 秒
        </div>
    </div>
    <GameMap/>
</template>

<script>

import GameMap from "@/components/GameMap.vue";
import { useStore } from "vuex";
import { watchEffect, } from 'vue';
import { ref } from 'vue';
export default {
    components: {
        GameMap
    },
    setup () {
        const store = useStore();
        let A = "";
        let B = "";

        
        let HpA = ref(0);
        let HpB = ref(0);
        HpA.value = store.state.game.meA_HP;
        watchEffect(() => {
            HpA.value = store.state.game.meA_HP;
            if (store.state.game.mode === 'muti') {
                HpB.value = store.state.game.meB_HP;
            }
        })

        A = store.state.user.username;
        B = store.state.game.opponent_username;

        return {
            A,
            B,
            HpA,
            HpB
        }
    }   
}

</script>

<style scoped>


div.tank-HP {
    width: 20vh;
    float:left;
}

img {
    margin-top: 9px;
    width: 4vh;
    height: 4vh;
}

div.tank-HP-img {
    display: flex;
    width: 10vh;
}

div.tank-enemy-count {
    float:right;
    color: red;
    font-size: 4vh;
    margin-left: 20px;
    width: 25vh;
}

div.tank-HP-img-p {
    color: red;
    font-size: 4vh;
}

div.mode-single-playing {
    display: flex;
}

div.tank-HP-img-me-A {
    width: 40vh;
    height: 5vh;
    display: flex;
}

div.tank-HP-img-me_B {
    width: 40vh;
    height: 5vh;
    display: flex;
}

div.mode-mult-playing{
    display: flex;
}

.game-over-time {
    float:right;
    color: red;
    font-size: 4vh;
    width: 45vh;
}

</style>