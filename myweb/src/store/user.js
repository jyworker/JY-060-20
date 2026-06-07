import $ from 'jquery';
import { SkillBase } from '@/assets/script/skill/skillBase';

export default {
    state: {
        id: "",
        username: "",
        photo: "",
        token: "",
        is_login: false,
        pulling_info: true,
        user_status: "",
        rating: "",
        money: "",
        usingTankSkin: "",
        skillPosition: [],
        gameParameter: {}
    },
    getters: {
    },
    mutations: {
        updateUser(state, user) {
            state.id = user.id;
            state.username = user.username;
            state.photo = user.photo;
            state.rating = user.rating;
            state.money = user.money;
            state.is_login = user.is_login;
            state.usingTankSkin = user.usingSkinId;
            state.user_status = user.user_status;
        },
        updateToken(state, token) {
            state.token = token;
        },
        logout(state) {
            state.id = "";
            state.username = "";
            state.photo = "";
            state.token = "";
            state.rating = "";
            state.money = "";
            state.is_login = "";
        },
        updatePullinginfo(state, pulling_info) {
            state.pulling_info = pulling_info;
        },
        updateUserPhoto(state, photo) {
            state.photo = photo;
        },
        updateUsingTankSkin(state, skinId) {
            state.usingTankSkin = skinId;
        },
        updateSkillPosition(state, skillPosition) {
            state.skillPosition = skillPosition;
        },
        setGameParameter(state, gameParameter) {
            state.gameParameter = gameParameter;
        }
    },
    actions: {
        login(context, data) {
            $.ajax({
                url: "http://127.0.0.1:4000/api/user/account/token/",
                type:"post",
                contentType: "application/json;charset=UTF-8",
                dataType: "json",
                data: JSON.stringify({
                    "username" : data.username,
                    "password" : data.password,
                    "uuid" : data.uuid,
                    "code" : data.code,
                }),
                success(resp) {
                    if (resp.success_message === "success") {
                        localStorage.setItem("jwt_token", resp.token);
                        context.commit("updateToken", resp.token);
                        data.success(resp);
                    } else {
                        data.error(resp.success_message);
                    }
                },
                error(resp) {
                    data.error(resp.responseText);
                }
            });
        },
        getinfo(context, data) {
            $.ajax({
                url: "http://127.0.0.1:4000/api/user/account/getinfo/",
                type: "get",
                headers : {
                    Authorization: "Bearer " + context.state.token,
                },
                success(resp){
                    if (resp.success_message === "success") {
                        context.commit("updateUser", {
                            ...resp,
                            is_login : true,
                        });
                        data.success(resp);
                    } else {
                        data.error(resp);
                    }
                },
                error(resp) {
                    data.error(resp);
                }
            });
        },
        getSkillSettings(context) {
            $.ajax({
                url: "http://127.0.0.1:4000/api/skill/get/settings/",
                type: "post",
                headers : {
                    Authorization: "Bearer " + context.state.token,
                },
                success(resp){
                    let record = resp.skillInfos;
                    let skillPosition = [];
                    for (let i = 0; i < record.length; i ++) {
                        if (record[i].skillF === true) {
                            let skill = new SkillBase(
                                record[i].skillId,
                                record[i].skillImg,
                                record[i].skillDamage,
                                record[i].skillCoolingTime,
                                record[i].skillExtraSpeed,
                                record[i].skillF
                            )
                            skillPosition.push(skill);
                        } else {
                            let skill = new SkillBase(
                                null,
                                null,
                                null,
                                null,
                                null,
                                record[i].skillF
                            )
                            skillPosition.push(skill);
                        } 
                    }
                    context.commit("updateSkillPosition", skillPosition);
                }
            });
        },
        setGameConfig(context) {
            $.ajax({
                url: "http://127.0.0.1:4000/api/user/account/game/info/",
                type: "post",
                headers : {
                    Authorization: "Bearer " + context.state.token,
                },
                success(resp){
                    context.commit("setGameParameter", resp);
                    localStorage.setItem("GameConfig", JSON.stringify(resp));
                    
                }
            });
        },
        logout(context) {
            localStorage.removeItem("jwt_token");
            localStorage.removeItem("usingTankSkin");
            localStorage.removeItem("GameConfig");
            context.commit("logout");
        }
    },
    modules: {
    }
}