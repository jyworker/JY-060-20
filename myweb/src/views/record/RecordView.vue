<template>
    <ContentField>
        <table class="table table-striped table-hover" style="text-align: center;">
            <thead>
                <tr>
                    <th>玩家</th>
                    <th>队友</th>
                    <th>难度</th>
                    <th>模式</th>
                    <th>胜利者</th>
                    <th>天梯分变化</th>
                    <th>时间</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="record in records" :key="record.id" >
                    <td>
                        {{ record.usernameA }}
                    </td>
                    <td>
                        {{ record.usernameB }}
                    </td>
                    <td>
                        {{ record.difficulty }}
                    </td>
                    <td>
                        {{ record.mode }}
                    </td>
                    <td>
                        {{ record.lose }}
                    </td>
                    <td>
                        {{ record.changeRating }}
                    </td>
                    <td> 
                        {{ record.gameTime}} 
                    </td>
                </tr>
            </tbody>
            
        </table>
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
    </ContentField>
</template>

<script>
import ContentField from '@/components/ContentField.vue'
import {ref} from "vue";
import $ from 'jquery';
import { useStore } from "vuex";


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
        let trecords = ref([]);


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
            console.log(2222);
            $.ajax({
                url: "http://127.0.0.1:4000/api/get/record/",
                type: "post",
                headers: {
                    Authorization: "Bearer " + store.state.user.token,
                },
                data: {
                    userid : store.state.user.id,
                    page : page
                },
                success(resp) {
                    console.log(resp)
                    records.value = resp.record;
                    total_records = resp.record_count;
                    console.log(resp);
                    update_pages();
                },
            })
        }


        

        pull_page(current_page);
        
        return {
            records,
            pages,
            click_page,
            trecords,
        }
    }
}

</script>

<style scoped> 
img.record-coffee-photo{
    
    width: 15vh;
    border-radius: 50%;
}
p.record-coffee-introduce {
    text-indent:2em;
    text-align:left;
    font-size:22px;
}

div.record-coffee-img-text-div > div {
    padding-top: 10px;
    width: 24vh;
    font-size:10px;
}

div.record-coffee-btn-model {
    width: 10vh;
}

td.record-coffee-btn-model-td {
    margin:0 auto;
    vertical-align: middle
}

div.col8-header-color {
    background-color: #fff;
    border-radius: 12px;
    display: flex;
    margin-top: 20px;
}
span.col8-header-color-f1-s1 {
    padding-right: 4px;
    display: inline-block;
}

div.col8-header-color-f1-s2{
    display: inline-block;
    vertical-align: top;
    margin-left: -4.5px;
    margin-right:10px;
    list-style:none;
}

div.modal-right-field-taste {
    
    margin-top: 20px;
}

div.s2-item {
    min-width: 36px;
    max-width: 300px;
    min-height: 36px;
    display: inline-block;
    vertical-align: top;
    margin-bottom: 9px;
    margin-right: 4.5px;
    margin-left: 4.5px;
    padding: 2px;
    border-radius: 6px;
    background-color: rgba(0,0,0,.06);
    border: 1px solid transparent;
    cursor: pointer;
    text-align: center;
}
div.s2-item > img {
    opacity: 1;
    object-fit: contain;
}
div.s2-item > span {
    max-width: 264px;
    padding-left: 4px;
}

div.modal-body-field {
    display: flex;
}

div.col8-header-button{
    margin-top: 9px;
}

div.col8-header-button > span {
    display: inline-block;
    height: 14px;
    font-family: PingFangSC-Regular;
    font-size: 14px;
    color: #7f7f7f;
    width: 75px;
    line-height: 14px;
    margin-top: 11px;
}

div.col8-header-button-countWrapper > div{
    text-align: center;
    line-height: 36px;
    display: inline-block;
    vertical-align: top;
}

div.button-s1{
    cursor: not-allowed;

    background-color: rgba(0,0,0,.06);
    border-top-left-radius: 5.645px;
    border-bottom-left-radius: 5.645px;
}

div.button-s2 {
    width: 48.75px;
    margin: 0 2px;
    height: 36px;
    background-color: rgba(0,0,0,.06);
    overflow: hidden;
}
div.quantityBtn {
    height: 36px;
    width: 36px;
    background-color: rgba(0,0,0,.06);
    cursor: pointer;
    -webkit-user-select: none;
    -moz-user-select: none;
    -ms-user-select: none;
    user-select: none;
}

div.button-s3{
    border-bottom-right-radius: 5.645px;
    border-top-right-radius: 5.645px;
}
</style>