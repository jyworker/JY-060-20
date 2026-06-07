<template>
    <div class="overground">
        <div class="overground-field">
            <img src="https://cdn.acwing.com/media/article/image/2021/12/17/1_8f58341a5e-win.png" alt="" v-if = "$store.state.game.loser === 'win' ">
            <img src="https://cdn.acwing.com/media/article/image/2021/12/17/1_9254b5f95e-lose.png" alt="" v-if = "$store.state.game.loser === 'loser'" >  
            <div class="result-board-btn">
                <button @click="restart" type="button" class="btn btn-warning btn-lg">
                    再来！
                </button>
            </div>
        </div>
    </div>
</template>

<script>
import { useStore } from 'vuex';
import $ from 'jquery';

export default {
    setup() {
        const store = useStore();
        let xloser = "";

        if (store.state.game.loser === "win") {
            xloser = "玩家";
        } else {
            xloser = "机器人";
        }
        
        $.ajax({
            url: "http://127.0.0.1:4000/api/add/record/",
            type: "post",
            headers : {
                    Authorization: "Bearer " + store.state.user.token,
            },
            data: {
                usernameA : store.state.user.username,
                usernameB : store.state.game.opponent_username,
                difficulty: store.state.game.difficulty,
                mode : store.state.game.mode,
                loser : xloser,
                win_loser: store.state.game.loser
            },
            success(resp) {
                    if (resp.errormessage === "success") {
                        console.log(resp);
                    } 
                },
                error(resp) {
                    console.log(resp);
                }
        })

        const restart = () => {
            store.commit("updateStatus", "waiting");
            console.log(store.state.game.status);
            store.commit("updateMode", "none");
            store.commit("updateLoser", "none");
        };
        return {
            restart,
        };
    }
}

</script>

<style>
div.overground{
    width:60vw;
    height: 70vh;
    background:rgb(50,50,50,0.5);
    margin: 40px auto;
}

div.overground-field {
    height: 70vh;
    width:  40vw;
    margin: auto;
}

div.overground-field > img {
    height: 70vh;
    width:  40vw;
}

div.result-board-btn{
    padding-top: 4vh;
    text-align: center;
}

</style>