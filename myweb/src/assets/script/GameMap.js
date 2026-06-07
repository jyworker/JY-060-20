import { GameObject } from './GameObject.js'
import { Grass } from './Grass.js';
import { Tank } from './tank.js';
import { Wall } from './Wall.js';
import { Water } from './Water.js'; 
import { MultiPlayerSocket } from './socket.js';
import { judge_map } from './algorithm/algorithm.js';
import { Prop } from './prop/Prop.js';

export class GameMap extends GameObject{
    constructor(ctx, parent, store) {
        super();
        this.ctx = ctx;
        this.parent = parent;
        this.store = store;
        this.L = 0;
        this.rows = parseInt(store.state.user.gameParameter.rowNum);
        this.cols = parseInt(store.state.user.gameParameter.colNum);
        this.inner_walls_count = parseInt(store.state.user.gameParameter.innerWallsCount);
        this.inner_water_count = parseInt(store.state.user.gameParameter.innerWaterCount);
        this.wall_walls_water = [];
        this.walls = [];
        this.tanks = [];
        this.tanks_enemy_count = 0;//人机已经存在数量
        // this.tanks_enemy_count_now = parseInt(store.state.user.gameParameter.initEnemyCountSimple);//人机总共的数量
        this.tanks_enemy_count_now = 4;
        this.three_where_enemy = [];
        this.now_enemy_count_max = 0;//人机场上的数量
        this.now_me_count = 0;
        this.web_socket = null;
        
        this.prop_cooling_time = parseInt(store.state.user.gameParameter.propCoolingTime);//道具产生时间
        this.props = [];
        //聊天系统
        this.init_enemy_count_max = this.tanks_enemy_count_now;
        this.game_over_time = parseInt(store.state.user.gameParameter.gameOverTimeSimple);
        this.game_over_time_commit = 1;
        if (this.store.state.game.mode === "single") {
            this.now_me_count = 1;
        } else if (this.store.state.game.mode === "muti") {
            this.now_me_count = 2;
        }
    }

    init() {
        if (this.store.state.game.difficulty === "normal") {
            this.tanks_enemy_count_now = this.store.state.user.gameParameter.initEnemyCountNormal;
            this.game_over_time = this.store.state.user.gameParameter.gameOverTimeNormal;
        } else if (this.store.state.game.difficulty === "hard") {
            this.tanks_enemy_count_now = this.store.state.user.gameParameter.initEnemyCountHard;
            this.game_over_time = this.store.state.user.gameParameter.gameOverTimeHard;
        }
        this.store.commit("updateGameOverTime", this.game_over_time);
        this.web_socket = new MultiPlayerSocket(this);
        this.store.commit("updateEnemyCount", this.tanks_enemy_count_now);
        this.init_enemy_count_max = this.tanks_enemy_count_now;
        for(let i = 0; i < 3; i ++ ) {
            this.three_where_enemy[i] = false;
        }
        for (let i = 0; i < this.rows; i ++ ) {
            this.wall_walls_water[i] = [];
            for(let j = 0; j < this.cols; j ++ ) {
                this.wall_walls_water[i][j] = 0;
            }
        }
    }

    start() {
        this.init();
        if (this.store.state.game.mode === "single") this.create_walls();
        if (this.store.state.game.mode === "muti") this.muti_create_walls();
        this.show_player();  
    }

    muti_create_walls() {
        this.wall_walls_water = this.store.state.game.water_wall_map;
        for (let r = 0; r < this.rows; r ++ ) {
            for (let c = 0; c < this.cols; c ++ ) {
                new Grass(r, c, this);
                if(this.wall_walls_water[r][c] === 1) {
                    this.walls.push(new Wall(r, c, this));
                } else if(this.wall_walls_water[r][c] === 2) {
                    new Water(r, c, this);
                } 
            } 
        }   
    }

    show_enemy() {
        if(this.now_enemy_count_max < 3 && this.tanks_enemy_count < this.init_enemy_count_max) {
            for(let i = 0; i < 3; i ++ ) {
                if(this.three_where_enemy[i] === false) {
                    if (this.tanks_enemy_count !== this.init_enemy_count_max - 1) {
                        if(i === 0) {
                            this.tanks.push(new Tank(null, 0, 0, this, "enemy", i));
                        } else if(i === 1) {
                            this.tanks.push(new Tank(null, 0, Math.floor(this.cols / 2), this, "enemy", i));
                        } else if(i === 2) {
                            this.tanks.push(new Tank(null, 0, this.cols - 1, this, "enemy", i));
                        }
                    } else {
                        if (i === 0) {
                            this.tanks.push(new Tank(null, 0, 0, this, "boos", i));
                        } else if (i === 1) {
                            this.tanks.push(new Tank(null, 0, Math.floor(this.cols / 2), this, "boos", i));
                        } else if (i === 2) {
                            this.tanks.push(new Tank(null, 0, this.cols - 1, this, "boos", i));
                        }
                    }
                    this.now_enemy_count_max ++;
                    this.tanks_enemy_count ++;
                    this.three_where_enemy[i] = true;
                }
            }
        }
    }

    show_player() {
        if (this.store.state.game.mode === "single")
            this.tanks.push(new Tank(null, this.rows -1, parseInt(this.cols / 2), this, "me_A", 4));
        else if (this.store.state.game.mode === "muti") {
            if (this.store.state.game.start_where === "left") {
                this.tanks.push(new Tank(this.store.state.user.id, this.rows -1, parseInt(this.cols / 2) - 1, this, "me_A", 4));
                this.tanks.push(new Tank(this.store.state.game.opponent_userid, this.rows -1, parseInt(this.cols / 2) + 1, this, "me_B", 4));
            } else if (this.store.state.game.start_where === "right") {
                this.tanks.push(new Tank(this.store.state.user.id, this.rows -1, parseInt(this.cols / 2) + 1, this, "me_A", 4));
                this.tanks.push(new Tank(this.store.state.game.opponent_userid, this.rows -1, parseInt(this.cols / 2) - 1, this, "me_B", 4));
                
            }
            
        }
            
    } 

    update_bot_num(num) {
        this.tanks_enemy_count_now = num;
    }

    init_create_walls() {
        let gg = []
        for (let i = 0; i < this.rows; i ++ ) {
            gg[i] = [];
            for(let j = 0; j < this.cols; j ++ ) {
                gg[i][j] = 0;
            }
        }
        return gg;
    }

    create_walls() {
        let g = [];
        //初始化草地
        
        for (let i = 0; i < 10000; i ++) {
            g = this.init_create_walls();
            for(let i = 0; i < this.inner_walls_count; i ++ ) {
                for (let j = 0; j < 1000; j ++ ) {
                    let r = parseInt(Math.random() * this.rows);
                    let c = parseInt(Math.random() * this.cols);
                    if (g[r][c] !== 0) continue; 
                    if (r == this.rows - 1 && c == parseInt(this.cols / 2) || r == 0 && c == 0 || r == 0 && c == parseInt(this.cols / 2) || r == 0 && c == this.cols - 1) continue;
                    if (r == this.rows - 1 && c == parseInt(this.cols / 2) - 1 || r == this.rows - 1 && c == parseInt(this.cols / 2) + 1) continue;
                    g[r][c] = 1;
                    break;
                }
            }
            for(let i = 0; i < this.inner_water_count; i ++ ) {
                for (let j = 0; j < 1000; j ++ ) {
                    let r = parseInt(Math.random() * this.rows);
                    let c = parseInt(Math.random() * this.cols);
                    if (g[r][c] !== 0) continue; 
                    if (r == this.rows - 1 && c == parseInt(this.cols / 2) || r == 0 && c == 0 || r == 0 && c == parseInt(this.cols / 2) || r == 0 && c == this.cols - 1) continue;
                    if (r == this.rows - 1 && c == parseInt(this.cols / 2) - 1 || r == this.rows - 1 && c == parseInt(this.cols / 2) + 1) continue;
                    g[r][c] = 2;
                    break;
                }
            }
            if (judge_map(g, this.rows, this.cols)) break;
        }
        
        this.wall_walls_water = g;
        
        for (let r = 0; r < this.rows; r ++ ) {
            for (let c = 0; c < this.cols; c ++ ) {
                new Grass(r, c, this);
                if(this.wall_walls_water[r][c] == 1) {
                    this.walls.push(new Wall(r, c, this));
                } else if(this.wall_walls_water[r][c] == 2) {
                    new Water(r, c, this);
                } 
            } 
        }   
    }

    update_size() {
        this.L = parseInt(Math.min(this.parent.clientWidth / this.cols, this.parent.clientHeight / this.rows));
        this.ctx.canvas.width = this.L * this.cols;
        this.ctx.canvas.height = this.L * this.rows;
    }

    judge_tank_die() {
        if (this.now_me_count <= 0 || this.game_over_time < 0) {
            this.store.commit("updateLoser", "loser");
            this.store.commit("updateStatus", "over");
            this.destroy();
        }
        if (this.now_enemy_count_max <= 0) {
            this.store.commit("updateLoser", "win");
            this.store.commit("updateStatus", "over");
            this.destroy();
        }
        
    }
    update_game_over_time () {
        this.game_over_time_commit -= this.timedelta / 1000;
        if (this.game_over_time_commit <= 0) {
            this.game_over_time_commit = 1;
            this.store.commit("updateGameOverTime", parseInt(this.game_over_time));
        }
    }
    update() {
        this.game_over_time -= this.timedelta / 1000;
        this.update_game_over_time();
        this.show_enemy();
        this.judge_tank_die();
        this.update_size();
        this.prop_cooling_time -= this.timedelta / 1000;
        if (this.store.state.game.mode === "single")
            if (this.prop_cooling_time < 0)
                this.create_prop();
    }
    
    receive_service_prop(props) {
        if (this.prop_cooling_time > 0) return;
        for (let obj of this.props) {
            obj.destroy();
        }
        this.props = [];
        for (let i = 0; i < props.length; i ++) {
            if (props[i].props === "KillAll") {
                this.props.push(
                        new Prop(props[i].r, props[i].c, this, "KillAll")
                )
            } else if (props[i].props === "RestoreHp") {
                this.props.push(
                        new Prop(props[i].r, props[i].c, this, "RestoreHp")
                )
            } else if (props[i].props === "AddTime") {
                this.props.push(
                        new Prop(props[i].r, props[i].c, this, "AddTime")
                )
            }
        }
        this.prop_cooling_time = 40;
    } 
    
    create_prop() {
        for (let obj of this.props) {
            obj.destroy();
        }
        this.props = [];
        this.prop_cooling_time = Math.floor(Math.random() * 11) + 30;

        const randomNum = Math.random() < 0.5 ? 2 : 3; 
        for (let i = 0; i < randomNum; i ++) {
            const propRandom = Math.floor(Math.random() * 3);
            if (propRandom === 0) {
                this.props.push(new Prop(Math.random() * this.rows, Math.random() * this.cols, this, "KillAll"));
            } else if (propRandom === 1){
                this.props.push(new Prop(Math.random() * this.rows, Math.random() * this.cols, this, "RestoreHp"));
            } else if (propRandom === 2) {
                this.props.push(new Prop(Math.random() * this.rows, Math.random() * this.cols, this, "AddTime"));
            }
        }
    }

}