<template>
    <div class="gamewaiting" scroll = no>
        <div class="game-menu-field-img">
            <img src="@/assets/images/utils/table.png" alt="">
        </div>
        <div class="game-menu-field">
            <div @click="click_play_single_mode" class="game-menu-field-item ac-game-menu-field-item-single-mode" >
                单人模式
            </div>
            <br>
            <div @click="click_plyer_Multiplayer_mode" class="game-menu-field-item ac-game-menu-field-item-multi-mode">
                联机模式
            </div>
        </div>
    </div>
</template>

<script>
import { useStore } from 'vuex';


export default {
    setup() {
        const store = useStore();
        const click_play_single_mode = () => {
            store.commit("updateMeAHP", 3);
            store.commit("updateMeBHP", 3);
            store.commit("updateStatus","matching_waiting");
            store.commit("updateMode", "single");

        }
        const click_plyer_Multiplayer_mode = () => {
            store.commit("updateMeAHP", 3);
            store.commit("updateStatus","matching_waiting");
          store.commit("updateMode", "muti");
        }

        return {
            click_play_single_mode,
            click_plyer_Multiplayer_mode,
        };
    }
}

</script>

<style scoped>
div.gamewaiting {
    width: 100%;
    height: 100%;
    user-select: none;
}

div.game-menu-field-img{
    position: relative;
    top: 10%;
    display: flex;
    justify-content: center;
    align-items: center;
}

div.game-menu-field{
    width: 20vw;
    position: relative;
    top: 20%;
    left: 10%;

}

div.game-menu-field-item {
    color: white;
    height: 6vh;
    width: 18vw;
    font-size: 4vh;
    font-style: italic;
    
    text-align: center;
    background-color: rgba(39,21,28, 0.3);
    border-radius: 10px;
    letter-spacing: 0.5vw;/*字体间距*/
    cursor: pointer;/*鼠标状态*/
}

</style>
