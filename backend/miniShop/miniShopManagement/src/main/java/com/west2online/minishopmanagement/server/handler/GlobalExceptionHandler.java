package com.west2online.minishopmanagement.server.handler;

import com.west2online.minishopmanagement.common.exception.BaseException;
import com.west2online.minishopmanagement.common.result.Result;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.dao.DuplicateKeyException;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 捕获业务异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(BaseException ex){
        return Result.error(ex.getMessage());
    }

    /**
     * 捕获参数异常
     * @param ex
     * @return
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)//400
    public Result exceptionHandler(MethodArgumentNotValidException ex){
        // 1. 获取参数校验结果
        BindingResult bindingResult = ex.getBindingResult();

        // 2. 获取第一条字段错误
        FieldError fieldError = bindingResult.getFieldError();

        // 3. 空值判断
        if (fieldError == null || fieldError.getDefaultMessage() == null) {
            return Result.error("参数校验失败");
        }

        // 4. 获取注解中定义的错误提示
        String message = fieldError.getDefaultMessage();

        // 5. 返回统一错误结果
        return Result.error(message);
    }

    /**
     * 捕获数据库唯一键冲突异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)//409
    public Result<Void> exceptionHandler(DuplicateKeyException ex) {
        return Result.error("数据已存在，请勿重复添加");
    }
}
