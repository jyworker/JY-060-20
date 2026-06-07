export class MultiPlayerSocket {
    constructor(gamemap) {
        this.gamemap = gamemap;
        this.ws = gamemap.store.state.game.socket;
        this.tanks = this.gamemap.tanks;
        this.start();
        this.store = gamemap.store;
    }

    start() {
        this.receive();
    }

    receive() {
        let outer = this;
        this.ws.onmessage = (e) => {
            let data = JSON.parse(e.data);
            let event = data.event;
            if (event === "set_direction") {
                outer.receive_set_direction(data.opponent_userid, data.direction);
            } else if (event === "set_show_fireball") {
                outer.receive_set_show_fireball(
                    data.opponent_userid, 
                    data.x, 
                    data.y, 
                    data.direction,
                    data.skillImg,
                    data.skillDamage,
                    data.skillExtraSpeed
                );
            } else if (event === "set_x_y") {
                outer.receive_set_x_y(data.opponent_userid, data.x, data.y);
            } else if (event === "set_img") {
                outer.receive_set_img(data.opponent_userid, data.direction);
            } else if (event === "set_bot_direction") {
                outer.receive_set_bot_direction(data.set_where, data.direction);
            } else if (event === "update_bot_num") {
                outer.receive_update_bot_num(data.num);
            } else if (event === "send_to_message") {
                outer.receice_message(data.new_message);
            } else if (event === "set_enemy_direction") {
                outer.receice_set_enemy_direction(
                    data.enemy_r,
                    data.enemy_c,
                    data.enemy_init_where,
                    data.direction
                );
            } 
            else if (event === "random_props") {
                outer.receive_random_props(data.props);
            }
        } 
    }

    receive_update_bot_num(num) {
        this.gamemap.update_bot_num(num);
        this.gamemap.store.commit("updateEnemyCount", num);
    }

    send_update_bot_num(num, id) {
        this.ws.send(JSON.stringify({
            'event' : "update_bot_num",
            'opponent_userid' : id,
            'num' : num,
        }));
    }
 
    receive_set_show_fireball(id, x, y, d, img, damage, extraSpeed) {
        for (let obj of this.tanks) {
            if (obj.id === id) {
                obj.set_show_fireball(x, y, d, img, damage, extraSpeed);
            }
        }
    }

    send_set_show_fireball(id, opponent_userid, x, y, d, img, damage, extraSpeed) {
        this.ws.send(JSON.stringify({
            'event' : "set_show_fireball",
            'userid' :  id,
            'opponent_userid' : opponent_userid,
            'x' : x,
            'y' : y,
            'direction' : d,
            'skillImg': img,
            'skillDamage': parseInt(damage),
            'skillExtraSpeed': parseInt(extraSpeed)
        }));
    }

    receive_set_bot_direction(where, d) {
        
        for (let obj of this.tanks) {
            if (obj.is_me === "enemy" && obj.init_where === where) {
                obj.set_direction(d);
            }
        }

    }

    receive_set_direction(id, direction) {
        console.log("asdhn sindsgfnds")
        for (let obj of this.tanks) {
            if (parseInt(obj.id) === id) {
                obj.set_direction(direction);
                break;
            }
        }
    } 

    send_set_direction(id, opponent_userid, direction) {
        this.ws.send(JSON.stringify({
            'event' : "set_direction",
            'userid' : id,
            'opponent_userid' : opponent_userid,
            'direction' : direction
        }));
    }



    receive_set_x_y(id, x, y) {
        //console.log(x, y);
        for (let obj of this.tanks) {
            if (parseInt(obj.id) === id) {
                obj.set_x_y(x, y);
                break;
            }
        }
    }

    send_set_x_y(id, opponent_userid, x, y) {
        this.ws.send(JSON.stringify({
            'event' : "set_x_y",
            'userid' : id,
            'opponent_userid' : opponent_userid,
            'x' : x,
            'y' : y
        }));
    }

    receive_set_img(id, d) {
        
        for (let obj of this.tanks) {
            if (parseInt(obj.id) === id) {
                obj.set_img(d);
                break;
            }
        }
    }

    send_set_img(id, opponent_userid, d) {
        this.ws.send(JSON.stringify({
            'event' : "set_img",
            'userid' : id,
            'opponent_userid' : opponent_userid,
            'direction' : d
        }));
    }



    send_shoot_fireball(id, direction) {
        this.ws.send(JSON.stringify({
            'event' : "shoot_fireball",
            'opponent_userid' : id,
            'shootDirection' : direction
        }));
    } 

    receice_message(msg) {
        this.store.commit("updateOpponentMessage", msg);
    }

    send_set_enemy_direction(opId, r, c, init_where, d) {
        this.ws.send(JSON.stringify({
            'event' : "set_enemy_direction",
            'opponent_userid' : opId,
            'enemy_r' : r,
            'enemy_c': c,
            'enemy_init_where': init_where,
            'direction': d
        }));
    }
    receice_set_enemy_direction(r, c, init_where, direction) {
        for (let obj of this.tanks) {
            if (parseInt(obj.init_where) === parseInt(init_where)) {
                obj.set_enemy_x_y_direcion(r, c, direction);
            }
        }
    }

    receive_random_props(props) {
        this.gamemap.receive_service_prop(props);
    }

}