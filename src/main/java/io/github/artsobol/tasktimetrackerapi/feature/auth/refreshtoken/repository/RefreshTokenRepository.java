package io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.repository;

import io.github.artsobol.tasktimetrackerapi.config.mybatis.UUIDTypeHandler;
import io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.entity.RefreshToken;
import io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.entity.RevokedReason;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.type.JdbcType;

import java.util.List;
import java.util.UUID;

@Mapper
public interface RefreshTokenRepository {

    @Insert("INSERT INTO refresh_tokens (token_hash, user_id, session_id, expires_at, ip_address, user_agent, device_name, created_at, last_used_at) " +
            "VALUES (#{tokenHash}, #{userId}, #{sessionId,typeHandler=io.github.artsobol.tasktimetrackerapi.config.mybatis.UUIDTypeHandler}, #{expiresAt}, #{ipAddress}, #{userAgent}, #{deviceName}, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(RefreshToken refreshToken);

    @Select("SELECT id, token_hash, user_id, session_id, expires_at, revoked_at, revoked_reason, replace_by_id, ip_address, user_agent, device_name, created_at, last_used_at " +
            "FROM refresh_tokens WHERE token_hash = #{tokenHash}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "tokenHash", column = "token_hash"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "sessionId", column = "session_id", javaType = UUID.class, typeHandler = UUIDTypeHandler.class, jdbcType = JdbcType.OTHER),
            @Result(property = "expiresAt", column = "expires_at"),
            @Result(property = "revokedAt", column = "revoked_at"),
            @Result(property = "revokedReason", column = "revoked_reason"),
            @Result(property = "replaceById", column = "replace_by_id"),
            @Result(property = "ipAddress", column = "ip_address"),
            @Result(property = "userAgent", column = "user_agent"),
            @Result(property = "deviceName", column = "device_name"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "lastUsedAt", column = "last_used_at")
    })
    RefreshToken selectByTokenHash(@Param("tokenHash") String tokenHash);

    @Select("SELECT id, token_hash, user_id, session_id, expires_at, revoked_at, revoked_reason, replace_by_id, ip_address, user_agent, device_name, created_at, last_used_at " +
            "FROM refresh_tokens WHERE user_id = #{userId} AND session_id = #{sessionId,typeHandler=io.github.artsobol.tasktimetrackerapi.config.mybatis.UUIDTypeHandler} AND expires_at > CURRENT_TIMESTAMP AND revoked_at IS NULL")
    @Results(id = "refreshTokenResultMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "tokenHash", column = "token_hash"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "sessionId", column = "session_id", javaType = UUID.class, typeHandler = UUIDTypeHandler.class, jdbcType = JdbcType.OTHER),
            @Result(property = "expiresAt", column = "expires_at"),
            @Result(property = "revokedAt", column = "revoked_at"),
            @Result(property = "revokedReason", column = "revoked_reason"),
            @Result(property = "replaceById", column = "replace_by_id"),
            @Result(property = "ipAddress", column = "ip_address"),
            @Result(property = "userAgent", column = "user_agent"),
            @Result(property = "deviceName", column = "device_name"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "lastUsedAt", column = "last_used_at")
    })
    List<RefreshToken> findActiveByUserIdAndSessionId(@Param("userId") Long userId, @Param("sessionId") UUID sessionId);

    @Select("SELECT id, token_hash, user_id, session_id, expires_at, revoked_at, revoked_reason, replace_by_id, ip_address, user_agent, device_name, created_at, last_used_at " +
            "FROM refresh_tokens WHERE user_id = #{userId} AND expires_at > CURRENT_TIMESTAMP AND revoked_at IS NULL ORDER BY last_used_at ASC")
    @Results(id = "activeRefreshTokenResultMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "tokenHash", column = "token_hash"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "sessionId", column = "session_id", javaType = UUID.class, typeHandler = UUIDTypeHandler.class, jdbcType = JdbcType.OTHER),
            @Result(property = "expiresAt", column = "expires_at"),
            @Result(property = "revokedAt", column = "revoked_at"),
            @Result(property = "revokedReason", column = "revoked_reason"),
            @Result(property = "replaceById", column = "replace_by_id"),
            @Result(property = "ipAddress", column = "ip_address"),
            @Result(property = "userAgent", column = "user_agent"),
            @Result(property = "deviceName", column = "device_name"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "lastUsedAt", column = "last_used_at")
    })
    List<RefreshToken> findActiveByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM refresh_tokens WHERE user_id = #{userId} AND session_id = #{sessionId,typeHandler=io.github.artsobol.tasktimetrackerapi.config.mybatis.UUIDTypeHandler} AND expires_at > CURRENT_TIMESTAMP AND revoked_at IS NULL")
    long countActiveByUserIdAndSessionId(@Param("userId") Long userId, @Param("sessionId") UUID sessionId);

    @Select("SELECT COUNT(*) FROM refresh_tokens WHERE user_id = #{userId} AND expires_at > CURRENT_TIMESTAMP AND revoked_at IS NULL")
    long countActiveSessions(@Param("userId") Long userId);

    @Update("UPDATE refresh_tokens SET revoked_at = CURRENT_TIMESTAMP, revoked_reason = #{reason}, replace_by_id = #{replaceById} WHERE id = #{id}")
    int revokeById(@Param("id") Long id, @Param("reason") RevokedReason reason, @Param("replaceById") Long replaceById);

    @Update("UPDATE refresh_tokens SET revoked_at = CURRENT_TIMESTAMP, revoked_reason = #{reason} WHERE user_id = #{userId} AND session_id = #{sessionId,typeHandler=io.github.artsobol.tasktimetrackerapi.config.mybatis.UUIDTypeHandler} AND expires_at > CURRENT_TIMESTAMP AND revoked_at IS NULL")
    int revokeSessionByUserIdAndSessionId(@Param("userId") Long userId, @Param("sessionId") UUID sessionId, @Param("reason") RevokedReason reason);
}
