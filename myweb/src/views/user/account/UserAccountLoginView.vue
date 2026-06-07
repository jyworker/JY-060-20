<template>
    <ContentField v-if="!$store.state.user.pulling_info">
        <div class="row justify-content-md-center">
            <div class="col-3">
                <form @submit.prevent="login">
                    <div class="mb-3">
                    <label for="username" class="form-label">用户名</label>
                        <input v-model="username" type="text" class="form-control" id="username" placeholder="请输入用户名">
                    </div>
                    <div class="mb-3">
                    <label for="password" class="form-label">密码</label>
                        <input v-model="password" type="password" class="form-control" id="password" placeholder="请输入密码">
                    </div>
                    <div class="mb-3">
                        <label for="password" class="form-label">验证码</label>
                        <div class="mb-input-code-div">
                            <input v-model="code" type="text" class="form-control from-control-img" id="code" placeholder="请输入验证码">
                            <img class="img-code-uuid" :src="kaptchaSrc" alt="" @click="getKaptcha">
                        </div>

                    </div>
                    <span class="mb-1 label label-danger" style="color: red">{{ success_message }}</span>
                    <button type="submit" class="btn btn-primary">提交</button>
                </form>
            </div>
        </div>
    </ContentField> 
</template>

<script>
import ContentField  from '@/components/ContentField.vue';
import { useStore } from 'vuex';
import { ref , onMounted } from 'vue';
import { uuid } from 'vue-uuid';
import router from '@/router';
import $ from 'jquery';
import { setImg } from '@/assets/script/config';

export default {
    components: {
        ContentField,
    },
    setup() {
        const store = useStore();
        let username = ref('');
        let password = ref('');
        let code = ref('');
        let success_message = ref('');
        let code_uuid = ref('');
        let kaptchaSrc = ref('');

        //console.log(store.state.user.pulling_info);
        const jwt_token = localStorage.getItem("jwt_token");

        const getTankSkinInfo = () => {
            let skinId = store.state.user.usingTankSkin;
            $.ajax({
                url: "http://127.0.0.1:4000/api/store/get/tankskin/",
                type: "post",
                headers: {
                    Authorization: "Bearer " + store.state.user.token,
                },
                data: {
                    skinId : skinId
                },
                success(resp) {
                    if (resp.success_message === "success") {
                        store.commit("setTankSkin", {...resp});
                        setImg(parseInt(resp.skinId));
                    } else {
                        alert("错误！");
                    }
                },
                error(resp) {
                    console.log(resp)
                }
            })
        }

        if(jwt_token) {
            store.commit("updateToken", jwt_token);
            store.dispatch("getinfo",{
                success(){
                    getTankSkinInfo();
                    router.push({name : 'home'});
                    store.commit("updatePullinginfo",false);
                },
                error(){
                    store.commit("updatePullinginfo",false);
                }
            })
            store.dispatch("getSkillSettings")
            store.dispatch("setGameConfig")
        }else{
          store.commit("updatePullinginfo",false);
        }
        
        const login = () => {
            success_message.value = "";
            store.dispatch("login",{
                username : username.value,
                password : password.value,
                uuid : code_uuid.value,
                code : code.value,
                success() {
                    store.dispatch("getinfo",{
                        success() { 
                            if (store.state.user.user_status === "0") {
                                router.push({name : 'admin_home_index'});
                                getTankSkinInfo();
                            }
                            else {
                                store.dispatch("getSkillSettings");
                                store.dispatch("setGameConfig");
                                router.push({name : 'home'});   
                            }
                        }
                    });
                },
                error(resp){   
                    success_message.value = resp;
                    getKaptcha(); 
                }
            })
        }
        onMounted(() => {
            getKaptcha();
        });

        const getKaptcha = () => {
            code_uuid.value = uuid.v4();
            kaptchaSrc.value = "http://127.0.0.1:4000/api/kaptcha.jpg/?uuid=" + code_uuid.value;
        }


        return {
            username,
            password,
            code,
            success_message,
            login,
            getKaptcha,
            kaptchaSrc
        }
    }
}

</script>

<style scoped>

button {
    width: 100%;
}
div.error-message{
    color:red;
}

div.mb-input-code-div{
    display: flex;
}

img.img-code-uuid{
    height: 50px;
    width: 100px;
}

span.label-danger {
    display: inline-block;
}

</style>