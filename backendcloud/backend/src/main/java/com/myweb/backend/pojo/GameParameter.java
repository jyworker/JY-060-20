package com.myweb.backend.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "game_parameter")
public class GameParameter {
    private Integer id;
    private String rowNum;
    private String colNum;
    private String eps;
    private String innerWallsCount;
    private String innerWaterCount;
    private String initEnemyCountSimple;
    private String initEnemyCountNormal;
    private String initEnemyCountHard;
    private String gameOverTimeSimple;
    private String gameOverTimeNormal;
    private String gameOverTimeHard;
    private String propCoolingTime;
    private String initHp;
    private String initSpeed;
    private String enemyProtectTime;
    private String boomRenderTime;
    private String enemyDamageNormal;
    private String enemyDamageHard;
    private String enemySpeedHard;
}
