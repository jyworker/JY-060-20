<template>
    <ContentField>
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
                            <button v-if="!record.skillIsBuySkill" type="button" class="btn btn-outline-primary"  @click="buySkill(record.skillId)">购买</button>
                            <button v-else type="button" class="btn btn-success" :disabled="true">已拥有</button>       
                        </th>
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
    </ContentField>

</template>

<script>
import { useStore } from "vuex";
import $ from 'jquery';
import { ref } from "vue";
import ContentField from '@/components/ContentField.vue';
export default{
    components: {
        ContentField
    },
    setup() {
        const store = useStore();
        let pages = ref([]);
        let current_page = 1;
        let total_records = 0;
        let records = ref([]);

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
                url: "http://127.0.0.1:4000/api/skill/getAllSkillInfo/",
                type: "post",
                headers: {
                    Authorization: "Bearer " + store.state.user.token,
                },
                data: {
                    page : page
                },
                success(resp) {
                    records.value = resp.skillInfos;
                    total_records = resp.record_count;
                    update_pages();
                },
                error(resp) {
                    console.log(resp)
                }
            })
        }
        pull_page(current_page);

        const buySkill = (skillId) => {
            $.ajax({
                url: "http://127.0.0.1:4000/api/skill/buySkill/",
                type: "post",
                headers: {
                    Authorization: "Bearer " + store.state.user.token,
                },
                data: {
                    skillId : skillId
                },
                success(resp) {
                    if (resp.success_message === "success") {
                        alert("购买成功！！！");
                    } else {
                        alert(resp.success_message);
                    }
                    pull_page(current_page);
                },
                error(resp) {
                    console.log(resp)
                }
            })
        }

        return {
            records,
            total_records,
            click_page,
            current_page,
            pages,
            buySkill      
        }
    }
}
</script>

<style scoped>
div.content-field{
    margin-top:20px;
}
</style>