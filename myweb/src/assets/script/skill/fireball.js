import { GameObject } from "../GameObject.js";


const drr = [0.0, 0.5, 1, 0.5]

const dcc = [0.5, 1, 0.5, 0.0]

export class FireBall extends GameObject{
    constructor(r, c, gamemap, direction, tank, extraDamage, imgSrc, damage, skillExtraSpeed){
        super();
        this.r = r;
        this.c = c;
        this.gamemap = gamemap;
        this.direction = direction;
        this.tank = tank;
        this.damage = damage;
        this.speed = 8;
        this.eps = 1e-1;
        this.radius = this.gamemap.L * 0.3;
        this.extraDamage = extraDamage;
        this.img = new Image();
        this.imgSrc = imgSrc;
        this.angle;
        this.extraSpeed = skillExtraSpeed;
        this.dx;
        this.dy;
    }
    start_set_angle() {
        const L = this.gamemap.L;
        if(this.direction === 0) {
            this.angle = 0;
            this.dx = L / 4;
            this.dy = L / 4;
        } else if(this.direction === 1) {
            this.angle = Math.PI / 2;
            this.dx = L / 4;
            this.dy = -L;
        } else if(this.direction === 2) {
           this.angle = Math.PI;
           this.dx = -L + L / 4;
           this.dy = -L;
        } else if(this.direction === 3) {
           this.angle = Math.PI + Math.PI / 2;
           this.dx = -L + L / 4;
           this.dy = 0;
        }
    }
    start() {
        this.start_set_angle();
        this.img.src = this.imgSrc;
        this.damage += parseInt(this.extraDamage);
        this.speed += parseInt(this.extraSpeed);
    }

    update_move() {
        if(this.direction === 0) {
            this.r -= this.speed * this.timedelta / 1000;
        } else if(this.direction === 1) {
            this.c += this.speed * this.timedelta / 1000;
        } else if(this.direction === 2) {
            this.r += this.speed * this.timedelta / 1000;
        } else if(this.direction === 3) {
            this.c -= this.speed * this.timedelta / 1000;
        }
    }

    destroy_ball() {
        if(this.r < 0 || this.r > this.gamemap.rows) {
            this.destroy();
            return false;
        }
        if(this.c < 0 || this.c > this.gamemap.cols) {
            this.destroy();
            return false;
        }
    }
    update_attack() {
        const walls = this.gamemap.walls;
        // const wall_walls_water = this.gamemap.wall_walls_water;
        const tanks = this.gamemap.tanks;
        const props = this.gamemap.props;

    
        if (this.r < 0 || this.r > this.gamemap.rows || this.c < 0 || this.c > this.gamemap.cols) {
            this.destroy();
            return false;
        }
    

        let d = this.direction;

        let r = this.r + drr[d];
        let c = this.c + dcc[d];

        for (let obj of tanks) {
            if (obj.is_me !== this.tank.is_me) {
                let dr = obj.r;
                let dc = obj.c;
                if ((d ===0 || d === 2) && Math.abs(dr - r) < this.eps && c >= dc && c <= dc + 1) {
                   
                    this.damage_tanks(obj);
                } else if ((d === 1 || d === 3) && Math.abs(dc - c) < this.eps && r >= dr && r <= dr + 1) {
                    this.damage_tanks(obj);
                } 
            }
        }
        for (let obj of props) {
            if (this.tank.is_me !== "enemy" && this.tank.is_me !== "boos") {
                if (obj.isDestroy) continue;

                let dr = obj.r;
                let dc = obj.c;
                if ((d ===0 || d === 2) && Math.abs(dr - r) < this.eps && c >= dc && c <= dc + 1) {
                    this.damage_props(obj);
                } else if ((d === 1 || d === 3) && Math.abs(dc - c) < this.eps && r >= dr && r <= dr + 1) {
                    this.damage_props(obj);
                } 
            }
        }
        for (let obj of walls) {
            let dr = obj.r;
            let dc = obj.c;
            if (obj.isDestroy) continue;

            if ((d ===0 || d === 2) && Math.abs(dr - r) < this.eps && c >= dc && c <= dc + 1) {
                this.damage_walls_water(obj);
                
            } else if ((d === 1 || d === 3) && Math.abs(dc - c) < this.eps && r >= dr && r <= dr + 1) {
                this.damage_walls_water(obj);
            } 
        }
    }
    damage_walls_water(obj) {
        obj.HP -= 1;
        if (obj.HP <= 0) {
            this.gamemap.wall_walls_water[obj.r][obj.c] = 0;
            obj.isDestroy = true;
            obj.destroy();
        }
        this.destroy();
    }
    damage_props(obj) {
        const tanks = this.gamemap.tanks
        if (obj.is_prop === "KillAll") {
            for (let tank of tanks) {
                if (tank.is_me === "enemy" || tank.is_me === "boos") {
                    tank.HP -= 1;
                    tank.update_boom_render_time();
                    if (tank.HP <= 0) {
                        tank.destroy();
                    }
                }
            }
        } else if (obj.is_prop === "RestoreHp"){
            this.tank.HP += 2; 
            this.gamemap.store.commit("updateMeAHP", this.tank.HP);
        } else if (obj.is_prop === "AddTime") {
            this.gamemap.game_over_time += 20;
        }
        obj.isDestroy = true
        obj.destroy();
        this.destroy();
    }

    damage_tanks(obj) {
        if ((obj.is_me === "enemy" || obj.is_me === "boos") && obj.enemy_protect_time > 0) return;

        obj.HP -= this.damage;
        if (obj.is_me === "me_A") {
            this.gamemap.store.commit("updateMeAHP", obj.HP);
        } else if (obj.is_me === "me_B") {
            this.gamemap.store.commit("updateMeBHP", obj.HP);
        }
        if (obj.HP <= 0) {
            obj.destroy();
            if (obj.is_me === "enemy" || obj.is_me === "boos") {
                this.gamemap.tanks_enemy_count_now--;
                this.gamemap.store.commit("updateEnemyCount", this.gamemap.tanks_enemy_count_now);
                if (this.gamemap.store.state.game.mode === "muti") {
                    this.gamemap.web_socket.send_update_bot_num(this.gamemap.tanks_enemy_count_now, this.gamemap.store.state.game.opponent_userid);
                }
            }
        }
        this.destroy();
    }
    update() {
        this.destroy_ball();
        this.update_move();
        this.update_attack();
        this.render();
    }

    render() {
        const ctx = this.gamemap.ctx;
        const L = this.gamemap.L;
        ctx.save();
        ctx.translate((this.c) * L, (this.r) * L);
        ctx.rotate(this.angle);
        ctx.drawImage(this.img, this.dx, this.dy, L / 2, L / 2);
        ctx.restore();
    }

}
