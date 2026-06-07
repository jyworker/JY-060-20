export default {
    state: {
        skinId: '',
        extraDamage: '',
        extraHp: '',
        cooling: '',
        imgSrc1: '',
        imgSrc2: '',
        imgSrc3: '',
        imgSrc4: '',
        superFire: '',

        opskinId: '',
        opextraDamage: '',
        opextraHp: '',
        opcooling: '',
        opimgSrc1: '',
        opimgSrc2: '',
        opimgSrc3: '',
        opimgSrc4: '',
        opsuperFire: '',

    },
    getters: {
    },
    mutations: {  
        setTankSkin(state, tankSkin) {
            state.skinId = tankSkin.skinId,
            state.extraDamage = tankSkin.extraDamage,
            state.extraHp = tankSkin.extraHp,
            state.cooling = tankSkin.cooling
        },
        setSuperFire(state, superFire) {
            state.superFire = superFire
        },
        setTankImg(state, Img) {
            state.imgSrc1 = Img.img1,
            state.imgSrc2 = Img.img2,
            state.imgSrc3 = Img.img3,
            state.imgSrc4 = Img.img4
        },
        setOpTankSkin(state, tankSkin) {
            state.opskinId = tankSkin.opskinId,
            state.opextraDamage = tankSkin.opextraDamage,
            state.opextraHp = tankSkin.opextraHp,
            state.opcooling = tankSkin.opcooling
        },
        setOpTankImg(state, Img){
            state.opimgSrc1 = Img.img1,
            state.opimgSrc2 = Img.img2,
            state.opimgSrc3 = Img.img3,
            state.opimgSrc4 = Img.img4
        },
        setOpSuperFire(state, superFire) {
            state.opsuperFire = superFire;
        }
    },
    actions: {     
    },
    modules: {
    }
}