<template>
    <div class="tab-pane fade show active" id="home-tab-pane" role="tabpanel" aria-labelledby="home-tab" tabindex="0">
        <table class="table table-striped table-hover" style="text-align: center;">
            <thead>
                <tr>
                    <th>技能名</th>
                    <th>技能</th>
                    <th>伤害</th>
                    <th>冷却时间</th>
                    <th>技能速度</th>
                    <th>价格</th>
                    <th>天梯分</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="record in records" :key="record.skinIdid">                               
                    <td>{{ record.skillName }}</td>                                          
                    <td>
                        <img :src="record.skillImg " alt="" style="width: 30px;height: 50px;">
                    </td>
                    <td>{{ record.skillDamage }}</td>
                    <td>{{ record.skillCoolingTime }}</td>
                    <td>{{ record.skillExtraSpeed }}</td>                                          
                    <td>{{ record.skillPrice }}</td>
                    <td>{{ record.skillNeedRating }}</td>
                    <th>
                        <button  type="button" class="btn btn-outline-primary" data-bs-toggle="modal" data-bs-target="#staticSkill"  @click="updateSkill(record)">修改</button>
                    </th>
                </tr>
            </tbody>
        </table>
        <!-- 页码 -->
        <nav aria-label="...">
            <div class="pagination" style="float: left;">
                <button  type="button" class="btn btn-outline-primary" data-bs-toggle="modal" data-bs-target="#staticSkill" @click="init">增加</button>
            </div>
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
        <!-- Modal -->
<div class="modal fade" id="staticSkill" data-bs-backdrop="static" data-bs-keyboard="false" tabindex="-1" aria-labelledby="staticBackdropLabel" aria-hidden="true">
  <div class="modal-dialog">
    <div class="modal-content">
      <div class="modal-header">
        <h1 class="modal-title fs-5" id="staticBackdropLabel">
            技能
            <button v-if="!judgeClick" type="button" class="btn btn-danger" @click="deleteSkill">删除技能</button>
        </h1>
        <button  type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close" @click="closeModal"></button>
      </div>
      <div class="modal-body">
        <!-- 横框 -->
        <div class="input-group mb-3">
        <span class="input-group-text" id="inputGroup-sizing-default" >技能名</span>
        <input v-model="skillName" class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default">
        </div>
        <div class="input-group mb-3">
            <div><input ref="inputFileImage" type="file" class="form-control" placeholder="Recipient's username" aria-label="Recipient's username" aria-describedby="button-addon2"></div>
            <div><button class="btn btn-outline-secondary" type="button" id="button-addon2" @click="load_load_image">上传图片</button></div>
        </div>
        <div class="input-group mb-3">
        <span class="input-group-text" id="inputGroup-sizing-default">伤害</span>
        <input  v-model="skillDamage"  class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default" >
        </div>
        <div class="input-group mb-3">
        <span class="input-group-text" id="inputGroup-sizing-default" >冷却时间</span>
        <input v-model="skillCoolingTime" class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default" >
        </div>
        <div class="input-group mb-3">
            <span class="input-group-text" id="inputGroup-sizing-default" >技能额外增速</span>
            <input v-model="skillExtraSpeed" class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default" >
        </div> 
        <div class="input-group mb-3">
            <span class="input-group-text" id="inputGroup-sizing-default" >价格</span>
            <input v-model="skillPrice" class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default" >
        </div> 
        <div class="input-group mb-3">
            <span class="input-group-text" id="inputGroup-sizing-default" >天梯分</span>
            <input v-model="skillNeedRating" class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default" >
        </div> 
      </div>
      <div class="modal-footer" style="display: flex;">
        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal" @click="closeModal">关闭</button>
        <button type="button" class="btn btn-primary" @click="createSkillForm(judgeClick)">提交</button>
      </div>
    </div>
  </div>
</div>
    </div>
</template>

<script>
import { useStore } from "vuex";
import $ from 'jquery';
import { ref } from "vue";
import { Modal } from 'bootstrap/dist/js/bootstrap';
export default{
    setup() {
        const store = useStore();
        let pages = ref([]);
        let current_page = 1;
        let total_records = 0;
        let records = ref([]);
        let inputFileImage = ref(null);

        let skillId = ref('');
        let skillName = ref('');
        let skillImg = ref('');
        let skillDamage = ref('');
        let skillCoolingTime = ref('');
        let skillExtraSpeed = ref('');
        let skillPrice = ref('');
        let skillNeedRating = ref('');

        let judgeClick = ref(true);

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
                url: "http://127.0.0.1:4000/api/admin/getAllSkillInfo/",
                type: "post",
                headers: {
                    Authorization: "Bearer " + store.state.user.token,
                },
                data: {
                    page : page
                },
                success(resp) {
                    records.value = resp.SkillInfos;
                    total_records = resp.record_count;
                    update_pages();
                },
                error(resp) {
                    console.log(resp)
                }
            })
        }
        pull_page(current_page);

        const load_load_image = () => {
            
            let file = inputFileImage.value.files[0];
            
            let formData = new FormData();
            
            formData.append("image", file);

            $.ajax({
                url: "http://127.0.0.1:4000/api/admin/upload/photo/",
                type: "post",
                contentType : false,
                processData : false,
                headers : {
                  Authorization: "Bearer " + store.state.user.token,
                },
                data: formData,
                success(resp) {
                    if (resp.success_message === "success") {
                        inputFileImage.value = resp.photo_url;
                        skillImg.value = resp.photo_url;
                        alert("上传成功！！！");
                    } else {
                        alert(resp.success_message);
                    }
                }
            })
        }
        const init = () => {
            judgeClick.value = true;
            inputFileImage.value = null;
            skillName.value = '';
            skillImg.value = '';
            skillDamage.value = '';
            skillCoolingTime.value = '';
            skillExtraSpeed.value = '';
            skillPrice.value = '';
            skillNeedRating.value = '';
        }

        const updateSkill = record => {
            judgeClick.value = false;
            skillId.value = record.skillId;
            skillName.value = record.skillName;
            skillImg.value = record.skillImg;
            skillDamage.value = record.skillDamage;
            skillCoolingTime.value = record.skillCoolingTime;
            skillExtraSpeed.value = record.skillExtraSpeed;
            skillPrice.value = record.skillPrice;
            skillNeedRating.value = record.skillNeedRating;
        }

        const createSkillForm = () => {   
            if (judgeClick.value){
                $.ajax({
                    url: "http://127.0.0.1:4000/api/admin/create/skill/",
                    type: "post",
                    headers: {
                        Authorization: "Bearer " + store.state.user.token,
                    },
                    data: {
                        skillName: skillName.value,
                        skillImg: skillImg.value,
                        skillDamage: skillDamage.value,
                        skillCoolingTime: skillCoolingTime.value,
                        skillExtraSpeed: skillExtraSpeed.value,
                        skillPrice: skillPrice.value,
                        skillNeedRating: skillNeedRating.value
                    },
                    success(resp) {
                        init();
                        if (resp.success_message === "success") {
                            alert("增加成功！！！");
                            Modal.getInstance("#staticSkill").hide();
                            pull_page(0);
                        } else {
                            alert(resp.success_message);
                        }
                    },
                    error(resp) {
                        console.log(resp);
                    }
                })
            }else {
                $.ajax({
                    url: "http://127.0.0.1:4000/api/admin/update/skill/",
                    type: "post",
                    headers: {
                        Authorization: "Bearer " + store.state.user.token,
                    },
                    data: {
                        skillId: skillId.value,
                        skillName: skillName.value,
                        skillImg: skillImg.value,
                        skillDamage: skillDamage.value,
                        skillCoolingTime: skillCoolingTime.value,
                        skillExtraSpeed: skillExtraSpeed.value,
                        skillPrice: skillPrice.value,
                        skillNeedRating: skillNeedRating.value
                    },
                    success(resp) {
                        init();
                        if (resp.success_message === "success") {
                            alert("修改成功！！！");
                            Modal.getInstance("#staticSkill").hide();
                            pull_page(0);
                        } else {
                            alert(resp.success_message);
                        }
                    },
                    error(resp) {
                        console.log(resp);
                    }
                })
            }  
            
        }
        const closeModal = () => {
            init();
            Modal.getInstance("#staticSkill").hide(); 
        }
        const deleteSkill = () => {
            $.ajax({
                url: "http://127.0.0.1:4000/api/admin/delete/skill/",
                type: "post",
                headers: {
                    Authorization: "Bearer " + store.state.user.token,
                },
                data: {
                    skillId: skillId.value,
                },
                success(resp) {
                    if (resp.success_message === "success") {
                        alert("删除成功！！！");
                        init();
                        Modal.getInstance("#staticSkill").hide();
                        pull_page(0);
                    } else {
                        alert(resp.success_message);
                    }
                },
                error(resp) {
                    console.log(resp);
                }
            })
        }
        
        return {
            records,
            total_records,
            click_page,
            current_page,
            pages,
            closeModal,
            load_load_image,
            inputFileImage,

            skillName,
            skillImg ,
            skillDamage,
            skillCoolingTime,
            skillExtraSpeed,
            skillPrice,
            skillNeedRating,
            updateSkill,
            createSkillForm,
            judgeClick,
            deleteSkill
        }
    }
}
</script>

<style scoped>
div.content-field{
    margin-top:20px;
}
</style>