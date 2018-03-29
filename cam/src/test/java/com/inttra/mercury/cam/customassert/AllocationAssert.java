package com.inttra.mercury.cam.customassert;

import com.inttra.mercury.cam.allocation.model.Allocation;
import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.Assertions;

public class AllocationAssert extends AbstractAssert<AllocationAssert, Allocation> {

    public AllocationAssert(Allocation allocation) {
        super(allocation, AllocationAssert.class);
    }

    public static AllocationAssert assertAllocation(Allocation actualAllocation) {
        return new AllocationAssert(actualAllocation);
    }

    public AllocationAssert hasBookedTeu(double expectedBookedTeu) {
        Assertions.assertThat(actual.getBookedTeu()).isEqualTo(expectedBookedTeu);
        return this;
    }

    public AllocationAssert hasFFReferenceNumber(String expectedFFReferenceNumber) {
        Assertions.assertThat(actual.getFFReferenceNumber()).isEqualTo(expectedFFReferenceNumber);
        return this;
    }

    public AllocationAssert hasInttraReferenceNumber(String expectedInttraReferenceNumber) {
        Assertions.assertThat(actual.getInttraReferenceNumber()).isEqualTo(expectedInttraReferenceNumber);
        return this;
    }

    public AllocationAssert hasZeroBookedTeu() {
        Assertions.assertThat(actual.getBookedTeu()).isZero();
        return this;
    }

    public AllocationAssert hasNoFFReferenceNumber() {
        Assertions.assertThat(actual.getFFReferenceNumber()).isNull();
        return this;
    }

    public AllocationAssert hasNoInttraReferenceNumber() {
        Assertions.assertThat(actual.getInttraReferenceNumber()).isNull();
        return this;
    }
}
