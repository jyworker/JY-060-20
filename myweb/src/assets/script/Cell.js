
export class Cell {
    constructor(r, c) {
        this.r = r;
        this.c = c;
        this.x = c + 0.5;//canvas的坐标和数组坐标相反
        this.y = r + 0.5;
    }
}