package com.example.alumnos.presentation.exception;

public record ApiError(int status, String error, String message) {
}