package com.mu.config;

import cn.dev33.satoken.exception.DisableServiceException;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.mybatisflex.core.query.QueryWrapper;
import com.mu.mapper.PunishmentTypeMapper;
import com.mu.pojo.dto.Result;
import com.mu.pojo.entity.PunishmentType;
import com.mu.service.OperationLogService;
import jakarta.annotation.Resource;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @Resource
    private PunishmentTypeMapper punishmentTypeMapper;
    @Resource
    private OperationLogService operationLogService;

    /** 参数校验异常 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .findFirst()
                .orElse("参数校验失败");
        operationLogService.logSecurity("参数校验异常", "参数校验", message);
        return Result.fail(message);
    }

    /** 账号封禁异常 */
    @ExceptionHandler(DisableServiceException.class)
    public Result<Void> handleDisableServiceException(DisableServiceException e) {
        String serviceName = e.getService().toString();
        PunishmentType type = punishmentTypeMapper.selectOneByQuery(
                QueryWrapper.create().where("type_code = ?", serviceName));
        String typeDesc = type != null ? type.getTypeName() : serviceName;
        long deadline = e.getDisableTime();
        String message;
        if (deadline == -1) {
            message = "您已被永久" + typeDesc;
        } else {
            LocalDateTime endTime = LocalDateTime.ofInstant(
                    java.time.Instant.ofEpochSecond(deadline), ZoneId.systemDefault());
            message = "您已被" + typeDesc + "，截至 " + endTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
        return Result.fail(403, message);
    }

    /** 业务异常 */
    @ExceptionHandler(RuntimeException.class)
    public Result<Void> handleRuntimeException(RuntimeException e) {
        operationLogService.logSystem("业务异常", "运行时异常", e.getMessage());
        return Result.fail(e.getMessage());
    }

    /** 未登录 */
    @ExceptionHandler(NotLoginException.class)
    public Result<Void> handleNotLoginException(NotLoginException e) {
        operationLogService.logSecurity("未登录访问", "登录校验", "未登录访问受限资源");
        return Result.fail(401, "请先登录");
    }

    /** 无权限 */
    @ExceptionHandler(NotPermissionException.class)
    public Result<Void> handleNotPermissionException(NotPermissionException e) {
        operationLogService.logSecurity("权限不足", "权限校验", e.getMessage());
        return Result.fail(403, "无操作权限");
    }

    /** 无角色 */
    @ExceptionHandler(NotRoleException.class)
    public Result<Void> handleNotRoleException(NotRoleException e) {
        operationLogService.logSecurity("角色不足", "角色校验", e.getMessage());
        return Result.fail(403, "无角色权限");
    }

    /** 其他未知异常 */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
        operationLogService.logSystem("系统异常", "系统错误", msg);
        return Result.fail("服务器内部错误");
    }
}
