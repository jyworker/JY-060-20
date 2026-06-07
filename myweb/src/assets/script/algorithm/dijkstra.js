const dx = [-1, 0, 1, 0];
const dy = [0, 1, 0, -1];

const init_dist = (rows, cols) => {
    let dist = []
    for (let i = 0; i < rows; i ++) {
        dist[i] = [];
        for (let j = 0; j < cols; j ++) {
            dist[i][j] = Infinity;
        }
    }
    return dist;
}

const init_st = (rows, cols) => {
    let ans = []
    for (let i = 0; i < rows; i ++) {
        ans[i] = [];
        for (let j = 0; j < cols; j ++) {
            ans[i][j] = false
        }
    }
    return ans;
}

const reconstructPath = (prev, startx, starty, endx, endy) => {
    let path = [];
    let current = [endx, endy];
    while (current[0] != startx || current[1] != starty) {
        path.unshift(current);
        current = prev[current[0]][current[1]];
    }
    path.unshift(current);
    return path;
}

export const dij = (r, c, tankr, tankc, gamemap, rows, cols) => {
    r = Math.floor(r);
    c = Math.floor(c);
    let x = Math.floor(tankr);
    let y = Math.floor(tankc);

    let dist = init_dist(rows, cols);
    dist[r][c] = 0; // 起始距离为 0
    let st = init_st(rows, cols);
    let pq = new PriorityQueue(); // 优先队列，存储 (distance, x, y) 的元组
    pq.enqueue([0, r, c]); // 添加起始单元格

    while (pq.size > 0) {
        let [curDist, cx, cy] = pq.dequeue();
        if (st[cx][cy]) continue; // 已访问的单元格跳过

        st[cx][cy] = true; // 标记为已访问

        if (cx == tankr && cy == tankc) { // 达到目标
            return reconstructPath(prev, r, c, tankr, tankc);
        }

        for (let i = 0; i < 4; i ++) {
            let nx = cx + dx[i];
            let ny = cy + dy[i];

            if (nx < 0 || nx >= rows || ny < 0 || ny >= cols || gamemap[nx][ny]) continue; // 跳过无效或障碍单元格

            let newDist = curDist + 1;
            if (newDist < dist[nx][ny]) { // 如果距离更短
                dist[nx][ny] = newDist; // 更新距离
                pq.enqueue([newDist, nx, ny]); // 添加到优先队列
            }
        }
    }

    return [x, y]; // 如果找不到路径，返回起始位置
}