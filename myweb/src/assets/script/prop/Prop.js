import { GameObject  } from "../GameObject";

export class Prop extends GameObject{
    constructor(r, c, gamemap, is_prop) {
        super();
        this.r = r;
        this.c = c,
        this.gamemap = gamemap;
        this.HP = 1;
        this.is_prop = is_prop;
        this.img = new Image();
        this.isDestroy = false;
        if (this.is_prop === "KillAll") {
            this.img.src = "/assets/images/prop/Boom.png";
        } else if (this.is_prop === "RestoreHp"){
            this.img.src = "/assets/images/prop/AddHp.png";
        } else if (this.is_prop === "AddTime"){
            this.img.src = "/assets/images/prop/time.png";
        }
    }
    
    update() {
        this.render();
    }

    render() {
        const L = this.gamemap.L;
        const ctx = this.gamemap.ctx;
        ctx.drawImage(this.img, this.c * L, this.r * L, L, L);
    }
}