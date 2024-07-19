package com.inttra.mercury.booking.flow;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.validation.ValidationError;

import java.util.List;

import jakarta.ws.rs.core.MultivaluedHashMap;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@SuppressWarnings("rawtypes")
public class LoadMessageResult<E extends Contract> {
	private E message;
	private List<ValidationError> parseErrors;
	private MultivaluedHashMap<String, String> structuralErrors;
}
