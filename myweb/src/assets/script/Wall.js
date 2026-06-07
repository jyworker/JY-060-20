import { GameObject } from "./GameObject.js";

export class Wall extends GameObject{
    constructor(r, c, gamemap) {
        super();
        this.r = r;
        this.c = c;
        this.gamemap = gamemap;
        this.HP = 3;
        this.img = new Image();
        this.img.src = "/assets/images/utils/wall.png";
        this.isDestroy = false;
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