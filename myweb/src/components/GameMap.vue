<template>
    <div class="gamemap" ref = "parent" @keydown.enter="showDiv" @keydown.esc="hideDiv">
        <canvas ref = "canvas" tabindex="0" ></canvas>
        <div class="ac-game-chat-field"  v-if="store.state.game.mode === 'muti'">
            <!-- && store.state.game.mode === 'muti' -->
            <div class="ac-game-chat-field-history" ref="messageDiv"  >
                <div v-if="messages.length !== 0 || is_active_chat">
                    <div class="history" style="color: black;">历史记录</div>  
                    <div v-for="message in messages" :key="message.id" class="ac-game-chat-field-message" >
                        <div v-if="message.sender === 'me'" class="message right">我：{{ message.text }}</div>
                        <div v-else class="message left">队友：{{message.text }}</div>
                    </div>
                </div>
            </div>
            <input type="text" class="ac-game-chat-field-input" placeholder="想说点什么呢？"   ref="messageInput" v-model="newMessage" @keydown.enter="sendMessage('me')" v-show="is_active_chat" >
        </div>
    </div>    
</template>

<script>
import { onMounted, ref} from 'vue';
import { GameMap } from '@/assets/script/GameMap.js';
import { useStore } from 'vuex';
import { watchEffect, } from 'vue';
export default {
    setup() {
        let parent = ref(null);
        let canvas = ref(null);
        let is_active_chat = ref(false);
        let messages = ref([]);
        let newMessage = ref('');
        const messageDiv = ref(null);
        const messageInput = ref(null);
        let currentUser = ref('me');
        const store = useStore();
        let socket = store.state.game.socket;
        onMounted(() => {
            new GameMap(canvas.value.getContext('2d'),parent.value, store);
        })

        const receice_message = (e) => {
            newMessage.value = e;
            sendMessage('no');
        }

        watchEffect(() => {
            if (store.state.game.opponent_msg !== '')
                receice_message(store.state.game.opponent_msg)
        })

        const showDiv = () => {
            is_active_chat.value = true;
            messageInput.value.focus();
        }
        const hideDiv = () => {
            is_active_chat.value = false;
            canvas.value.focus();
        }
        const sendMessage = (e) => {
            if (e === 'me') {
                currentUser.value = 'me';
                socket.send(JSON.stringify({
                    'event' : "send_to_message",
                    'opponent_userid' : store.state.game.opponent_userid,
                    'new_message' : newMessage.value
                }));
            } else {
                currentUser.value = 'no';
                store.commit("updateOpponentMessage", '');
            }
            if (newMessage.value !== '') {
                messages.value.push({
                    id: messages.value.length + 1,
                    text : newMessage.value,
                    sender: currentUser.value
                })
                messageDiv.value.scrollTop = messageDiv.value.scrollHeight;
            }

            newMessage.value = '';
        }
        return {
            store,
            parent,
            canvas,
            is_active_chat,
            showDiv,
            hideDiv,
            messages,
            newMessage,
            sendMessage,
            messageDiv,
            messageInput,
            currentUser,
            receice_message
        }
    }
}

</script>

<style>
div.gamemap{
    width: 100%;
    height: 92%;
    display: flex;
    justify-content: center;
    align-items: center;
}



.ac-game-chat-field-history{
    Text-align:right;
    position:absolute;
    top:50%;
    left:20%;
    transform:translate(300%,0%);
    width:20%;
    height:32%;
    color:skyblue;
    font-size:3vh;
    padding:5px;
    overflow-y: scroll;
    background-color: rgba(255,192,203,0.2); /* 可以根据需要设置背景色 */
}

.history{
    transform:translate(-60%,0%);
    right: 20%;
  position: sticky;
  top: 0;

}

.ac-game-chat-field-history::-webkit-scrollbar{
    width:0;
}

div.ac-game-chat-field-message{
    display: flex;
    /* justify-content: flex-end; */
}

.ac-game-chat-field-input{
    position:absolute;
    top:86%;
    left:20%;

    transform:translate(300%,100%);

    width:20%;
    height:3vh;

    color:white;
    font-size:2vh;

    background-color:rgba(222, 225 ,230,0.2);

}
div.message {
  border-radius: 5px;
}

div.right {
  color: white;
  text-align:right;
  width: 100%;
}

div.left {
  color: black;
}

</style>