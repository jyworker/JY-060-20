import { GameObject } from "./GameObject";
import { FireBall } from "./skill/fireball.js";
import { normal, easy } from "./algorithm/algorithm.js";
import { findPath } from "./algorithm/astar.js"
import store from '@/store/index'



const enemyImgs = [
    "/assets/images/redtank/r01.png",
    "/assets/images/redtank/r03.png",
    "/assets/images/redtank/r04.png",
    "/assets/images/redtank/r02.png",
]

const boos1Imgs = [
    "/assets/images/boos1/Boos11.png",
    "/assets/images/boos1/Boos12.png",
    "/assets/images/boos1/Boos14.png",
    "/assets/images/boos1/Boos13.png",    
]

const boos2Imgs = [
    "/assets/images/boos2/Boos21.png",
    "/assets/images/boos2/Boos22.png",
    "/assets/images/boos2/Boos24.png",
    "/assets/images/boos2/Boos23.png",
]

const boos3Imgs = [
    "/assets/images/boos3/Boos31.png",
    "/assets/images/boos3/Boos32.png",
    "/assets/images/boos3/Boos34.png",
    "/assets/images/boos3/Boos33.png",
]



const char_num = {
    "q": 0,
    "e": 1,
    "r": 2,
    " ": 3,
}


export class Tank extends GameObject{
    constructor(id, r, c, gamemap, is_me, init_where) {
        super();
        this.id = id;
        this.r = r;
        this.c = c;
        this.gamemap = gamemap;
        this.damage = 0;
        this.is_me = is_me;
        this.init_where = init_where;
        this.direction = -1;
        this.status = "playing"; // playing , over
        this.dr = [-5, 0, 5, 0];
        this.dc = [0, 5, 0, -5];
        this.enemy_dr = [-1, 0, 1, 0];
        this.enemy_dc = [0, 1, 0, -1];
        // this.eps = parseFloat(store.state.user.gameParameter.eps);
        this.eps = 0.1;
        this.img = new Image();
        this.HP = parseInt(store.state.user.gameParameter.initHp);
        this.speed = parseInt(store.state.user.gameParameter.initSpeed);
        this.opImgs = []
        this.Imgs = []
        this.user_Imgs = {}
        this.skills = null;
        if (this.is_me === "me_A") {
            this.skills = store.state.user.skillPosition;
        } else {
            this.skills = [
                null,
                null,
                null,
                store.state.user.skillPosition[3]
            ]
        }
        this.skillsCoolingTime = []
        this.boom_render_time = 0;
        this.enemy_protect_time = 5;
        this.tankAttackStatus = "attack";
    }

    init(boosImg) {
        this.opImgs = [
            store.state.tankskin.opimgSrc1,
            store.state.tankskin.opimgSrc2,
            store.state.tankskin.opimgSrc4,
            store.state.tankskin.opimgSrc3
        ]

        this.Imgs = [
            store.state.tankskin.imgSrc1,
            store.state.tankskin.imgSrc2,
            store.state.tankskin.imgSrc4,
            store.state.tankskin.imgSrc3
        ]
        
        this.user_Imgs = {
            "me_A": this.Imgs,
            "me_B": this.opImgs,
            "enemy": enemyImgs,
            "boos": boosImg
        }

    }

    start() {
        if (this.is_me === "enemy") {
            if (store.state.game.difficulty === "normal") {
                this.damage = 1;
            } else if (store.state.game.difficulty === "hard") {
                this.damage = 2;
                this.speed += 1;
            }
        }
        let boosImg = boos1Imgs;
        if (this.is_me === "boos") {
            if (store.state.game.difficulty === "simple"){
                this.HP = 8;
                this.damage = 1;
                boosImg = boos1Imgs;
            } else if (store.state.game.difficulty === "normal") {
                this.damage = 2;
                this.HP = 12;
                boosImg = boos2Imgs;
            } else if (store.state.game.difficulty === "hard") {
                this.damage = 3;
                this.speed += 1;
                this.HP = 15;
                boosImg = boos3Imgs;
            }
        }
        
        this.init(boosImg);
        if (this.is_me === "me_A") {
            for (let i = 0; i < this.skills.length; i ++ ) {
                if (this.skills[i].f) {
                    this.skillsCoolingTime.push(this.skills[i].coolingTime);
                } else {
                    this.skillsCoolingTime.push(3600);
                }
            }
        }


        if (this.is_me === "me_A") {
            this.img.src = this.user_Imgs[this.is_me][0];
            this.damage = parseInt(store.state.tankskin.extraDamage);
            this.HP += parseInt(store.state.tankskin.extraHp);
            this.gamemap.store.commit("updateMeAHP", this.HP);
            this.add_events_listerening();
            console.log(this);
        }
        if (this.is_me === "me_B") {
            this.img.src = this.user_Imgs[this.is_me][0];
            this.damage = parseInt(store.state.tankskin.opextraDamage);
            this.HP += parseInt(store.state.tankskin.opextraHp);
            this.gamemap.store.commit("updateMeBHP", this.HP);
            console.log(this);
        }
        if(this.is_me === "enemy" ){
            this.img.src = "/assets/images/redtank/r03.png";
            this.random_move_shoot();
        }
        
        if (this.is_me === "boos"){
            this.img.src = boosImg[0];
            this.random_move_shoot();
        }
        
    }
    set_enemy_x_y_direcion(r, c, d) {
        r = parseFloat(r);
        c = parseFloat(c);
        d = parseInt(d);
        this.r = r;
        this.c = c;
        this.direction = d;
        this.move_to();
    }

    set_direction(d) {
        this.direction = d;
        if (this.is_me === "enemy" && this.gamemap.store.state.game.mode === "muti") {
            this.move_to();
        }
    }

    random_move_shoot() {
        if (this.gamemap.store.state.game.mode === "single") {
            let outer = this;
            let timeval_move_robot = setInterval(() => {
                if (outer.status === "over") {
                    clearInterval(timeval_move_robot);
                }
                let player = outer.gamemap.tanks[0];
                let tankc = player.c;
                let tankr = player.r;
                let d = easy();
                if (store.state.game.difficulty === "normal" && outer.tankAttackStatus === "attack") {
                    d = normal(outer.r, outer.c, tankr, tankc ,outer.gamemap.wall_walls_water, outer.gamemap.rows, outer.gamemap.cols)
                } else if (store.state.game.difficulty === "hard" && outer.tankAttackStatus === "attack"){
                    d = findPath(outer.r, outer.c, tankr, tankc ,outer.gamemap.wall_walls_water, outer.gamemap.rows, outer.gamemap.cols)
                }
                let random = Math.random();
                if (store.state.game.difficulty === "normal") {
                    if (player.HP <= 2 && random < 0.3) {
                        outer.tankAttackStatus = "protect";
                    }else {
                        outer.tankAttackStatus = "attack";
                    }
                } else if (store.state.game.difficulty === "hard") {
                    if (player.HP <= 3 && random < 0.5) {
                        outer.tankAttackStatus = "protect";
                    }else {
                        outer.tankAttackStatus = "attack";
                    }
                }
                
                outer.set_direction(d);
                outer.move_to();
            }, 2000);
        } else if(
                store.state.game.mode === "muti" &&
                store.state.game.start_where === "left") {
            let outer = this;
            let timeval_move_robot = setInterval(() => {
                if (outer.status === "over") {
                    clearInterval(timeval_move_robot);
                }
                let tankc = outer.gamemap.tanks[0].c;
                let tankr = outer.gamemap.tanks[0].r;
                let d = easy();
                if (store.state.game.difficulty === "normal") {
                    d = normal(outer.r, outer.c, tankr, tankc ,outer.gamemap.wall_walls_water, outer.gamemap.rows, outer.gamemap.cols)
                } else if (store.state.game.difficulty === "hard"){
                    d = findPath(outer.r, outer.c, tankr, tankc ,outer.gamemap.wall_walls_water, outer.gamemap.rows, outer.gamemap.cols)
                }
                outer.set_direction(d);
                outer.move_to();
                outer.gamemap.web_socket.send_set_enemy_direction(
                        store.state.game.opponent_userid,
                        outer.r,
                        outer.c,
                        outer.init_where,
                        d
                )
            }, 1000);
        }

        let timeval_showfireball = setInterval(() => {
            if (this.status === "over") {
                clearInterval(timeval_showfireball);
            } else if (this.status === "playing") {
                this.show_fireball(this.skills[3]);
            }
        },2500);
    }
    //GPT开始
    add_events_listerening() {
        if (this.status === "over") {
            return false;
        }

        const ctx = this.gamemap.ctx;
        let left = false, right = false, top = false, bottom = false;
        ctx.canvas.focus();

        ctx.canvas.addEventListener("keydown", e => {
            if (e.key === 'w') {
                this.handleKey('w', 0);
                top = true;
            } else if (e.key === 'd') {
                this.handleKey('d', 1);
                right = true;
            } else if (e.key === 's') {
                this.handleKey('s', 2);
                bottom = true;
            } else if (e.key === 'a') {
                this.handleKey('a', 3);
                left = true;
            } else if ([' ', 'q', 'e', 'r'].includes(e.key)) {
                this.handleSpecialKey(e.key);
            }
        });

        ctx.canvas.addEventListener("keyup", e => {
            if (e.key === 'w') top = false;
            else if (e.key === 'd') right = false;
            else if (e.key === 's') bottom = false;
            else if (e.key === 'a') left = false;
        });

        setInterval(() => {
            if (top) this.movePlayer(0);
            else if (right) this.movePlayer(1);
            else if (bottom) this.movePlayer(2);
            else if (left) this.movePlayer(3);
        }, 50);
    }

    handleKey(key, direction) {
        if (this.id === this.gamemap.store.state.user.id) {
            this.gamemap.web_socket.send_set_img(this.gamemap.store.state.user.id, this.gamemap.store.state.game.opponent_userid, direction);
        }
    }

    handleSpecialKey(key) {
        if (this.skillsCoolingTime[char_num[key]] < this.eps) {
            //console.log(this.skillsCoolingTime[char_num[key]]);
            this.show_fireball(this.skills[char_num[key]]);
            this.skillsCoolingTime[char_num[key]] = this.skills[char_num[key]].coolingTime;
        }
    }

    movePlayer(direction) {
        this.set_direction(direction);
        this.move_to();
    }

    show_fireball(skill) {
        let d = this.direction;
        let id = this.gamemap.store.state.user.id;
        if (id === this.id) {
            this.gamemap.web_socket.send_set_show_fireball(
                    id,
                    this.gamemap.store.state.game.opponent_userid,
                    this.r,
                    this.c,
                    d,
                    skill.img,
                    skill.damage,
                    skill.extraSpeed
            )

        }
        new FireBall(
                this.r, this.c,
                this.gamemap, d, this, this.damage,
                skill.img, skill.damage, skill.extraSpeed
        )

    }

    set_show_fireball(x, y, d, img, damage, extraSpeed) {
        new FireBall(
                parseFloat(x),
                parseFloat(y),
                this.gamemap,
                parseInt(d),
                this,
                this.damage,
                img,
                parseInt(damage),
                parseInt(extraSpeed)
        )
    }

    move_to() {
        
        
        let d = this.direction;
        let tr = 0, tc = 0;
        if (d !== -1) {
            this.img.src = this.user_Imgs[this.is_me][d];
            if (this.judge_hinder(d)) {
                if (this.is_me === "me_A" || this.is_me === "me_B") {
                    tr += this.dr[d] * this.timedelta / 1000;
                    tc += this.dc[d] * this.timedelta / 1000;
                } else if (this.is_me === "enemy" || this.is_me === "boos") {
                    tr += this.enemy_dr[d] * this.timedelta / 1000;
                    tc += this.enemy_dc[d] * this.timedelta / 1000;
                }
            }
        }
        this.r += tr;
        this.c += tc;

        if (this.id === this.gamemap.store.state.user.id) {
            this.gamemap.web_socket.send_set_x_y(this.gamemap.store.state.user.id, this.gamemap.store.state.game.opponent_userid, this.r, this.c);
        }
    }

    set_img(d) {
        this.img.src = this.user_Imgs[this.is_me][d];
    }

    set_x_y(x, y) {
        this.r = parseFloat(x);
        this.c = parseFloat(y);
    }

    // judge_hinder(direction) {
    //    
    //     let x = this.r;
    //     let y = this.c;
    //    
    //     const map = this.gamemap.wall_walls_water;
    //     if (direction === 0) {
    //         let tempX = parseInt(x + this.eps)
    //         let tempY = Math.min(parseInt(y + 1 - this.eps), 24);
    //         tempX = Math.max(0, tempX)
    //        
    //         console.log("自己的位置：",parseInt(x), parseInt(y), x, y);
    //         console.log("自己正上方检测位置", tempX, parseInt(y), "mapNum:", map[tempX][parseInt(y)]);
    //         console.log("自己正上方左侧检测位置", tempX, tempY, "mapNum:", map[tempX][tempY]);
    //        
    //         if (map[tempX][parseInt(y)] !== 0 || map[tempX][tempY] !== 0) {
    //             console.log("自己正上方检测到障碍物")
    //             // this.r = tempX + 1;
    //             return false;
    //         }
    //        
    //         // if (map[tempX][tempY] !== 0 && x > tempX + 1 - this.eps) {
    //         //     console.log("自己正上方左侧检测到障碍物")
    //         //     this.r = tempX + 1;
    //         //     return false;
    //         // }
    //        
    //     } else if (direction === 1) {
    //         let tempY = Math.min(parseInt(y + 1 - this.eps), 24);
    //         let tempX = Math.min(parseInt(x + 1 - this.eps), 12);
    //
    //         console.log("自己的位置：",parseInt(x), parseInt(y), x, y);
    //         console.log("自己正右方检测位置", parseInt(x), tempY, "mapNum:", map[parseInt(x)][tempY]);
    //         console.log("自己正右方下侧检测位置", tempX, tempY, "mapNum:", map[tempX][tempY]);
    //        
    //         if (map[parseInt(x)][tempY] !== 0 || map[tempX][tempY] !== 0) {
    //             // this.c = tempY - 1 - 0.1;
    //             return false
    //         }
    //     } else if (direction === 2) {
    //         let tempX = Math.min(parseInt(x + 1 - this.eps), 12);
    //         let tempY = Math.min(parseInt(y + 1 - this.eps), 24);
    //         if (map[tempX][parseInt(y)] !== 0 || map[tempX][tempY] !== 0) {
    //             // this.r = tempX - 1;
    //             return false;
    //         }
    //     } else if (direction === 3) {
    //         let tempY = Math.max(parseInt(y + this.eps), 0);
    //         let tempX = Math.min(parseInt(x + 1 - this.eps), 12); 
    //         if (map[parseInt(x)][tempY] !== 0 || map[tempX][tempY] !== 0) {
    //             // this.c = tempY + 1;
    //             return false;
    //         }
    //     }
    //    
    //     return true;
    // }


    judge_hinder(direction) {
        if (direction === -1) return false;

        let x = this.r;
        let y = this.c;

        const map = this.gamemap.wall_walls_water;

        let dx = Math.floor(this.r);
        let dy = Math.floor(this.c);

        const eps = 0.1; // 减小误差范围，提高灵敏度

        if (direction === 0) {
            let ddx = Math.max(dx - 1, 0);
            if (x < this.eps) return false;
            if (map[ddx][dy] !== 0) {
                if (Math.abs(x - dx) < eps) {
                    return false;
                }
            }
            if (map[ddx][dy + 1] !== 0 && y - dy > this.eps) {
                if (Math.abs(x - dx) < eps) {
                    return false;
                }
            }
        } else if (direction === 1) {
            let ddx = Math.min(dx + 1, this.gamemap.rows - 1);
            const R = this.gamemap.rows;
            if (map[dx][dy + 1] !== 0) {
                if (dx === R - 2 && Math.abs(dx + 1 - x) < eps) {
                    return true;
                }
                if (y - dy < this.eps) {
                    return false;
                }
            }
            if (map[ddx][dy + 1] !== 0 && x - dx > this.eps) {
                if (y - dy < this.eps) {
                    return false;
                }
            }
        } else if (direction === 2) {
            let ddx = Math.min(dx + 1, this.gamemap.rows - 1);
            if (this.gamemap.rows - 1 - x < 0.01) return false;
            if (map[ddx][dy] !== 0) {
                if (Math.abs(x - dx) < eps) {
                    return false;
                }
            }
            if (map[ddx][dy + 1] !== 0 && y - dy > this.eps) {
                if (Math.abs(x - dx) < eps) {
                    return false;
                }
            }
        } else if (direction === 3) {
            let ddx = Math.min(dx + 1, this.gamemap.rows - 1);
            const R = this.gamemap.rows;
            if (map[dx][dy - 1] !== 0) {
                if (dx === R - 2 && Math.abs(dx + 1 - x) < eps) {
                    return true;
                }
                if (y - dy < this.eps) {
                    return false;
                }
            }
            if (map[ddx][dy - 1] !== 0 && x - dx > this.eps) {
                if (y - dy < this.eps) {
                    return false;
                }
            }
        }
        return true;
    }




    update() {
        this.render();
        if(this.is_me === "enemy" || this.is_me === "boos") {
            this.move_to();
            this.boom_render();
            if (this.enemy_protect_time > 0) {
                this.enemy_protect_render();
            }
        }
        if (this.is_me !== "me_B") {
            for (let i = 0; i < this.skillsCoolingTime.length; i ++) {
                this.skillsCoolingTime[i] -= this.timedelta / 1000;
            }
        }
    }

    on_destroy() {
        for (let i = 0; i < this.gamemap.tanks.length; i ++ ) {
            const obj = this.gamemap.tanks[i];
            if (this === obj) {
                if (obj.is_me === "me_A" || obj.is_me === "me_B") {
                    this.gamemap.now_me_count --;
                }
                obj.status = "over";
                this.gamemap.tanks.splice(i, 1);
                break;
            }
        }
        if (this.gamemap.tanks_enemy_count < this.gamemap.init_enemy_count_max) {
            for (let i = 0; i < 3; i ++ ) {
                if (i === this.init_where) {
                    this.gamemap.three_where_enemy[i] = false;
                }
            }
        }
        this.gamemap.now_enemy_count_max -- ;
    }

    render() {
        const L = this.gamemap.L;
        const ctx = this.gamemap.ctx;
        ctx.drawImage(this.img, this.c * L, this.r * L, L, L);
        if (this.is_me === "me_A") {
            this.render_skill_cooling();
        }
    }
    render_skill_cooling() {
        const L = this.gamemap.L;
        const ctx = this.gamemap.ctx;
        let x = 18.5,y= 12,r=0.50;
        let scale= L;

        for (let i = 0; i < this.skills.length - 1; i++) {
            if (!this.skills[i].f) continue;

            let img = new Image();
            img.src = this.skills[i].img;
            x += 1.5;
            ctx.save();
            ctx.beginPath();
            ctx.arc(x*scale, y*scale, r*scale, 0, Math.PI * 2, false);
            ctx.stroke();
            ctx.clip();
            ctx.drawImage(img, (x - r)*scale, (y - r)*scale, (r*2)*scale, (r*2)*scale);
            ctx.restore();
        }
        x = 18.5, y= 12, r=0.50;
        for (let i = 0; i < this.skillsCoolingTime.length - 1; i++) {
            x += 1.5;
            if (this.skillsCoolingTime[i] > 0) {
                ctx.beginPath();
                ctx.moveTo(x*scale,y*scale);
                ctx.arc(x*scale, y*scale, r*scale, 0-Math.PI/2, Math.PI * 2 * (1-this.skillsCoolingTime[i] / this.skills[i].coolingTime)-Math.PI/2, false);
                ctx.lineTo(x*scale,y*scale);
                ctx.fillStyle = "rgba(0,0,255,0.6)";
                ctx.fill();
            }
        }

    }

    update_boom_render_time() {
        this.boom_render_time = 1;
    }
    boom_render() {
        this.boom_render_time = Math.max(0 ,this.boom_render_time - this.timedelta / 1000);
        if (this.boom_render_time > 0) {
            const L = this.gamemap.L;
            const ctx = this.gamemap.ctx;
            let boom_img = new Image();
            boom_img.src = "/assets/images/prop/BoomB.png"
            ctx.drawImage(boom_img, this.c * L, this.r * L, L, L);
        }
    }
    enemy_protect_render() {
        this.enemy_protect_time -= this.timedelta / 1000;
        const L = this.gamemap.L;
        const ctx = this.gamemap.ctx;
        let wudi_img = new Image();
        wudi_img.src = "/assets/images/wudi/wudi.png"
        ctx.drawImage(wudi_img, this.c * L, this.r * L, L, L);
    }
}