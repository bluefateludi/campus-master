package com.copyctrl.mapper;

import com.copyctrl.model.CampScore;
import com.copyctrl.model.CampScoreExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CampScoreMapper {
    long countByExample(CampScoreExample example);

    int deleteByExample(CampScoreExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(CampScore row);

    int insertSelective(CampScore row);

    List<CampScore> selectByExample(CampScoreExample example);

    CampScore selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("row") CampScore row, @Param("example") CampScoreExample example);

    int updateByExample(@Param("row") CampScore row, @Param("example") CampScoreExample example);

    int updateByPrimaryKeySelective(CampScore row);

    int updateByPrimaryKey(CampScore row);
}