//package com.studio.ASP.exception;
//
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.RestControllerAdvice;
//
//import com.studio.ASP.model.ResponseModel;
//
//import lombok.extern.log4j.Log4j2;
//
//@RestControllerAdvice
//@Log4j2
//public class GlobalExceptions {
//
//	@ExceptionHandler(Exception.class)
//	public ResponseEntity<ResponseModel> handAllExceptions(Exception ex)
//	{
//		log.error("unhandled Exceptions : {} "+ex.getMessage());
//		return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
//	}
//	
//	@ExceptionHandler(IllegalAccessException.class)
//	public ResponseEntity<ResponseModel> handleIllegalArgument(Exception ex)
//	{
//		log.info("Validation error: {}", ex.getMessage());
//		return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
//	}
//}
