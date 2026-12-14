package com.copyctrl.mapper;

import com.copyctrl.model.CampPassage;
import com.copyctrl.model.CampPassageExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CampPassageMapper {
    long countByExample(CampPassageExample example);

    int deleteByExample(CampPassageExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(CampPassage row);

    int insertSelective(CampPassage row);

    List<CampPassage> selectByExampleWithBLOBs(CampPassageExample example);

    List<CampPassage> selectByExample(CampPassageExample example);

    CampPassage selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("row") CampPassage row, @Param("example") CampPassageExample example);

    int updateByExampleWithBLOBs(@Param("row") CampPassage row, @Param("example") CampPassageExample example);

    int updateByExample(@Param("row") CampPassage row, @Param("example") CampPassageExample example);

    int updateByPrimaryKeySelective(CampPassage row);

    int updateByPrimaryKeyWithBLOBs(CampPassage row);

    int updateByPrimaryKey(CampPassage row);
}