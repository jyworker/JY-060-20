<template>
    <ContentField class="content-card">
        <div class="row">
            <div class="col-3">
                <ContentField class="display:flex">
                    <div class="admin-photo">
                        <img :src="$store.state.user.photo" alt="">
                    </div>
                    <div class="admin-name">
                        管     理      员
                    </div>
                   
                </ContentField>
            </div>
            <div class="col-9">
                <ContentField>
                    <ul class="nav nav-tabs" id="myTab" role="tablist">
                        <li class="nav-item" role="presentation">
                            <button class="nav-link active" id="home-tab" data-bs-toggle="tab" data-bs-target="#home-tab-pane" type="button" role="tab" aria-controls="home-tab-pane" aria-selected="true">用户信息</button>
                        </li>
                        <li class="nav-item" role="presentation">
                            <button class="nav-link" id="profile-tab" data-bs-toggle="tab" data-bs-target="#web-message-tab" type="button" role="tab" aria-controls="profile-tab-pane" aria-selected="false">网站信息</button>
                        </li>
                        <li class="nav-item" role="presentation">
                            <button class="nav-link" id="profile-tab" data-bs-toggle="tab" data-bs-target="#skin-message-tab" type="button" role="tab" aria-controls="profile-tab-pane" aria-selected="false">皮肤</button>
                        </li>
                        <li class="nav-item" role="presentation">
                            <button class="nav-link" id="profile-tab" data-bs-toggle="tab" data-bs-target="#skill-message-tab" type="button" role="tab" aria-controls="profile-tab-pane" aria-selected="false">技能</button>
                        </li>
                        <li class="nav-item" role="presentation">
                            <button class="nav-link" id="profile-tab" data-bs-toggle="tab" data-bs-target="#parameter-message-tab" type="button" role="tab" aria-controls="profile-tab-pane" aria-selected="false" @click="handleParameterView">游戏参数</button>
                        </li>
                        <li class="nav-item" role="presentation">
                          <button class="nav-link" id="profile-tab" data-bs-toggle="tab" data-bs-target="#recent-update-message-tab" type="button" role="tab" aria-controls="profile-tab-pane" aria-selected="false">更新内容</button>
                        </li>
                    </ul>
                    <div class="tab-content" id="myTabContent">
                        <!-- 1 -->
                        <div class="tab-pane fade show active sholl user-message-div" id="home-tab-pane" role="tabpanel" aria-labelledby="home-tab" tabindex="0">
                            <table class="table table-striped table-hover" style="text-align: center;">
                                <thead>
                                    <tr>
                                        
                                        <th>用户名</th>
                                        <th>天梯分</th>
                                        <th>积分</th>
                                        <th>违规次数</th>
                                        <th>状态</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr v-for="record in records" :key="record.id">                               
                                        <td>{{ record.userName }}</td>                                          
                                        <td>{{ record.userRating }}</td>
                                        <td>{{ record.userMoney }}</td>
                                        <td>{{ record.userViolationNum }}</td>
                                        <td>
                                            <button  type="button" class="btn btn-success " v-if = "record.userStatus == '1'">正常</button>
                                            <button type="button" class="btn btn-danger" v-else-if = "record.userStatus == '-1'">封禁</button>
                                            <button type="button" class="btn btn-warning" v-else-if = "record.userStatus == '0'">管理员</button>
                                        </td>
                                        <td >
                                            <button type="button" class="btn btn-outline-secondary" data-bs-toggle="modal" data-bs-target="#staticBackdrop" @click="oponModal(record)">修改</button>
                                        </td>
<!-- Modal -->
<div class="modal fade" id="staticBackdrop" data-bs-backdrop="static" data-bs-keyboard="false" tabindex="-1" aria-labelledby="staticBackdropLabel" aria-hidden="true">
  <div class="modal-dialog">
    <div class="modal-content">
      <div class="modal-header">
        <h1 class="modal-title fs-5" id="staticBackdropLabel">个人信息</h1>
        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
      </div>
      <div class="modal-body">
        
        <!-- 横框 -->
        <div class="input-group mb-3">
        <span class="input-group-text" id="inputGroup-sizing-default" >用户名</span>
        <input  class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default" v-model="selectRecord.userName" :readonly="true" >
        </div>
        <div class="input-group mb-3">
        <span class="input-group-text" id="inputGroup-sizing-default">天梯分</span>
        <input   class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default" v-model="selectRecord.userRating">
        </div>
        <div class="input-group mb-3">
        <span class="input-group-text" id="inputGroup-sizing-default">积分</span>
        <input class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default" v-model="selectRecord.userMoney">
        </div>
        <div class="input-group mb-3">
        <span class="input-group-text" id="inputGroup-sizing-default">违规次数</span>
        <input class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default" v-model="selectRecord.userViolationNum">
        </div> 
      </div>
      <div class="modal-footer" style="display: flex;">
        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal" @click="closeModal">关闭</button>
        <button type="button" class="btn btn-primary" @click="updateUserMessage(selectRecord)">提交</button>
      </div>
    </div>
  </div>
</div>


                                    </tr>
                                </tbody>
                            </table>
                            <!-- 页码 -->
                            <nav aria-label="...">
                                <ul class="pagination" style="float: right;">
                                    <li class="page-item" @click="click_page(-2)">
                                        <a class="page-link" href="#">前一页</a>
                                    </li>
                                    <li :class="'page-item ' + page.is_active" v-for="page in pages" :key="page.number"
                                        @click="click_page(page.number)">
                                        <a class="page-link" href="#">{{ page.number }}</a>
                                    </li>          
                                    <li class="page-item" @click="click_page(-1)">
                                        <a class="page-link" href="#">后一页</a>
                                    </li>
                                </ul>
                            </nav>
                        </div>
                        <!-- 2 -->
                        <div class="tab-pane fade" id="web-message-tab" role="tabpanel" aria-labelledby="profile-tab" tabindex="0">
                            <div class="update-web-message">
                                <div class="button-update-title-message message-filed">
                                    <div class="button-update-title-message text">
                                        网站背景:
                                    </div >
                                    <div class="button-update-title-message img">
                                        <img :src="store.state.background" alt="">
                                    </div>
                                    <button type="button" class="btn btn-outline-secondary" @click="show_imgOnlord">修改</button>
                                </div>
                                <div class="button-update-background-message message-filed">                                    
                                    <div class="button-update-background-message text">
                                        网站名称: 
                                    </div>
                                    <div class="button-update-background-message text text-title"> {{ store.state.title }}</div>
                                    <button type="button" class="btn btn-outline-secondary" @click="show_text">修改</button>
                                </div>
                            </div>
                            <div class="input-group" style="margin-top: 2%;" v-if="is_active_img">
                                <input type="file"  id="inputGroupFile02" style="width: 50%;" @change="handleFileUpload">
                                <button class="btn btn-outline-secondary" type="button" id="inputGroupFileAddon04" style="width: 20%;" @click="onIordInputImg">提交</button>
                            </div>
                            <div class="input-group mb-3" style="margin-top: 2%;" v-if="is_active_text">
                                <input type="text" class="form-control" placeholder="   请输入网站标题" aria-describedby="button-addon2" style="width: 50%;" v-model="inputText"> 
                                <button class="btn btn-outline-secondary" type="button" id="button-addon2" style="width: 20%;" @click="onIordInputText">提交</button>
                            </div>    
                        </div>
                        <!-- 3 -->
                        <div class="tab-pane fade" id="skin-message-tab" role="tabpanel" aria-labelledby="profile-tab" tabindex="0">
                            <AdminSkinMessage>
                            </AdminSkinMessage>
                        </div>
                        <!-- 4 -->
                        <div class="tab-pane fade" id="skill-message-tab" role="tabpanel" aria-labelledby="profile-tab" tabindex="0">
                            <AdminSkillMessage>
                            </AdminSkillMessage>
                        </div>
                        <!-- 5 -->
                        <div class="tab-pane fade" id="parameter-message-tab" role="tabpanel" aria-labelledby="profile-tab" tabindex="0">
                            <AdminParameterMessage v-if="isParameterMessage">
                            </AdminParameterMessage>
                        </div>
                      <!-- 6 -->
                      <div class="tab-pane fade" id="recent-update-message-tab" role="tabpanel" aria-labelledby="profile-tab" tabindex="0">
                        <AdminRecentUpdateMessage>
                        </AdminRecentUpdateMessage>
                      </div>
                    </div>
                </ContentField>
            </div>
        </div>
    </ContentField>   
</template>

<script>
import ContentField from '@/components/ContentField.vue'
import AdminSkinMessage from '@/components/admin/AdminSkinMessage.vue';
import AdminSkillMessage from '@/components/admin/AdminSkillMessage.vue';
import AdminParameterMessage from '@/components/admin/AdminParameterMessage.vue';
import AdminRecentUpdateMessage from'@/components/admin/AdminRecentUpdateMessage';
import {  ref } from "vue";
import $ from 'jquery';
import { useStore } from "vuex";
import axios from 'axios';
import { Modal } from 'bootstrap/dist/js/bootstrap';

export default{
   components: {
       ContentField,
       AdminSkinMessage,
       AdminSkillMessage,
       AdminParameterMessage,
       AdminRecentUpdateMessage
   },
   setup() {
        const store = useStore();

        let pages = ref([]);
        let current_page = 1;
        let total_records = 0;
        let records = ref([]);
        let trecords = ref([]);
        const is_active_img = ref(false);
        const is_active_text = ref(false);
        let inputText = ref('');
        let inputImg = ref(null);
        let selectRecord = ref({});
        let isParameterMessage = ref(false)
        // onMounted(() => {
        //     store.dispatch("setGameConfig",{
        //         success() {
        //             isParameterMessage.value = true;
        //         }
        //     });
        // })
        console.log("看");
        const click_page = page => {
            if (page === -2) page = current_page - 1;
            else if (page === -1) page = current_page + 1;
            
            let max_pages = parseInt(Math.ceil(total_records / 10));

            if (page >= 1 && page <= max_pages) {
                pull_page(page);
            }
            current_page = page;
        }
        const update_pages = () => {
            let max_pages = parseInt(Math.ceil(total_records / 10));
            let new_pages = [];
            for (let i = current_page - 2; i <= current_page + 2; i ++ ) {
                if (i >= 1 && i <= max_pages) {
                    new_pages.push({
                        number: i,
                        is_active: i === current_page ? "active" : "",
                    });
                }
            }
            pages.value = new_pages;
        }   
        const pull_page = page => {
            $.ajax({
                url: "http://127.0.0.1:4000/api/admin/getAllUserInfo/",
                type: "post",
                headers: {
                    Authorization: "Bearer " + store.state.user.token,
                },
                data: {
                    page : page
                },
                success(resp) {
                    records.value = resp.userInfos;
                    total_records = resp.record_count;
                    update_pages();
                },
                error(resp) {
                    console.log(resp)
                }
            })
        }
        pull_page(current_page);

        const show_imgOnlord = () => {
            is_active_img.value = true;
        };

        const show_text = () => {
            is_active_text.value = true;
        };

        const onIordInputText = () => {
            
            if (inputText.value != '') {
                $.ajax({
                    url: "http://127.0.0.1:4000/api/admin/updateWebTitle/",
                    type: "post",
                    headers: {
                        Authorization: "Bearer " + store.state.user.token,
                    },
                    data: {
                        title : inputText.value
                    },
                    success(resp) {
                        if (resp.success_message === "success") {
                            store.commit("updateWebTitle", resp.title);
                            alert("修改成功");
                        }
                        else alert('修改失败');
                    },
                    error(resp) {
                        console.log(resp.success_message)
                    }
                })
            } else {
                alert("输入不能不能为空");
            }
        }

        const handleFileUpload = e => {
            inputImg.value = e.target.files[0];
        };

        const onIordInputImg = () => {
            if (inputImg.value !== null) {
                const formData = new FormData();
                formData.append('image', inputImg.value);
                axios.post('http://127.0.0.1:4000/api/admin/updateWebImg/', formData, {
                    headers: {
                        Authorization: "Bearer " + store.state.user.token,
                    }
                })
                .then(resp => {
                    console.log(resp);
                    if (resp.data.success_message === "success") {
                        store.commit("updateWebBackground", resp.data.background_url);
                        alert("修改成功");
                        window.location.reload();
                    }
                })
                .catch(error => {
                    console.log(error);
                });
            } else {
                alert("图片不能为空")
            }
        }
        const oponModal = (item) => {
            selectRecord.value = item;
        }
        const closeModal = () => {
            selectRecord = ref({});
        }
        const updateUserMessage = (item) => {
            if(item.userViolationNum > 3) {
                item.userStatus = -1;
            }
            if(item.userViolationNum <= 3 && item.userStatus !== 0) {
                item.userStatus = 1;
            }

            $.ajax({
                    url: "http://127.0.0.1:4000/api/admin/updateUserInfo/",
                    type: "post",
                    contentType: "application/json;charset=UTF-8",
                    dataType: "json",
                    data: JSON.stringify({
                        "userId" : item.userId,
                        "rating" : item.userRating,
                        "money" : item.userMoney,
                        "violationNum" : item.userViolationNum,
                    }),
                    headers: {
                        Authorization: "Bearer " + store.state.user.token,
                    },
                    success(resp) {
                        if (resp.success_message === "success") {
                            alert("修改成功");
                        }
                        else alert(resp.success_message);
                        Modal.getInstance("#staticBackdrop").hide();
                    },
                    error() {
                        console.log("修改失败")
                        Modal.getInstance("#staticBackdrop").hide();
                    }
                })
        }
        const handleParameterView = () => {
            isParameterMessage.value = true;
        }
        return {
            store,
            records,
            pages,
            click_page,
            trecords,
            show_imgOnlord,
            show_text,
            is_active_img,
            is_active_text,
            inputText,
            onIordInputText,
            inputImg,
            onIordInputImg,
            handleFileUpload,
            oponModal,
            selectRecord,
            closeModal,
            updateUserMessage,
            isParameterMessage,
            handleParameterView
        }
   }
}
</script>

<style scoped>

td {
    width: 150px;
}

div.admin-photo > img{
    width: 95%;
    height: 100%;
    display: flex;
    margin: auto;
}

div.admin-name {
    font-weight: bold;
    align-self: center;
    width: 100%;
    height: 50%;
    font-size: 50px;
    text-align: center;
    color: rgba(0,122,204);
    padding: 20px;
}

div.message-filed {
    display: flex;
}

div.message-filed > button {
    width: 100px;
    height: 50px;
    margin-left: 20px;
}

div.text{
    width: 150px;
    height: 50px;
    text-align: center;
    padding: 20px;
}
div.text-title {
    margin-left: -50px;
}

div.button-update-title-message > img {
    height: 50px;
    width: 150px;
    margin-left: -20px;
}

.sholl{
    overflow-y: scroll;
}

.user-message-div{
  height: 25em;
  overflow-y: scroll;
}

</style>
