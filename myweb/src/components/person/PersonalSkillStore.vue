<template>
    <ContentField>
        <div class="tab-pane fade show active skill-div" id="home-tab-pane" role="tabpanel" aria-labelledby="home-tab" tabindex="0" >
            <table class="table table-striped table-hover" style="text-align: center;" >
                <thead>
                    <tr>
                        <th>技能名</th>
                        <th>技能</th>
                        <th>伤害</th>
                        <th>冷却时间</th>
                        <th>技能速度</th>
                        <th>配置键位</th>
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
                        <th style="width: 120px;">
                            <div  v-if="record.skillUserPosition !== -1" class="dropdown" 
                            style="width: 100px;"
                            >
                                <a class="btn btn-outline-primary dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown" aria-expanded="false">
                                    {{getSkillPosition(record.skillUserPosition, record.skillId)}}
                                </a>
                                <ul class="dropdown-menu" v-if="record.skillId !== 1">
                                    <li><a class="dropdown-item" @click="setSkillPosition(0, record.skillId)" >Q</a></li>
                                    <li><a class="dropdown-item" @click="setSkillPosition(1, record.skillId)">E</a></li>
                                    <li><a class="dropdown-item" @click="setSkillPosition(2, record.skillId)">R</a></li>
                                </ul>
                            </div>
                            <div v-else class="dropdown" style="width: 100px;">
                                <a class="btn btn-outline-primary dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown" aria-expanded="false">
                                    配置
                                </a>
                                <ul class="dropdown-menu" >
                                    <li><a class="dropdown-item" @click="setSkillPosition(0, record.skillId)" >Q</a></li>
                                    <li><a class="dropdown-item" @click="setSkillPosition(1, record.skillId)">E</a></li>
                                    <li><a class="dropdown-item" @click="setSkillPosition(2, record.skillId)">R</a></li>
                                </ul>
                            </div>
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
                url: "http://127.0.0.1:4000/api/skill/person/skillInfo/",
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

        const getSkillPosition = (e, skillId) => {
            if (skillId === 1) {
                return "Space";
            }
            if (e === 0) {
                return "Q";
            }
            if (e === 1) {
                return "E";
            }
            if (e === 2) {
                return "R";
            }
            return "未配置"
        }
        const getSkillSettings = () => {
            store.dispatch("getSkillSettings",{
                success(resp){
                    alert(resp)
                    pull_page(current_page);
                    console.log(store.state.user.skillPosition);
                },
                error(){ 
                }
            })
        }
        const setSkillPosition = (e, skillId) => {
            $.ajax({
                url: "http://127.0.0.1:4000/api/skill/set/skillPosition/",
                type: "post",
                headers: {
                    Authorization: "Bearer " + store.state.user.token,
                },
                data: {
                    skillPosition : e,
                    skillId: skillId
                },
                success(resp) {
                    if (resp.success_message === "success") {
                        getSkillSettings();
                    } else {
                        alert(resp.success_message)
                    }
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
            getSkillPosition,
            setSkillPosition
        }
    }
}
</script>

<style scoped>
div.content-field{
    margin-top:20px;
}
.skill-div{
    height: 25em;
    overflow-y: scroll;
}
dropdown-menu > a {
    width: 20px;
}
</style>