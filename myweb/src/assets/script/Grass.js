import { GameObject } from "./GameObject.js";

export class Grass extends GameObject{
    constructor(r, c, gamemap) {
        super();
        this.gamemap = gamemap;
        this.r = r;
        this.c = c;

        this.img = new Image();
        this.img.src = "/assets/images/utils/grass.png";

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