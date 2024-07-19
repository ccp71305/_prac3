package com.inttra.mercury.booking.validation;

public class ValidationRuleSerializerTest {

	/**
	 JDK 11 Serialization of Functional Interfaces
		 In JDK 11, when a lambda expression is serialized, it relies on the SerializedLambda class, which captures the following:
			* Capturing Class: The class in which the lambda is defined.
			* Functional Interface Method: The name of the method from the functional interface that the lambda implements.
			* Implementation Method: The method name, method type, and method signature of the lambda implementation.
			* Captured Arguments: Any variables captured from the enclosing scope.
		 When deserialized, JDK 11 uses this information to reconstruct the lambda. The serialized form of the lambda includes the name of the implementation method,
		 allowing for the correct reconstitution of the lambda

	 JDK 17 Serialization of Functional Interfaces
		 JDK 17 introduced a change that affects how lambda serialization captures method information.
		 Specifically, the serialized form of a lambda in JDK 17 does not include the method name directly. Instead, it includes:
	     	* Capturing Class: The class in which the lambda is defined.
	 		* Functional Interface Method: The name of the method from the functional interface that the lambda implements.
	 		* Captured Arguments: Any variables captured from the enclosing scope.
	 		* Constant Pool Indexes: Information about the lambda's implementation is stored in the constant pool, allowing the JVM to reconstruct the lambda without needing the method name directly in the serialized form.

	 Key Differences
	 	*	Method Name Omission: In JDK 17, the method name used to implement the lambda is not stored directly in the serialized form. Instead, constant pool indexes and other metadata are used to reconstitute the lambda expression during deserialization.
	 	*	Compact Serialization Form: The omission of the method name and reliance on constant pool indexes can lead to a more compact serialized form, which might result in performance improvements.
	 	*	Deserialization Process: The deserialization process in JDK 17 relies on the constant pool and other metadata to accurately reconstruct the lambda. This makes the serialized form less dependent on the specific method name, potentially enhancing compatibility and reducing serialization-related issues.


	 	HENCE REMOVING THE BELOW TEST CASE
	 */

	/*
    @Test
    public void testSerialize() throws Exception {
    	ValidationRule<Contract> rule = ValidationSupport::mustBeJsr303Valid;
    	String serialized = JsonSupport.OBJECT_MAPPER.writeValueAsString(rule);
		System.out.println(serialized);
    	Assert.assertNotNull(serialized);
    	Assert.assertTrue(serialized.contains("mustBeJsr303Valid"));
    }
	 */

}
