<template>
    <ContentField>
        <div class="row">
            <div class="col-3">
                <ContentField>
                    <div class="personal-space-photo">
                        <img :src="$store.state.user.photo" alt="">
                    </div>
                    <hr>
                    <div class="personal-button">
                         <!-- <p class="text-center">hello world</p> -->
                        <input ref="getFile" type= "file" class="dl-none" name="icon" @change="loadImage">
                        <button class="btn btn-outline-success"   @click="uploadClick">
                            <span>更换头像</span>
                        </button>   
                    </div>
                </ContentField>
            </div>
            <div class="col-9">
                <ContentField>
                    <ul class="nav nav-tabs" id="myTab" role="tablist">
                        <li class="nav-item" role="presentation">
                            <button class="nav-link active" id="home-tab" data-bs-toggle="tab" data-bs-target="#message" type="button" role="tab" aria-controls="home-tab-pane" aria-selected="true">个人信息</button>
                        </li>
                        <li class="nav-item" role="presentation">
                            <button class="nav-link" id="profile-tab" data-bs-toggle="tab" data-bs-target="#skinstore" type="button" role="tab" aria-controls="profile-tab-pane" aria-selected="false" >皮肤仓库</button>
                        </li>
                        <li class="nav-item" role="presentation">
                            <button class="nav-link" id="profile-tab" data-bs-toggle="tab" data-bs-target="#skillstore" type="button" role="tab" aria-controls="profile-tab-pane" aria-selected="false">技能仓库</button>
                        </li>
                    </ul>
                <div class="tab-content" id="myTabContent">
                    <!-- 个人信息 -->
                    <div class="tab-pane fade show active" id="message" role="tabpanel" aria-labelledby="home-tab" tabindex="0">
                        <div class="message-content" style="margin-top: 10px; margin-left: 50px; margin-right: 50px;">
                            <form class="row g-3">
                            <div class="col-md-6">
                                <label for="inputEmail4" class="form-label">用户名</label>
                                <input class="form-control" id="inputEmail4" v-model='$store.state.user.username' :disabled="true">
                            </div>
                            <div class="col-md-6">
                                <label for="inputPassword4" class="form-label" >密码</label>
                                <div style="display: flex;">
                                    <input type="password" class="form-control" id="inputPassword4" value="***********" style="width: 500%;">
                                    <button type="button" class="btn btn-outline-success" data-bs-toggle="modal" data-bs-target="#staticBackdrop" style="font-size:13px;">修改密码</button>

                                    
<!-- Modal -->
<div class="modal fade" id="staticBackdrop" data-bs-backdrop="static" data-bs-keyboard="false" tabindex="-1" aria-labelledby="staticBackdropLabel" aria-hidden="true">
  <div class="modal-dialog">
    <div class="modal-content">
        <div class="modal-header">
            <h1 class="modal-title fs-5" id="staticBackdropLabel">Modal title</h1>
            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
        </div>
      <div class="modal-body">
                <!-- 横框 -->
                <div class="input-group mb-3">
                <span class="input-group-text" id="inputGroup-sizing-default">密&nbsp;&nbsp;&nbsp;&nbsp;码</span>
                <input v-model="nowPassword" type="password" class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default">
                </div>
                <div class="input-group mb-3">
                <span class="input-group-text" id="inputGroup-sizing-default">新&nbsp;密&nbsp;码</span>
                <input v-model="afterPassword" type="password" class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default">
                </div>
                <div class="input-group mb-3">
                <span class="input-group-text" id="inputGroup-sizing-default">确认密码</span>
                <input v-model="confirmPassword" type="password" class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default">
                </div>
      </div>
      <div class="modal-footer" style="display: flex;">
        <div><button type="button" class="btn btn-secondary" data-bs-dismiss="modal">取消</button></div>
        <div><button type="button" class="btn btn-primary" @click="change_password">提交</button></div>
      </div>
    </div>
  </div>
</div>
                                    
                                </div>
                            </div>
                            <div class="col-12">
                                <label for="inputAddress" class="form-label">天梯分</label>
                                <input :disabled="true" type="text" class="form-control" id="inputAddress" v-model='$store.state.user.rating'>
                            </div>
                            <div class="col-12">
                                <label for="inputAddress2" class="form-label">金币</label>
                                <input :disabled="true" type="text" class="form-control" id="inputAddress2" v-model='$store.state.user.money'>
                            </div>
                            </form>
                        </div>
                    </div>
                    <div class="tab-pane fade" id="skinstore" role="tabpanel" aria-labelledby="profile-tab" tabindex="0">
                        <PersonalSkinStore></PersonalSkinStore>
                    </div>
                    <div class="tab-pane fade" id="skillstore" role="tabpanel" aria-labelledby="profile-tab" tabindex="0">
                        <PersonalSkillStore></PersonalSkillStore>
                    </div>
                </div>

                </ContentField>
            </div>
        </div>
    </ContentField>
</template>

<script>
import ContentField from "@/components/ContentField.vue";
import { useStore } from "vuex";
import {ref} from 'vue';
import $ from 'jquery';
import { Modal } from 'bootstrap/dist/js/bootstrap';
import PersonalSkinStore from '@/components/person/PersonalSkinStore.vue';
import PersonalSkillStore from '@/components/person/PersonalSkillStore.vue';

export default {
    components : {
        ContentField,
        PersonalSkinStore,
        PersonalSkillStore,
    },
    setup () {
        const store = useStore();
        let token = store.state.user.token;
        
        let nowPassword = ref('');
        let afterPassword = ref('');
        let confirmPassword = ref('');
        let getFile = ref(null);

        //上传图片
        const loadImage = () => {
            let file = getFile.value.files[0];
            
            let formData = new FormData();
            formData.append("image", file);

            $.ajax({
                url : "http://127.0.0.1:4000/api/user/account/update/photo/",
                type: "post",
                contentType : false,
                processData : false,
                headers : {
                    Authorization: "Bearer " + token,
                },
                data: formData,
                success(resp) {
                    if (resp.success_message === "success") {
                        store.commit("updateUserPhoto", 
                            resp.photo_url
                        );
                        alert("修改成功！！！");
                    } else {
                        alert(resp.success_message);
                    }
                },  
            });
            
        }
        //input按钮点击
        const uploadClick = () => {
            getFile.value.click();
        }
        //改密码
        const change_password = () => {
            $.ajax({
                url: "http://127.0.0.1:4000/api/user/account/update/password/",
                type: "post",
                headers : {
                    Authorization: "Bearer " + token,
                },
                data: {
                    password : nowPassword.value,
                    newPassword: afterPassword.value,
                    twicePassword : confirmPassword.value,
                },
                success(resp) {
                    if (resp.success_message === "success") {
                        alert("修改成功！！！");
                        Modal.getInstance("#staticBackdrop").hide();
                    } else {
                        alert(resp.success_message);
                    }
                },
                error(resp){
                    alert(resp.success_message);
                }
            });
        }
        

        return {
            nowPassword,
            afterPassword,
            confirmPassword,
            change_password,
            loadImage,
            getFile,
            uploadClick,
        }
    }
}

</script>

<style scoped>


div.goods-content-text-filed {
    text-overflow:ellipsis;
    display:-webkit-box;
    -webkit-box-orient:vertical;
}
div.goods-img-filed > img {
    height: 8vh;
    width: 8vh;
}


div.bill-goods-img-content-filed > img{
    height: 8vh;
    width: 8vh;
}

div.bill-buyuser-message-filed > div {
    margin: 5px;
}

div.personal-space-photo > img{
    width: 95%;
    display: flex;
    margin: auto;
}

div.personal-button{
    width: 50%;
    display: flex;
    margin: auto;
    text-align: center;
}

input.dl-none {
    display:none;
}

</style>