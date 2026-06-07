export default {
    state: {
        AEnemy : -1,
        BEnemy : -1,
        CEnemy : -1,
    },
    getters: {

    },
    mutations: {  
        updateAEnemy(state, numA) {
            state.AEnemy = numA;
        },  
        updateBEnemy(state, numB) {
            state.BEnemy = numB;
        },
        updateCEnemy(state, numC) {
            state.CEnemy = numC;
        }
    },
    actions: {     
    },
    modules: {
    }
}