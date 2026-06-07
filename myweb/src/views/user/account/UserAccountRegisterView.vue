<template>
    <ContentField>
        <div class="row justify-content-md-center">
            <div class="col-3">
                <form @submit.prevent="register">
                    <div class="mb-3">
                    <label for="username" class="form-label">用户名</label>
                    <input v-model="username" type="text" class="form-control" id="username" placeholder="请输入用户名">
                    </div>
                    <div class="mb-3">
                    <label for="password" class="form-label">密码</label>
                    <input v-model="password" type="password" class="form-control" id="password" placeholder="请输入密码">
                    </div>
                    <div class="mb-3">
                        <label for="password" class="form-label">确认密码</label>
                        <input v-model="confirmPassword" type="password" class="form-control" id="password" placeholder="请输入密码">
                    </div>
                    <div class="error-message">{{ success_message }}</div>
                    <button type="submit" class="btn btn-primary">提交</button>
                </form>
            </div>
        </div>
    </ContentField> 
</template>

<script>
import ContentField from '@/components/ContentField.vue';
import { useStore } from 'vuex';
import { ref } from 'vue';
import $ from 'jquery';
import router  from '@/router/index';

export default {
    components: {
        ContentField
    },
    setup() {
        const store = useStore();
        const success_message = ref('');
        let username = ref('');
        let password = ref('');
        let confirmPassword = ref('');
        console.log(store.state.user.name);
        const register = () => {
            $.ajax({
                url: "http://127.0.0.1:4000/api/user/account/register/",
                type: "post",
                data: {
                    username : username.value,
                    password : password.value,
                    confirmPassword : confirmPassword.value,
                },
                success(resp) {
                    if (resp.success_message === "success") {
                        router.push({name: "user_account_login"});
                    } else {
                        success_message.value = resp.success_message;
                    }
                },
            });
        }

        return {
            username,
            password,
            confirmPassword,
            success_message,
            register,
        }
    }
}

</script>

<style>

button {
    width: 100%;
}

div.error-message{
    color: red;
}


</style>