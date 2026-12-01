package com.shilaiyunzhuan.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Api<T> {

    private int code;
    private String message;
    private T data;

    public static <T> Api<T> ok(T d) {
        return new Api<>(0, "success", d);
    }

    public static <T> Api<T> ok(String m, T d) {
        return new Api<>(0, m, d);
    }

    public static <T> Api<T> fail(String m) {
        return new Api<>(1, m, null);
    }

}