package com.myweb.backend.consumer.utils;

import java.util.Random;

public class Game extends Thread{
    private Integer rows;
    private Integer cols;
    private Integer inner_walls_count;
    private Integer inner_water_count;
    int[][] g;

    public Game(Integer rows, Integer cols, Integer inner_walls_count, Integer inner_water_count) {
        this.rows = rows;
        this.cols = cols;
        this.inner_walls_count = inner_walls_count;
        this.inner_water_count = inner_water_count;
        this.g = new int[this.rows + 1][this.cols + 1];
    }

    public void create_water_wall_map() {
        //水
        Random random = new Random();
        for (int i = 0; i < this.inner_water_count; i ++ ) {
            for (int j = 0; j < 1000; j ++ ) {
                int r = random.nextInt(this.rows);
                int c = random.nextInt(this.cols);
                if (this.g[r][c] != 0) continue;
                if (r == this.rows - 1 && c ==  Math.floor((this.cols / 2)) || r == 0 && c == 0 || r == 0 && c == Math.floor(this.cols / 2) || r == 0 && c == this.cols - 1) continue;
                if (r == this.rows - 1 && c == Math.floor(this.cols / 2) - 1|| r == this.rows - 1 && c == Math.floor(this.cols / 2) + 1) continue;
                g[r][c] = 1;
                break;
            }
        }
        for (int i = 0; i < this.inner_walls_count; i ++ ) {
            for (int j = 0; j < 1000; j ++ ) {
                int r = random.nextInt(this.rows);
                int c = random.nextInt(this.cols);
                if (this.g[r][c] != 0) continue;
                if (r == this.rows - 1 && c ==  Math.floor((this.cols / 2)) || r == 0 && c == 0 || r == 0 && c == Math.floor(this.cols / 2) || r == 0 && c == this.cols - 1) continue;
                if (r == this.rows - 1 && c == Math.floor(this.cols / 2) - 1|| r == this.rows - 1 && c == Math.floor(this.cols / 2) + 1) continue;
                g[r][c] = 2;
                break;
            }
        }
    }

    public int[][] getG() {
        return g;
    }

}
