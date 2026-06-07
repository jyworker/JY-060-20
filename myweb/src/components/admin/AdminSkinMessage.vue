<template>
    <div class="tab-pane fade show active" id="home-tab-pane" role="tabpanel" aria-labelledby="home-tab" tabindex="0">
        <table class="table table-striped table-hover" style="text-align: center;">
            <thead>
                <tr>
                    <th>皮肤名</th>
                    <th>坦克</th>
                    <th>增伤</th>
                    <th>增血</th>
                    <th>技能加速</th>
                    <th>价格</th>
                    <th>角色</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="record in records" :key="record.skinIdid">                               
                    <td>{{ record.skinName }}</td>                                          
                    <td>
                        <img :src="record.skinImg " alt="" style="width: 55px; height: 50px;">
                    </td>
                    <td>{{ record.extraDamage }}</td>
                    <td>{{ record.extraHp }}</td>
                    <td>{{ record.cooling }}</td>                                          
                    <td>{{ record.price }}</td>
                    <td>{{ record.role }}</td>
                    <th>
                        <button  type="button" class="btn btn-outline-primary" data-bs-toggle="modal" data-bs-target="#staticSkin"  @click="updateSkin(record)">修改</button>
                    </th>
                </tr>
            </tbody>
        </table>
        <!-- 页码 -->
        <nav aria-label="...">
            <div class="pagination" style="float: left;">
                <button  type="button" class="btn btn-outline-primary" data-bs-toggle="modal" data-bs-target="#staticSkin" @click="init">增加</button>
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
<div class="modal fade" id="staticSkin" data-bs-backdrop="static" data-bs-keyboard="false" tabindex="-1" aria-labelledby="staticBackdropLabel" aria-hidden="true">
  <div class="modal-dialog">
    <div class="modal-content">
      <div class="modal-header">
        <h1 class="modal-title fs-5" id="staticBackdropLabel">
            皮肤
            <button v-if="!judgeClick" type="button" class="btn btn-danger" @click="deleteSkin">删除该皮肤</button>
        </h1>
        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close" @click="closeModal"></button>
      </div>
      <div class="modal-body">
        <!-- 横框 -->
        <div class="input-group mb-3">
        <span class="input-group-text" id="inputGroup-sizing-default" >皮肤名</span>
        <input v-model="skinName" class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default">
        </div>
        <div class="input-group mb-3">
            <div><input ref="inputFileImage" type="file" class="form-control" placeholder="Recipient's username" aria-label="Recipient's username" aria-describedby="button-addon2"></div>
            <div><button class="btn btn-outline-secondary" type="button" id="button-addon2" @click="load_load_image">上传图片</button></div>
        </div>
        <div class="input-group mb-3">
        <span class="input-group-text" id="inputGroup-sizing-default">增伤</span>
        <input  v-model="skinDamage"  class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default" >
        </div>
        <div class="input-group mb-3">
        <span class="input-group-text" id="inputGroup-sizing-default" >增血</span>
        <input v-model="skinHp" class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default" >
        </div>
        <div class="input-group mb-3">
            <span class="input-group-text" id="inputGroup-sizing-default" >技能加速</span>
            <input v-model="skinCooling" class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default" >
        </div> 
        <div class="input-group mb-3">
            <span class="input-group-text" id="inputGroup-sizing-default" >价格</span>
            <input v-model="skinPrice" class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default" >
        </div> 
        <div class="input-group mb-3">
            <span class="input-group-text" id="inputGroup-sizing-default" >角色</span>
            <input v-model="skinRole" class="form-control" aria-label="Sizing example input" aria-describedby="inputGroup-sizing-default" >
        </div> 
      </div>
      <div class="modal-footer" style="display: flex;">
        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal" @click="closeModal">关闭</button>
        <button type="button" class="btn btn-primary" @click="createSkinForm()">提交</button>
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
        let skinId = ref('');
        let skinName = ref('')
        let skinImg = ref('');
        let skinDamage = ref('')
        let skinHp = ref('')
        let skinCooling = ref('')
        let skinPrice = ref('')
        let skinRole = ref('')
        let judgeClick = ref(false);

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
            console.log(111);
            $.ajax({
                url: "http://127.0.0.1:4000/api/admin/getAllSkinInfo/",
                type: "post",
                headers: {
                    Authorization: "Bearer " + store.state.user.token,
                },
                data: {
                    page : page
                },
                success(resp) {
                    
                    records.value = resp.skinInfos;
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
                        skinImg.value = resp.photo_url;
                        alert("上传成功！！！");
                    } else {
                        alert(resp.success_message);
                    }
                }
            })
        }
        const createSkinForm = () => {
            if (judgeClick.value) {
                    $.ajax({
                    url: "http://127.0.0.1:4000/api/admin/create/skin/",
                    type: "post",
                    headers: {
                        Authorization: "Bearer " + store.state.user.token,
                    },
                    data: {
                        skinName: skinName.value,
                        skinImg: skinImg.value,
                        extraDamage: skinDamage.value,
                        extraHp: skinHp.value,
                        cooling: skinCooling.value,
                        price: skinPrice.value,
                        role: skinRole.value
                    },
                    success(resp) {
                        if (resp.success_message === "success") {
                            alert("增加成功！！！");
                            init();
                            Modal.getInstance("#staticSkin").hide();
                            pull_page(0);
                        } else {
                            alert(resp.success_message);
                        }
                    },
                    error(resp) {
                        console.log(resp);
                    }
                })
            } else {
                $.ajax({
                    url: "http://127.0.0.1:4000/api/admin/update/skin/",
                    type: "post",
                    headers: {
                        Authorization: "Bearer " + store.state.user.token,
                    },
                    data: {
                        skinId: skinId.value,
                        skinName: skinName.value,
                        skinImg: skinImg.value,
                        extraDamage: skinDamage.value,
                        extraHp: skinHp.value,
                        cooling: skinCooling.value,
                        price: skinPrice.value,
                        role: skinRole.value
                    },
                    success(resp) {
                        if (resp.success_message === "success") {
                            alert("增加成功！！！");
                            init();
                            Modal.getInstance("#staticSkin").hide();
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
        const init = () => {
            judgeClick.value = true;
            inputFileImage.value = null;
            skinId.value = '';
            skinName.value = '';
            skinImg.value = '';
            skinDamage.value = '';
            skinHp.value = '';
            skinCooling.value = '';
            skinPrice.value = '';
            skinRole.value = '';
        }
        const closeModal = () => {
            init();
            Modal.getInstance("#staticSkin").hide(); 
        }

        const updateSkin = record => {
            judgeClick.value = false;
            skinId.value = record.skinId;
            skinName.value = record.skinName
            skinImg.value = record.skinImg
            skinDamage.value = record.extraDamage
            skinHp.value = record.extraHp
            skinCooling.value = record.cooling
            skinPrice.value = record.price
            skinRole.value = record.role
        }
        const deleteSkin = () => {
            $.ajax({
                    url: "http://127.0.0.1:4000/api/admin/delete/skin/",
                    type: "post",
                    headers: {
                        Authorization: "Bearer " + store.state.user.token,
                    },
                    data: {
                        skinId: skinId.value,
                    },
                    success(resp) {
                        if (resp.success_message === "success") {
                            alert("删除成功！！！");
                            init();
                            Modal.getInstance("#staticSkin").hide();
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
            skinName,
            skinDamage,
            skinHp,
            skinCooling,
            skinPrice,
            skinRole,
            createSkinForm,
            updateSkin,
            judgeClick,
            deleteSkin
        }
    }
}
</script>

<style scoped>
div.content-field{
    margin-top:20px;
}
</style>