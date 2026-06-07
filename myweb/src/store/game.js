export default {
  state: {
    mode : "none", //single , muti, none
    status : "waiting",//waiting, playing, over, matching_waiting
    loser : "none", // none , win , loser
    socket: null,
    start_where : "",    
    opponent_userid : "",
    opponent_username: "",
    opponent_photo: "https://cdn.acwing.com/media/article/image/2022/08/09/1_1db2488f17-anonymous.png",
    opponent_direction: "",
    water_wall_map : null,
    enemy_count : "",
    meA_HP : 0,
    meB_HP : 0,
    opponent_msg: "",
    game_id: "",
    
    difficulty: "", //simple, normal, hard

    game_over_time: 300
  },
  getters: {
  },
  mutations: {
    updateMode(state, mode) {
      state.mode = mode;
    },
    updateStatus(state, status) {
      state.status = status;
    },
    updateLoser(state, loser) {
      state.loser = loser;
    },
    updateSocket(state, socket) {
      state.socket = socket;
    },
    updateOpponent(state, opponent) {
      state.opponent_userid = opponent.opponent_userid;
      state.opponent_username = opponent.opponent_username;
      state.opponent_photo = opponent.opponent_photo;
    },
    updateStartWhere(state, start_where) {
      state.start_where = start_where;
    },
    updateWater_Wall_Map(state, water_wall_map) {
      state.water_wall_map = water_wall_map;
    },
    updateEnemyCount(state, enemy_count) {
      state.enemy_count =  enemy_count;
    },
    updateMeAHP(state, HP) {
      state.meA_HP = Math.max(HP,0);
    },
    updateMeBHP(state, HP) {
      state.meB_HP = Math.max(HP,0);
    },
    updateOpponentMessage(state, msg) {
      state.opponent_msg = msg; 
    },
    updateDifficulty(state, difficulty){
      state.difficulty = difficulty;
    },
    updateOpponentDefault(state){
      state.opponent_userid = "";
      state.opponent_username = "";
      state.opponent_photo = "https://cdn.acwing.com/media/article/image/2022/08/09/1_1db2488f17-anonymous.png";
      state.opponent_direction = "";
      state.water_wall_map = null;
      state.enemy_count = "";
      state.meB_HP = 0;
    },
    updateGameOverTime(state, game_over_time) {
      state.game_over_time = game_over_time;
    }

  },
  actions: {
  },
  modules: {
  }
}