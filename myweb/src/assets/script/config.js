import store from '@/store/index'

const greentank = {
    img1 : "/assets/images/greentank/g01.png",
    img2 : "/assets/images/greentank/g02.png",
    img3 : "/assets/images/greentank/g03.png",
    img4 : "/assets/images/greentank/g04.png"
}

const gktank = {
    img1 : "/assets/images/gktank/gk01.png",
    img2 : "/assets/images/gktank/gk03.png",
    img3 : "/assets/images/gktank/gk02.png",
    img4 : "/assets/images/gktank/gk04.png"
}

const rktank = {
    img1 : "/assets/images/rktank/rk01.png",
    img2 : "/assets/images/rktank/rk02.png",
    img3 : "/assets/images/rktank/rk03.png",
    img4 : "/assets/images/rktank/rk04.png"
}

const boostank = {
    img1 : "/assets/images/boostank/boos01.png",
    img2 : "/assets/images/boostank/boos02.png",
    img3 : "/assets/images/boostank/boos03.png",
    img4 : "/assets/images/boostank/boos04.png"
}

export const setImg = (skinId) => {
    if (skinId === 3) {
        store.commit("setTankImg", {...rktank})
    } else if (skinId === 4) {
        store.commit("setTankImg", {...gktank})
    } else if (skinId === 5) {
        store.commit("setTankImg", {...boostank})
    } else if (skinId === 6) {
        store.commit("setTankImg", {...greentank})
    }
}
export const setOpImg = (skinId) => {
    if (skinId === 3) {
        store.commit("setOpTankImg", {...rktank})
    } else if (skinId === 4) {
        store.commit("setOpTankImg", {...gktank})
    } else if (skinId === 5) {
        store.commit("setOpTankImg", {...boostank})
    } else if (skinId === 6) {
        store.commit("setOpTankImg", {...greentank})
    }
}


export const gameConfig = {
    eps: 1e-1,
    inner_walls_count : 40,
    inner_water_count : 20,
    game_over_time_simple : 300,
    game_over_time_normal: 480,
    game_over_time_hard: 720,
    prop_cooling_time: 35,
    init_HP : 3,
    init_speed: 5,
    enemy_protect_time: 5,
    boom_render_time: 1,
    enemy_damage_normal: 1,
    enemy_damage_hard: 2,
    enemy_speed_hard: 1,
}