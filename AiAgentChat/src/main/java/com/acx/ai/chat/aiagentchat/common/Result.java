package com.acx.ai.chat.aiagentchat.common;

import lombok.Data;

@Data
public class Result<T> {
    private int code ;
    private String msg ;
    private T data ;
    public Result<T> success(){

        Result<T> result = new Result<>();

        result.code = 200;

        return result;
    }
    public Result<T> success(T data){

        Result<T> result = new Result<>();

        result.code = 200;
        result.data = data;
        result.msg = "success";

        return result;
    }
    public Result<T> error(Integer code,String msg){
        Result<T> result = new Result<>();

        result.code = code;
        result.msg = msg;

        return result;
    }

}
