package com.foodis.recipies.utils;

import androidx.annotation.Nullable;

public class UiState<T> {   // wrapper that describes what the ui should be showing right now a status enum an optional data payload only on success and an optional error message the static factory methods enforce valid combinations and u cant accidentally build "success with no data" or "error with data attached"

    public enum Status {LOADING, SUCCESS, ERROR, OFFLINE, EMPTY}// all the screen states the ui knows how to render

    private final Status status;
    @Nullable
    private final T data;// only set when status is SUCCESS
    @Nullable
    private final String message;// only set when status is ERROR

    private UiState(Status status, @Nullable T data, @Nullable String message) {
        this.status = status;
        this.data = data;
        this.message = message;
    }// private use the static factories below

    // factory methods these are the only way to construct a UiState

    public static <T> UiState<T> loading() {
        return new UiState<>(Status.LOADING, null, null);
    }// kick off a request show the spinner

    public static <T> UiState<T> success(T data) {
        return new UiState<>(Status.SUCCESS, data, null);
    }// request done render the data

    public static <T> UiState<T> error(String message) {
        return new UiState<>(Status.ERROR, null, message);
    }// something went wrong show error message and retry button

    public static <T> UiState<T> offline() {
        return new UiState<>(Status.OFFLINE, null, null);
    }// no internet show offline screen without even firing the request

    public static <T> UiState<T> empty() {
        return new UiState<>(Status.EMPTY, null, null);
    }// request worked but returned no results show a friendly empty state

    // getters used by fragments inside their render method

    public Status getStatus() {
        return status;
    }

    @Nullable
    public T getData() {
        return data;
    }

    @Nullable
    public String getMessage() {
        return message;
    }
}
