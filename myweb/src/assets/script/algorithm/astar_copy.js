
const dx = [-1, 1, 0, 0]; // 上、下、左、右的x偏移量
const dy = [0, 0, -1, 1]; // 上、下、左、右的y偏移量
class Node {
    constructor(x, y, g, h) {
        this.x = x; // 节点的x坐标
        this.y = y; // 节点的y坐标
        this.g = g; // 从起始节点到当前节点的实际代价
        this.h = h; // 从当前节点到目标节点的估计代价
        this.f = g + h; // 节点的总代价
        this.parent = null; // 父节点
    }
}

// 计算两个节点之间的曼哈顿距离
const manhattanDistance = (node1, node2) => {
    return Math.abs(node1.x - node2.x) + Math.abs(node1.y - node2.y);
};

// 寻找路径
export const findPath = (startX, startY, endX, endY, gamemap, rows, cols) => {
    // 创建起始节点和目标节点
    const startXInt = Math.floor(startX);
    const startYInt = Math.floor(startY);
    const endXInt = Math.floor(endX);
    const endYInt = Math.floor(endY);
    const startNode = new Node(startXInt, startYInt, 0, 0);
    const endNode = new Node(endXInt, endYInt, 0, 0);
    // 创建开放列表和关闭列表
    const openList = [];
    const closedList = [];

    // 将起始节点加入开放列表
    openList.push(startNode);

    // 循环直到开放列表为空
    while (openList.length > 0) {
        // 在开放列表中找到f值最小的节点，作为当前节点
        let currentNode = openList[0];
        let currentIndex = 0;
        for (let i = 1; i < openList.length; i++) {
            if (openList[i].f < currentNode.f) {
                currentNode = openList[i];
                currentIndex = i;
            }
        }

        // 将当前节点从开放列表中移除，并加入关闭列表
        openList.splice(currentIndex, 1);
        closedList.push(currentNode);

        // 如果当前节点是目标节点，说明找到了路径
        if (currentNode.x === endNode.x && currentNode.y === endNode.y) {
            let path = [];
            let current = currentNode;
            while (current !== null) {
                path.unshift({ x: current.x, y: current.y });
                current = current.parent;
            }
            return path;
            // if (path.length >= 1) {
            //     const nextNode = path[1];
            //     const dx = nextNode.x - startXInt;
            //     const dy = nextNode.y - startYInt;
            //     if (dx === 1 && dy === 0) {
            //         return 2;
            //     } else if (dx === -1 && dy === 0) {
            //         return 0
            //     } else if (dx === 0 && dy === 1) {
            //         return 1;
            //     } else if (dx === 0 && dy === -1) {
            //         return 3;
            //     }
            // }
        }

        // 获取当前节点的相邻节点
        const neighbors = [];
        for (let i = 0; i < 4; i++) {
            const nx = Math.floor(currentNode.x) + dx[i];
            const ny = Math.floor(currentNode.y) + dy[i];

            // 判断相邻节点是否合法
            if (nx >= 0 && nx < rows && ny >= 0 && ny < cols && gamemap[nx][ny] === 0) {
                neighbors.push(new Node(nx, ny, 0, 0));
            }
        }

        // 遍历相邻节点
        for (let i = 0; i < neighbors.length; i++) {
            const neighbor = neighbors[i];

            // 如果相邻节点已经在关闭列表中，跳过
            if (closedList.find((node) => node.x === neighbor.x && node.y === neighbor.y)) {
                continue;
            }

            // 计算相邻节点的g值和h值
            const g = currentNode.g + 1;
            const h = manhattanDistance(neighbor, endNode);

            // 如果相邻节点已经在开放列表中，更新g值和f值
            const openIndex = openList.findIndex((node) => node.x === neighbor.x && node.y === neighbor.y);
            if (openIndex !== -1) {
                if (g < openList[openIndex].g) {
                    openList[openIndex].g = g;
                    openList[openIndex].f = g + openList[openIndex].h;
                    openList[openIndex].parent = currentNode;
                }
            } else {
                // 如果相邻节点不在开放列表中，加入开放列表
                neighbor.g = g;
                neighbor.h = h;
                neighbor.f = g + h;
                neighbor.parent = currentNode;
                openList.push(neighbor);
            }
        }
    }

    // 如果没有找到路径，返回空数组
    return Math.floor(Math.random() * 4);
};
