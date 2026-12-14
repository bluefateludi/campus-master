package com.copyctrl.mapper;

import com.copyctrl.model.CampFriends;
import com.copyctrl.model.CampFriendsExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CampFriendsMapper {
    long countByExample(CampFriendsExample example);

    int deleteByExample(CampFriendsExample example);

    int deleteByPrimaryKey(Integer id);

    int insert(CampFriends row);

    int insertSelective(CampFriends row);

    List<CampFriends> selectByExample(CampFriendsExample example);

    CampFriends selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("row") CampFriends row, @Param("example") CampFriendsExample example);

    int updateByExample(@Param("row") CampFriends row, @Param("example") CampFriendsExample example);

    int updateByPrimaryKeySelective(CampFriends row);

    int updateByPrimaryKey(CampFriends row);
}