const dx = [-1, 0, 1, 0];
const dy = [0, 1, 0, -1];

// 初始化答案数组
const init_ans = (rows, cols) => {
    return Array.from({ length: rows }, () => Array(cols).fill(10000));
};

// 初始化状态数组
const init_st = (rows, cols) => {
    return Array.from({ length: rows }, () => Array(cols).fill(false));
};

// 寻找玩家位置并确定机器人下一步的方向
export const normal = (r, c, tankr, tankc, gamemap, rows, cols) => {
    [r, c] = [Math.floor(r), Math.floor(c)];
    let x = Math.floor(tankr);
    let y = Math.floor(tankc);

    let ans = init_ans(rows, cols);
    let st = init_st(rows, cols);
    let q = [];

    q.push({ x, y });
    ans[x][y] = 0;

    while (q.length) {
        let t = q.shift();
        let tx = t.x;
        let ty = t.y;
        for (let i = 0; i < 4; i++) {
            let x = tx + dx[i];
            let y = ty + dy[i];

            if (x < 0 || x >= rows || y < 0 || y >= cols || gamemap[x][y]) continue;

            if (!st[x][y]) {
                q.push({ x, y });
                ans[x][y] = Math.min(ans[x][y], ans[tx][ty] + 1);
                st[x][y] = true;

                if (tx === r && ty === c) break;
            }
        }
    }
    for (let i = 0; i < 4; i++) {
        let x = r + dx[i];
        let y = c + dy[i];

        if (x < 0 || x >= rows || y < 0 || y >= cols || gamemap[x][y]) continue;

        if (ans[r][c] - 1 === ans[x][y]) return i;
    }

    return Math.floor(Math.random() * 4);
};


//判断地图
let cnt = 0;

const dfs = (x, y, st, g, rows, cols) => {
    if (cnt >= 3) return ;

    for (let i = 0; i < 4; i ++) {
        let xx = x + dx[i];
        let yy = y + dy[i];
        if (xx < 0 || xx >= rows || yy < 0 || yy >= cols || g[xx][yy] || st[xx][yy]) continue;
        st[xx][yy] = true;
        if (xx === 0 && yy === 0) cnt ++;
        if (xx === 0 && yy === parseInt(cols / 2)) cnt ++;
        if (xx === 0 && yy === cols - 1) cnt ++;
        dfs(xx, yy, st, g, rows, cols);
    }
}

export const judge_map = (g, rows, cols) => {
    cnt = 0;
    let st = init_st(rows, cols);
    
    let x = rows - 1;
    let y = parseInt(cols / 2);
    st[x][y] = true;

    dfs(x, y, st, g, rows, cols);
    return cnt >= 3;
    
}
//随机方向
export const easy = () => {
    return Math.floor(Math.random() * 4);
} 