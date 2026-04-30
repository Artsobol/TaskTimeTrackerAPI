package io.github.artsobol.tasktimetrackerapi.feature.timerecord.repository;

import io.github.artsobol.tasktimetrackerapi.feature.timerecord.entity.TimeRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface TimeRecordRepository {

    @Insert("INSERT INTO time_records (user_id, task_id, start_time, end_time, description) " +
            "VALUES (#{userId}, #{taskId}, #{startTime}, #{endTime}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(TimeRecord timeRecord);

    @Select("SELECT id, user_id, task_id, start_time, end_time, description, created_at, updated_at " +
            "FROM time_records " +
            "WHERE id = #{id}")
    @Results(id = "timeRecordResultMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "user", column = "user_id",
                    one = @One(
                            select = "io.github.artsobol.tasktimetrackerapi.feature.user.repository.UserRepository.selectById")),
            @Result(property = "taskId", column = "task_id"),
            @Result(property = "task", column = "task_id",
                    one = @One(
                            select = "io.github.artsobol.tasktimetrackerapi.feature.task.repository.TaskRepository.selectById")),
            @Result(property = "startTime", column = "start_time"),
            @Result(property = "endTime", column = "end_time"),
            @Result(property = "description", column = "description"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "updatedAt", column = "updated_at")
    })
    TimeRecord selectById(@Param("id") Long id);

    @Select("SELECT id, user_id, task_id, start_time, end_time, description, created_at, updated_at " +
            "FROM time_records " +
            "WHERE user_id = #{userId} " +
            "AND start_time >= #{startDate} " +
            "AND end_time <= #{endDate}")
    @ResultMap("timeRecordResultMap")
    List<TimeRecord> findByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}