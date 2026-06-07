package com.myweb.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myweb.backend.pojo.WebMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WebMessageMapper extends BaseMapper<WebMessage> {
}
