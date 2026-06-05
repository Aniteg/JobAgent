package com.acx.ai.chat.aijobreport.common;

import lombok.Data;

@Data
public class Result<T> {
    private int code ;
    private String msg ;
    private T data ;

    // 无data返回，成功
    public Result<T> success(){

        Result<T> result = new Result<>();

        result.code = 200;

        return result;
    }

    // 有data返回，成功
    public Result<T> success(T data){

        Result<T> result = new Result<>();

        result.code = 200;
        result.data = data;
        result.msg = "success";

        return result;
    }

    // 异常
    public Result<T> error(Integer code,String msg){
        Result<T> result = new Result<>();

        result.code = code;
        result.msg = msg;

        return result;
    }

}
