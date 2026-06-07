<template>
    <ContentField>
        <table class="table table-striped table-hover" style="text-align: center;">
            <thead>
                <tr>
                    <th>玩家</th>
                    <th>rating</th>
                </tr>
            </thead>
            <tbody>
                <tr v-for="record in records" :key="record.id">
                    <td>
                        {{ record.username }}
                    </td>
                    <td>
                        {{ record.rating }}
                    </td>
                </tr>
            </tbody>
        
        </table>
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
        let current_page = 1;
        let records = ref([]);
        
        const pull_page = () => {
            $.ajax({
                url: "http://127.0.0.1:4000/api/get/ratinglist/",
                type: "post",
                headers: {
                    Authorization: "Bearer " + store.state.user.token,
                },
                success(resp) {
                    records.value = resp.record;
                    console.log(resp);
                },
            })
        }

        pull_page(current_page);
        
        return {
            records,
        }
    }
}

</script>

<style scoped>

</style>