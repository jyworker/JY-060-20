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
                    <th>状态</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="record in records" :key="record.id">                               
                    <td>{{ record.skinName }}</td>                                          
                    <td>
                        <img :src="record.skinImg " alt="">
                    </td>
                    <td>{{ record.extraDamage }}</td>
                    <td>{{ record.extraHp }}</td>
                    <td>{{ record.cooling }}</td>                                          
                    <td>
                        <button  type="button" class="btn btn-success" v-if="judgeUsingSkin(record.skinId)" :disabled="true">使用中</button>
                        <button  type="button" class="btn btn-outline-primary" v-else @click="usingSkin(record)">未使用</button>  
                    </td>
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
</template>

<script>
import { useStore } from "vuex";
import $ from 'jquery';
import { ref } from "vue";

export default{
    setup() {
        const store = useStore();
        let pages = ref([]);
        let current_page = 1;
        let total_records = 0;
        let records = ref([]);

      
        let  usingTankSkin = ref(6)
        usingTankSkin.value = parseInt(store.state.user.usingTankSkin);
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
                url: "http://127.0.0.1:4000/api/user/account/skins/",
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

        const usingSkin = (skin) => {
            $.ajax({
                url: "http://127.0.0.1:4000/api/store/update/usingSkin/",
                type: "post",
                headers: {
                    Authorization: "Bearer " + store.state.user.token,
                },
                data: {
                    skinId : skin.skinId
                },
                success(resp) {
                    if (resp.success_message === "success") {
                        store.commit("updateUsingTankSkin", skin.skinId);
                        usingTankSkin.value = skin.skinId;
                        store.commit("setTankSkin", {...skin});
                        console.log(store.state.tankskin);
                    } else {
                        alert(resp.success_message);
                    }
                },
                error(resp) {
                    console.log(resp)
                }
            })
        }
        
        const judgeUsingSkin = e => {
            if (e === usingTankSkin.value) {
                return true;
            } else {
                return false;
            }
        }

        return {
            records,
            total_records,
            click_page,
            current_page,
            pages,
            store,
            usingSkin,
            usingTankSkin,
            judgeUsingSkin
        }
    }
}
</script>

<style scoped>
div.content-field{
    margin-top:20px;
}
</style>