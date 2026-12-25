package com.jihen.loan.common;

public class NotAllowedException extends RuntimeException{
        public NotAllowedException(String message){
            super(message);
        }
    }
